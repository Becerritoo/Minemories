package dev.becerritoo.minemories.client;

import java.nio.file.Path;

/** 共享客户端依赖的平台接口，由 Fabric、Forge 和 NeoForge 分别实现。 */
public interface ClientPlatform {
    /** 返回当前加载器的配置目录。 */
    Path configDirectory();

    /** 判断当前服务器是否声明了可用通道，不代表 Discord 一定可用。 */
    boolean serverAvailable();

    /** 发送已按共用协议编码的完整消息。 */
    void sendToServer(byte[] payload);
}
