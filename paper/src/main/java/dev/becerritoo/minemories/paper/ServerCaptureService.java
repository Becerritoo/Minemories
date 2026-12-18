package dev.becerritoo.minemories.paper;

import dev.becerritoo.minemories.common.PhotoProfile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** 串行处理 Paper 代拍请求：主线程采样，后台渲染和投递，主线程发放地图。 */
final class ServerCaptureService implements AutoCloseable {
    private final MinemoriesPlugin plugin;
    private final Settings settings;
    private final CameraService cameras;
    private final UploadRateLimiter rateLimiter;
    private final DiscordDelivery discord;
    private final ArrayDeque<PendingCapture> queue = new ArrayDeque<>();
    private final Set<UUID> scheduledPlayers = new HashSet<>();
    private boolean active;
    private volatile boolean closed;

    ServerCaptureService(MinemoriesPlugin plugin, Settings settings, CameraService cameras,
                         UploadRateLimiter rateLimiter, DiscordDelivery discord) {
        this.plugin = plugin;
        this.settings = settings;
        this.cameras = cameras;
        this.rateLimiter = rateLimiter;
        this.discord = discord;
    }

    void request(Player player, CameraStore.CameraRecord camera, PhotoProfile profile, Location anchor, UUID stand) {
        if (closed || !settings.serverRendererEnabled()) {
            player.sendMessage("§e服务端代拍暂不可用。");
            return;
        }
        String denied = policy(player, anchor == null);
        if (denied != null) {
            player.sendMessage("§c" + denied);
            return;
        }
        if (scheduledPlayers.contains(player.getUniqueId())) {
            player.sendMessage("§e上一张照片仍在处理，请稍后再试。");
            return;
        }
        int waiting = queue.size() + (active ? 1 : 0);
        if (waiting >= settings.serverRendererQueue()) {
            player.sendMessage("§e代拍队列已满，请稍后重试。");
            return;
        }
        scheduledPlayers.add(player.getUniqueId());
        queue.addLast(new PendingCapture(player.getUniqueId(), camera.id(), camera.revision(), profile, anchor, stand));
        if (active) {
            player.sendMessage("§e已加入代拍队列，当前位置：" + queue.size() + "。");
        }
        drain();
    }

    private void drain() {
        if (closed || active) {
            return;
        }
        PendingCapture pending = queue.pollFirst();
        if (pending == null) {
            return;
        }
        Player player = Bukkit.getPlayer(pending.playerId());
        if (player == null || !player.isOnline()) {
            scheduledPlayers.remove(pending.playerId());
            drain();
            return;
        }
        String denied = policy(player, pending.anchor() == null);
        if (denied != null) {
            scheduledPlayers.remove(pending.playerId());
            player.sendMessage("§c" + denied);
            drain();
            return;
        }
        if (pending.anchor() != null && !cameras.validTripod(player, pending.anchor(), pending.stand())) {
            finishFailure(pending, "合影机位或器材已失效，未扣胶卷。");
            return;
        }
        UploadRateLimiter.Result permission = rateLimiter.acquire(player.getUniqueId(),
                player.hasPermission("minemories.bypass.cooldown"), settings.cooldownSeconds(),
                settings.globalUploadsPerMinute());
        if (!permission.allowed()) {
            scheduledPlayers.remove(pending.playerId());
            player.sendMessage("§e拍摄失败：" + permission.reason() + "。");
            drain();
            return;
        }
        var reservation = cameras.reserveDirect(player, pending.cameraId(), pending.cameraRevision());
        if (reservation.isEmpty()) {
            scheduledPlayers.remove(pending.playerId());
            player.sendMessage("§e排队期间相机已更换，拍摄已取消。");
            drain();
            return;
        }

        active = true;
        CameraService.CaptureReservation shot = reservation.get();
        Location location = pending.anchor() == null ? player.getLocation() : pending.anchor();
        UUID worldId = player.getWorld().getUID();
        String playerName = player.getName();
        String discordId = plugin.discordId(player);
        boolean bypassCooldown = player.hasPermission("minemories.bypass.cooldown");
        boolean publish = pending.anchor() == null && settings.serverRendererPublish() && discord != null;
        TicketService.LocationSnapshot locationSnapshot = new TicketService.LocationSnapshot(
                location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
        CameraStore.ShotInfo info;
        ServerSceneRenderer.Scene scene;
        try {
            info = CameraService.shotInfo(player, location, pending.profile());
            scene = ServerSceneRenderer.capture(player, settings, pending.anchor());
        } catch (RuntimeException exception) {
            finishFailure(pending, "无法读取拍摄场景，请稍后重试。");
            return;
        }
        try {
            player.getWorld().playSound(location, Sound.BLOCK_DISPENSER_LAUNCH, 0.9f, 1.7f);
            Location eye = pending.anchor() == null ? player.getEyeLocation() : pending.anchor().clone();
            player.getWorld().spawnParticle(Particle.FLASH, eye.add(eye.getDirection().multiply(0.45)), 1, org.bukkit.Color.WHITE);
        } catch (RuntimeException visualFailure) {
            plugin.getLogger().warning("No se pudo mostrar el efecto de cámara: "
                    + safeMessage(visualFailure));
        }
        player.sendMessage("§e正在处理照片…");

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            RenderResult result;
            try {
                long started = System.nanoTime();
                ServerSceneRenderer.Rendered rendered = ServerSceneRenderer.render(scene, pending.profile());
                byte[] png = encodePng(ServerSceneRenderer.upscale(
                        rendered.image(), settings.serverRendererUpscale()));
                ImageSanitizer.SanitizedImage image = ImageSanitizer.sanitize(png, "image/png", settings);
                if (closed) return;
                DiscordDelivery.Result delivery = publish
                        ? discord.send(settings, new TicketService.PhotoTicket(
                                pending.playerId(), playerName,
                                System.currentTimeMillis() + settings.ticketLifetimeSeconds() * 1000L,
                                locationSnapshot, discordId,
                                bypassCooldown, true, null),
                        image, "", false)
                        : new DiscordDelivery.Result(true, "");
                long elapsedMillis = (System.nanoTime() - started) / 1_000_000L;
                result = new RenderResult(true, rendered.mapPixels(), image.bytes().length,
                        elapsedMillis, publish, delivery);
            } catch (IOException | RuntimeException exception) {
                result = new RenderResult(false, null, 0, 0, publish,
                        new DiscordDelivery.Result(false, safeMessage(exception)));
            }
            if (closed || !plugin.isEnabled()) return;
            RenderResult completed = result;
            Bukkit.getScheduler().runTask(plugin, () -> complete(
                    pending, shot, worldId, location, playerName, completed, info));
        });
    }

    private void complete(PendingCapture pending, CameraService.CaptureReservation shot, UUID worldId,
                          Location location, String playerName, RenderResult result, CameraStore.ShotInfo info) {
        try {
            if (closed) {
                return;
            }
            Player player = Bukkit.getPlayer(pending.playerId());
            if (!result.rendered()) {
                if (player != null) {
                    player.sendMessage("§c照片处理失败，请联系管理员。");
                }
                plugin.getLogger().warning("Falló el render fotográfico de " + playerName + ": "
                        + result.delivery().reason());
                return;
            }
            boolean print = settings.serverRendererGiveMap();
            World world = Bukkit.getWorld(worldId);
            boolean printed = print && world != null && cameras.deliverPrint(player, location, shot.photoId(),
                    result.mapPixels(), playerName, pending.anchor() == null ? "" : "金胡萝卜 · 好友合影", shot.stock(), info);
            DeliveryResult status = DeliveryResult.of(print, printed, result.published(), result.delivery(), shot.stock());
            if (player != null) player.sendMessage((status.success() ? "§a" : "§e") + status.message());
            plugin.getLogger().info("Render fotográfico de " + playerName + ": "
                    + result.elapsedMillis() + " ms, " + humanBytes(result.imageBytes())
                    + (result.published() ? ", Discord=" + result.delivery().success() : "") + ".");
        } finally {
            active = false;
            scheduledPlayers.remove(pending.playerId());
            drain();
        }
    }

    private void finishFailure(PendingCapture pending, String reason) {
        Player player = Bukkit.getPlayer(pending.playerId());
        if (player != null) {
            player.sendMessage("§c" + reason);
        }
        active = false;
        scheduledPlayers.remove(pending.playerId());
        drain();
    }

    private String policy(Player player, boolean allowPublish) {
        if (!player.hasPermission("minemories.use")) {
            return "你没有拍摄权限。";
        }
        if (plugin.isBanned(player.getUniqueId())) {
            return "当前账号已被限制使用摄影服务。";
        }
        if (settings.requireAuthMe() && !plugin.isAuthenticated(player)) {
            return "请先登录再拍摄。";
        }
        if (allowPublish && settings.serverRendererPublish() && discord != null
                && settings.requireDiscordLink() && plugin.discordId(player) == null) {
            return "请先通过 DiscordSRV 绑定账号再发布。";
        }
        return null;
    }

    private static byte[] encodePng(java.awt.image.BufferedImage image) throws IOException {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (!ImageIO.write(image, "png", output)) {
                throw new IOException("no hay codificador PNG disponible");
            }
            return output.toByteArray();
        }
    }

    private static String safeMessage(Throwable throwable) {
        String message = throwable.getMessage();
        return message == null || message.isBlank() ? "error interno de renderizado" : message;
    }

    private static String humanBytes(int bytes) {
        return Math.max(1, Math.round(bytes / 1024.0f)) + "K";
    }

    boolean busy() {
        return active || !queue.isEmpty();
    }

    @Override
    public void close() {
        closed = true;
        queue.clear();
        scheduledPlayers.clear();
    }

    private record PendingCapture(UUID playerId, UUID cameraId, long cameraRevision, PhotoProfile profile, Location anchor, UUID stand) {
    }

    private record RenderResult(boolean rendered, byte[] mapPixels, int imageBytes, long elapsedMillis,
                                boolean published, DiscordDelivery.Result delivery) {
        RenderResult {
            mapPixels = mapPixels == null ? null : mapPixels.clone();
        }

        @Override
        public byte[] mapPixels() {
            return mapPixels == null ? null : mapPixels.clone();
        }
    }
}
