# 简体中文本地化与交付记录

基线：`GoldenCarrotMCS/Minemories` 的 `main`，`3dee4e6`。本批仅改开发者文档、注释和语言导航；不改变游戏行为、API、依赖、目标版本、数据格式或授权条款。

## 已完成

|类型|文件与处理方式|
|---|---|
|项目与开发|[README.md](../README.md)、[CONTRIBUTING.md](../CONTRIBUTING.md)、[SECURITY.md](../SECURITY.md)、[VERSIONING.md](../VERSIONING.md) 默认显示简体中文。新增 [CHANGELOG.zh-CN.md](../CHANGELOG.zh-CN.md) 覆盖全部七个历史版本。|
|模块和运维|[docs/README.md](README.md)、[docs/GUIDE.md](GUIDE.md)、[docs/PROTOCOL.md](PROTOCOL.md)、[docs/SECURITY.md](SECURITY.md) 默认中文；补齐客户端设置、存储说明和快门操作码 9。|
|新增记录|[docs/ARCHITECTURE.md](ARCHITECTURE.md) 包含构建图、运行图和时序图；[docs/AUDIT.md](AUDIT.md) 列出 P0–P3；`docs/LOCALIZATION.md` 即本文。|
|配置|[gradle.properties](../gradle.properties)、[config.yml](../paper/src/main/resources/config.yml)、[plugin.yml](../paper/src/main/resources/plugin.yml) 仅修改注释；保留默认值、缩进、颜色代码和占位符。|
|Java|以下 53 个文件覆盖全部生产源码与独立工具。翻译原有行注释和 Javadoc，为缺少说明的类与重点接口、字段、方法、数据结构补中文注释；不逐行解释简单访问器。|

### Java 清单（按实际路径）

#### common（3）

- [common/src/main/java/dev/becerritoo/minemories/common/AlbumArchive.java](../common/src/main/java/dev/becerritoo/minemories/common/AlbumArchive.java)
- [common/src/main/java/dev/becerritoo/minemories/common/MapPaletteCodec.java](../common/src/main/java/dev/becerritoo/minemories/common/MapPaletteCodec.java)
- [common/src/main/java/dev/becerritoo/minemories/common/Protocol.java](../common/src/main/java/dev/becerritoo/minemories/common/Protocol.java)

#### client-common（24）

- [client-common/src/main/java/dev/becerritoo/minemories/client/AlbumScreen.java](../client-common/src/main/java/dev/becerritoo/minemories/client/AlbumScreen.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/CameraAimController.java](../client-common/src/main/java/dev/becerritoo/minemories/client/CameraAimController.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/CaptureManager.java](../client-common/src/main/java/dev/becerritoo/minemories/client/CaptureManager.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/ClientConfig.java](../client-common/src/main/java/dev/becerritoo/minemories/client/ClientConfig.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/ClientPlatform.java](../client-common/src/main/java/dev/becerritoo/minemories/client/ClientPlatform.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/DestinationSettingsScreen.java](../client-common/src/main/java/dev/becerritoo/minemories/client/DestinationSettingsScreen.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/ImageEncoder.java](../client-common/src/main/java/dev/becerritoo/minemories/client/ImageEncoder.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/InstaxEncoder.java](../client-common/src/main/java/dev/becerritoo/minemories/client/InstaxEncoder.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/InstaxPreviewGenerator.java](../client-common/src/main/java/dev/becerritoo/minemories/client/InstaxPreviewGenerator.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/InstaxSettings.java](../client-common/src/main/java/dev/becerritoo/minemories/client/InstaxSettings.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/InstaxSettingsScreen.java](../client-common/src/main/java/dev/becerritoo/minemories/client/InstaxSettingsScreen.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/MinemoriesClient.java](../client-common/src/main/java/dev/becerritoo/minemories/client/MinemoriesClient.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/PersonalWebhookClient.java](../client-common/src/main/java/dev/becerritoo/minemories/client/PersonalWebhookClient.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/PhotoData.java](../client-common/src/main/java/dev/becerritoo/minemories/client/PhotoData.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/PhotoStorage.java](../client-common/src/main/java/dev/becerritoo/minemories/client/PhotoStorage.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/PreviewScreen.java](../client-common/src/main/java/dev/becerritoo/minemories/client/PreviewScreen.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/WebhookEditorScreen.java](../client-common/src/main/java/dev/becerritoo/minemories/client/WebhookEditorScreen.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/mixin/AbstractClientPlayerEntityMixin.java](../client-common/src/main/java/dev/becerritoo/minemories/client/mixin/AbstractClientPlayerEntityMixin.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/mixin/GameRendererMixin.java](../client-common/src/main/java/dev/becerritoo/minemories/client/mixin/GameRendererMixin.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/mixin/InGameHudMixin.java](../client-common/src/main/java/dev/becerritoo/minemories/client/mixin/InGameHudMixin.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/mixin/KeyboardMixin.java](../client-common/src/main/java/dev/becerritoo/minemories/client/mixin/KeyboardMixin.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/net/AlbumReceiver.java](../client-common/src/main/java/dev/becerritoo/minemories/client/net/AlbumReceiver.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/net/ControlPayload.java](../client-common/src/main/java/dev/becerritoo/minemories/client/net/ControlPayload.java)
- [client-common/src/main/java/dev/becerritoo/minemories/client/net/NetworkBridge.java](../client-common/src/main/java/dev/becerritoo/minemories/client/net/NetworkBridge.java)

#### fabric（2）

- [fabric/src/main/java/dev/becerritoo/minemories/fabric/FabricClientPlatform.java](../fabric/src/main/java/dev/becerritoo/minemories/fabric/FabricClientPlatform.java)
- [fabric/src/main/java/dev/becerritoo/minemories/fabric/MinemoriesClient.java](../fabric/src/main/java/dev/becerritoo/minemories/fabric/MinemoriesClient.java)

#### forge（3）

- [forge/src/main/java/dev/becerritoo/minemories/forge/ForgeClient.java](../forge/src/main/java/dev/becerritoo/minemories/forge/ForgeClient.java)
- [forge/src/main/java/dev/becerritoo/minemories/forge/ForgeClientPlatform.java](../forge/src/main/java/dev/becerritoo/minemories/forge/ForgeClientPlatform.java)
- [forge/src/main/java/dev/becerritoo/minemories/forge/ForgeMinemories.java](../forge/src/main/java/dev/becerritoo/minemories/forge/ForgeMinemories.java)

#### neoforge（2）

- [neoforge/src/main/java/dev/becerritoo/minemories/neoforge/NeoForgeClientPlatform.java](../neoforge/src/main/java/dev/becerritoo/minemories/neoforge/NeoForgeClientPlatform.java)
- [neoforge/src/main/java/dev/becerritoo/minemories/neoforge/NeoForgeMinemories.java](../neoforge/src/main/java/dev/becerritoo/minemories/neoforge/NeoForgeMinemories.java)

#### paper（18）

- [paper/src/main/java/dev/becerritoo/minemories/paper/AuthMeBridge.java](../paper/src/main/java/dev/becerritoo/minemories/paper/AuthMeBridge.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/BanStore.java](../paper/src/main/java/dev/becerritoo/minemories/paper/BanStore.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/CameraService.java](../paper/src/main/java/dev/becerritoo/minemories/paper/CameraService.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/CameraStore.java](../paper/src/main/java/dev/becerritoo/minemories/paper/CameraStore.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/DiscordDelivery.java](../paper/src/main/java/dev/becerritoo/minemories/paper/DiscordDelivery.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/DiscordSrvBridge.java](../paper/src/main/java/dev/becerritoo/minemories/paper/DiscordSrvBridge.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/DiscordWebhook.java](../paper/src/main/java/dev/becerritoo/minemories/paper/DiscordWebhook.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/ImageSanitizer.java](../paper/src/main/java/dev/becerritoo/minemories/paper/ImageSanitizer.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/ItemSecurity.java](../paper/src/main/java/dev/becerritoo/minemories/paper/ItemSecurity.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/MinecraftUploadService.java](../paper/src/main/java/dev/becerritoo/minemories/paper/MinecraftUploadService.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/MinemoriesCommand.java](../paper/src/main/java/dev/becerritoo/minemories/paper/MinemoriesCommand.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/MinemoriesPlugin.java](../paper/src/main/java/dev/becerritoo/minemories/paper/MinemoriesPlugin.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/ServerCaptureService.java](../paper/src/main/java/dev/becerritoo/minemories/paper/ServerCaptureService.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/ServerSceneRenderer.java](../paper/src/main/java/dev/becerritoo/minemories/paper/ServerSceneRenderer.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/Settings.java](../paper/src/main/java/dev/becerritoo/minemories/paper/Settings.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/StaticPhotoMapRenderer.java](../paper/src/main/java/dev/becerritoo/minemories/paper/StaticPhotoMapRenderer.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/TicketService.java](../paper/src/main/java/dev/becerritoo/minemories/paper/TicketService.java)
- [paper/src/main/java/dev/becerritoo/minemories/paper/UploadRateLimiter.java](../paper/src/main/java/dev/becerritoo/minemories/paper/UploadRateLimiter.java)

#### tools（1）

- [tools/TextureResizer.java](../tools/TextureResizer.java)

## 保留原文与未做范围

- **已有语言版本**：`README.es.md`、`docs/README.es.md`、`docs/GUIDE.es.md`、`docs/PROTOCOL.es.md`、`docs/SECURITY.es.md` 保留西班牙语；上游英语正文移至 `README.en.md`、`docs/README.en.md`、`docs/GUIDE.en.md`、`docs/PROTOCOL.en.md`、`docs/SECURITY.en.md`，调整语言切换和英语页间链接。原有内容不作为当前中文说明的唯一依据。`CHANGELOG.md` 原文继续供发布工作流读取。
- **运行时文字未译**：上述 Java 文件中的界面、物品名称、日志、异常、命令、枚举显示名、Discord 文案和持久化默认值；两个 Paper YAML 中的消息、服务器名、描述等数据；`fabric/src/main/resources/fabric.mod.json`、`forge/src/main/resources/META-INF/mods.toml`、`neoforge/src/main/resources/META-INF/neoforge.mods.toml`、`resource-pack/pack.mcmeta` 中的展示文字。仓库未见可直接追加的语言包体系，本批不引入运行时国际化机制。
- **测试源码**：下列 12 个文件没有原始说明注释需要翻译。保留 JUnit 名称、测试输入和断言原文。

  - `client-common/src/test/java/dev/becerritoo/minemories/client/ImageEncoderTest.java`
  - `client-common/src/test/java/dev/becerritoo/minemories/client/InstaxEncoderTest.java`
  - `client-common/src/test/java/dev/becerritoo/minemories/client/PersonalWebhookClientTest.java`
  - `common/src/test/java/dev/becerritoo/minemories/common/AlbumArchiveTest.java`
  - `common/src/test/java/dev/becerritoo/minemories/common/MapPaletteCodecTest.java`
  - `common/src/test/java/dev/becerritoo/minemories/common/ProtocolTest.java`
  - `paper/src/test/java/dev/becerritoo/minemories/paper/CameraServiceTest.java`
  - `paper/src/test/java/dev/becerritoo/minemories/paper/CameraStoreTest.java`
  - `paper/src/test/java/dev/becerritoo/minemories/paper/ImageSanitizerTest.java`
  - `paper/src/test/java/dev/becerritoo/minemories/paper/ServerSceneRendererTest.java`
  - `paper/src/test/java/dev/becerritoo/minemories/paper/SettingsTest.java`
  - `paper/src/test/java/dev/becerritoo/minemories/paper/UploadRateLimiterTest.java`

- **非翻译对象**：`LICENSE`（MIT，Copyright (c) 2026 Becerritoo）、`gradlew`、`gradle/wrapper/*`、`.gitignore`、`.gitattributes`、`settings.gradle`、根与五个子项目的 `build.gradle`、`.github/workflows/*.yml`、`client-common/src/main/resources/minemories.client.mixins.json`、Fabric 和资源包 `assets/`。保留第三方工具、工作流命令、机器标识、模型与纹理，不替换外部依赖内容。

## 实际修正与剩余工作

- **已修正说明**：贡献指南的 JDK 版本由 21 校正为 25；中文协议补充快门与分片长度含义；中文指南区分旧相册缩略图与当前地图持久化；配置注释不再将真实取景限定为 Fabric，注明消息模板与 `give-map` 的实际使用范围。涉及文件见上表。
- **未修复运行时问题**：审查表的 4 项 P0、8 项 P1、11 项 P2 和 3 项 P3 为下一阶段决策依据。优先保护配置、存档和物品，再讨论曝光结算、交付回执与重载策略；后续再用实际性能数据安排优化。

## 构建与验证

本批为一次开发者本地化；只读文档不作为构建输入。验证目标是确认非注释源码和配置值不变、中文导航及协议与基线对应，并执行现有构建和测试。环境为 Debian 13（ARM64，Android PRoot），OpenJDK 25.0.5.1，Gradle Wrapper 9.6.0。

|检查|本地结果|
|---|---|
|与 Git 基线对比|通过。去掉独立行注释后，53 个 Java 文件与 3 个配置文件逐行相同；原有 Java 注释均已中文化。`LICENSE` 未改。`git diff --check` 未报告已跟踪差异的空白错误。|
|文档静态检查|通过。检查 23 个 Markdown 文件中的 218 处相对引用（含标题锚点）、代码围栏配对、七个版本标题及原协议的八段字段块。未检查外链或实际渲染 Mermaid。|
|完整构建 `./gradlew clean test release --no-daemon --console=plain`|**未通过**。首次 Wrapper 下载重定向时 TLS 握手中断。通过官方 `downloads.gradle.org` 获取同版本文件并对照官方 SHA-256 后使用原 Wrapper 重试。此次 Gradle 成功启动，配置 `:forge` 时 Minecraft Mavenizer 的 `extractServer` 经 `MavenCache.downloadFile` 抛出 `HttpConnectTimeoutException: HTTP connect timed out`，5 分 14 秒后退出。属于构建工具下载依赖的连接超时，日志未明确具体下载地址；不是已有证据能归因于源码编译的问题。未进入全项目测试或生成 release 产物。|
|独立运行既有 JUnit 测试|**23/23 通过**，0 跳过、0 失败。完整构建被阻塞后，用仓库外临时目录、`javac --release 25 -encoding UTF-8`、JUnit Platform Console 1.11.4 和项目声明版本的 SQLite JDBC 3.49.1.0，直接编译运行可独立执行的七个现有测试类。未修改测试、构建脚本或项目依赖。此结果不能替代完整 Gradle 验证。|

已运行：`AlbumArchiveTest`（2）、`MapPaletteCodecTest`（4）、`ProtocolTest`（6）、`ImageEncoderTest`（2）、`InstaxEncoderTest`（3）、`CameraStoreTest`（5）、`UploadRateLimiterTest`（1）。

尚未运行：`PersonalWebhookClientTest`（2）、`CameraServiceTest`（1）、`ImageSanitizerTest`（4）、`ServerSceneRendererTest`（2）、`SettingsTest`（6），共 15 个测试。未完成完整平台编译、四个 JAR 和资源包打包验证；未进行 Paper、三个加载器、Geyser 或 Discord 实机联调。不能据此声称所有平台功能已验证无回归。

下一步在可访问 Forge 及其依赖仓库的环境执行原完整构建命令，保留所有模块和检查，不需为网络问题改版本。完整构建通过后再按审查清单逐项处理运行时风险。
