package dev.becerritoo.minemories.paper;

import dev.becerritoo.minemories.common.PhotoProfile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 机背拨盘按玩家保存到本次在线会话结束；镜片只读取副手，不在菜单中存取物品。 */
final class CameraPanel implements Listener {
    private final Map<UUID, Dials> settings = new HashMap<>();

    private static final class Dials {
        int ev, warmth, grain, delay;
        boolean vignette;
    }

    private static final class Panel implements InventoryHolder {
        private final Inventory inventory = Bukkit.createInventory(this, 27, "§8MINEMORIES   /   Cámara");

        @Override public Inventory getInventory() { return inventory; }
    }

    private Dials dials(Player player) {
        return settings.computeIfAbsent(player.getUniqueId(), ignored -> new Dials());
    }

    PhotoProfile profile(Player player, CameraItems items) {
        Dials d = dials(player);
        return new PhotoProfile(items.lens(player.getInventory().getItemInOffHand()),
                d.ev, d.warmth, d.grain, d.vignette);
    }

    int delay(Player player) { return dials(player).delay; }

    void open(Player player, CameraItems items, int exposures) {
        Inventory menu = new Panel().getInventory();
        PhotoProfile profile = profile(player, items);
        ItemStack lens = items.lenses().get(profile.lens());
        menu.setItem(2, lens == null ? icon(Material.GLASS, "Natural", "Filtro en la mano secundaria") : lens.clone());
        menu.setItem(4, icon(Material.MAP, "Película · " + exposures, "Agáchate + clic derecho con rollo"));
        int light = player.getEyeLocation().getBlock().getLightLevel();
        menu.setItem(6, icon(Material.DAYLIGHT_DETECTOR, "Luz local · " + light + "/15",
                light < 6 ? "Poca luz · prueba +1 EV" : light > 13 ? "Luz alta · prueba -0.5 EV" : "Luz media · prueba 0 EV"));
        draw(menu, dials(player));
        player.openInventory(menu);
    }

    private void draw(Inventory menu, Dials d) {
        String turn = "Clic izq. +  /  clic der. -";
        menu.setItem(11, icon(Material.SUNFLOWER, "Exposición · " + d.ev / 2.0 + " EV", turn));
        menu.setItem(12, icon(Material.BLAZE_POWDER, "Balance · " + d.warmth, "Frío -2  /  cálido +2", turn));
        menu.setItem(13, icon(Material.GUNPOWDER, "Grano · " + d.grain, turn));
        menu.setItem(14, icon(Material.BLACK_DYE, "Viñeta · " + (d.vignette ? "Sí" : "No"), "Oscurecer esquinas"));
        menu.setItem(15, icon(Material.CLOCK, "Temporizador · " + d.delay + " s", "Agáchate para cancelar", turn));
        menu.setItem(21, icon(Material.REDSTONE, "Restablecer", "Volver a los valores originales"));
        menu.setItem(23, icon(Material.LIME_DYE, "Listo", "Ajustes activos hasta salir del servidor"));
    }

    private ItemStack icon(Material material, String name, String... lines) {
        ItemStack icon = new ItemStack(material);
        icon.editMeta(meta -> {
            meta.setDisplayName("§6" + name);
            meta.setLore(List.of(lines));
        });
        return icon;
    }

    @EventHandler
    public void click(InventoryClickEvent event) {
        Inventory menu = event.getView().getTopInventory();
        if (!(menu.getHolder() instanceof Panel)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || !(event.isLeftClick() || event.isRightClick())) return;
        Dials d = dials(player);
        int step = event.isRightClick() ? -1 : 1;
        switch (event.getRawSlot()) {
            case 11 -> d.ev = Math.clamp(d.ev + step, -4, 4);
            case 12 -> d.warmth = Math.clamp(d.warmth + step, -2, 2);
            case 13 -> d.grain = Math.floorMod(d.grain + step, 3);
            case 14 -> d.vignette = !d.vignette;
            case 15 -> d.delay = switch (d.delay) {
                case 0 -> step > 0 ? 3 : 10;
                case 3 -> step > 0 ? 10 : 0;
                default -> step > 0 ? 0 : 3;
            };
            case 21 -> { d = new Dials(); settings.put(player.getUniqueId(), d); }
            case 23 -> {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (player.getOpenInventory().getTopInventory() == menu) player.closeInventory();
                });
                return;
            }
            default -> { return; }
        }
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.35f, 1.6f);
        draw(menu, d);
    }

    private final MinemoriesPlugin plugin;
    CameraPanel(MinemoriesPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void drag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Panel) event.setCancelled(true);
    }

    @EventHandler
    public void quit(PlayerQuitEvent event) { settings.remove(event.getPlayer().getUniqueId()); }

    void close() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder() instanceof Panel) player.closeInventory();
        }
        org.bukkit.event.HandlerList.unregisterAll(this);
        settings.clear();
    }
}
