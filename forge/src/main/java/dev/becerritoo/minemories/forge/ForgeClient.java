package dev.becerritoo.minemories.forge;

import dev.becerritoo.minemories.client.CameraAimController;
import dev.becerritoo.minemories.client.MinemoriesClient;
import dev.becerritoo.minemories.client.net.ControlPayload;
import dev.becerritoo.minemories.client.net.NetworkBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

/** 在 Forge 客户端注册可选网络通道、按键轮询和断线回调。 */
final class ForgeClient {
    private static final Channel<CustomPacketPayload> CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath("minemories", "transport"))
            // Paper 只通过原版插件消息通道声明载荷。
            // Forge 必须允许双方缺少专用传输通道，否则握手时
            // 会拒绝原本可以正常建立的原版或 Paper 连接。
            .optional()
            .payloadChannel()
            .play()
            .flow((PacketFlow) null)
            .addMain(ControlPayload.ID, ControlPayload.CODEC, (payload, context) -> {
                if (context.isClientSide()) {
                    NetworkBridge.receive(payload.data());
                }
            })
            .build();

    private ForgeClient() {
    }

    static void initialize() {
        MinemoriesClient.initialize(new ForgeClientPlatform(CHANNEL));
        TickEvent.ClientTickEvent.Pre.BUS.addListener(event ->
                CameraAimController.tick(Minecraft.getInstance()));
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> NetworkBridge.endClientTick());
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> NetworkBridge.disconnected());
    }
}
