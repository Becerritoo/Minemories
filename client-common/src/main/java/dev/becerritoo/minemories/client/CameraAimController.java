package dev.becerritoo.minemories.client;

import dev.becerritoo.minemories.client.net.NetworkBridge;
import dev.becerritoo.minemories.common.Protocol;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 在客户端 tick 开始时读取攻击键；一次连续瞄准只发送一次快门请求。 */
public final class CameraAimController {
    private static final Identifier CAMERA_MODEL = Identifier.fromNamespaceAndPath("minemories", "camera");
    private static boolean shutterSent;
    private static int focalLength = 35;

    private static volatile Protocol.CameraStatus status;
    private static volatile boolean metering;
    private static int display, grid, aspect;
    private static double distance;

    public static void setFocalLength(int mm) { focalLength = mm; status = null; }
    public static void setStatus(Protocol.CameraStatus value) {
        status = value;
        focalLength = value.profile().optics().mm();
    }
    static Protocol.CameraStatus status() { return status; }
    static boolean metering() { return metering; }
    static double distance() { return distance; }
    static int display() { return display; }
    static int grid() { return grid; }
    static int aspect() { return aspect; }

    public static boolean visible(Minecraft client) {
        return isAimingCamera(client) && client.options.getCameraType().isFirstPerson()
                && client.gui.screen() == null && !client.gui.hud.isHidden();
    }

    public static boolean key(Minecraft client, int key) {
        if (!visible(client)) return false;
        switch (key) {
            case 'V' -> display = (display + 1) % 3;
            case 'G' -> grid = (grid + 1) % 4;
            case 'B' -> aspect = (aspect + 1) % 3;
            default -> { return false; }
        }
        return true;
    }
    public static int focalLength() { return focalLength; }

    private CameraAimController() {
    }

    public static void tick(Minecraft client) {
        if (!isAimingCamera(client)) {
            reset();
            return;
        }
        boolean active = visible(client);
        metering = active && display != 2;
        if (active) {
            var hit = ProjectileUtil.getHitResultOnViewVector(client.player,
                    e -> e.canBeHitByProjectile() && !e.isInvisibleTo(client.player), 64);
            distance = hit == null || hit.getType() == HitResult.Type.MISS ? Double.POSITIVE_INFINITY
                    : hit.getLocation().distanceTo(client.player.getEyePosition());
        }
        if (client.gui.screen() != null) {
            return;
        }

        boolean pressed = false;
        while (client.options.keyAttack.consumeClick()) {
            pressed = true;
        }
        if (pressed && !shutterSent && !client.player.isShiftKeyDown()
                && NetworkBridge.requestCameraShutter()) {
            shutterSent = true;
        }
    }

    public static boolean isAimingCamera(Minecraft client) {
        return client.player != null && client.player.isUsingItem()
                && isCamera(client.player.getUseItem());
    }

    public static boolean isCamera(ItemStack stack) {
        return stack.is(Items.SPYGLASS)
                && CAMERA_MODEL.equals(stack.get(DataComponents.ITEM_MODEL));
    }

    public static void reset() {
        metering = false;
        status = null;
        distance = 0;
        focalLength = 35;
        shutterSent = false;
    }
}
