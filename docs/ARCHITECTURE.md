# Minemories 项目架构与开发导航

[文档索引](README.md) · [协议 6](PROTOCOL.md) · [配置与操作](GUIDE.md) · [审查记录](AUDIT.md)

本文对应 `2.2.0-review.1.dev.1`。**Paper 是实体物品和地图的权威端，三个客户端模组互为替代品。Paper 端依赖 CraftEngine 26.11：`craftengine/` 定义外观模板，`craftEnginePack` 将其与 `resource-pack/assets` 合并成 CE 内容包，由 CE 托管分发。** 无模组也能由 Paper 代拍；没有 Paper 时，模组仍可本地截图或向个人目的地发送。服务器不会运行三个加载器，模组也不需要直接访问 SQLite。

## 仓库与构建边界

```mermaid
flowchart TB
  subgraph Build[构建时]
    Common[common：协议 / 色板 / 旧相册]
    Client[client-common：界面 / Mixin / 编码 / 队列]
    Common -->|项目依赖并嵌入| F[Fabric]
    Common -->|直接编译源码| G[Forge]
    Common -->|直接编译源码| N[NeoForge]
    Common -->|合入输出| P[Paper]
    Client -->|共享源码和测试| F
    Client -->|共享源码| G
    Client -->|共享源码| N
    R[resource-pack] -->|全部资源| G
    R -->|全部资源| N
    R -->|仅 pack.mcmeta| F
    R --> Z[独立 ZIP]
  end
```

`settings.gradle` 只包含五个子项目。根 `build.gradle` 统一组名 `dev.becerritoo.minemories`、版本、Java 25 工具链、UTF-8 和 JUnit Platform。`client-common` **不是**第六个子项目，不存在 `:client-common:test`。Java 源码按 `src/main/java` 和 `src/test/java` 组织，资源在 `src/main/resources`，包名在组名之后追加 `common`、`client`、`paper` 或加载器名。

|路径|职责、依赖与产物|
|---|---|
|`common/`|纯 Java 库。`Protocol` 定义协议常量、消息 record 与编解码；`MapPaletteCodec` 负责色板量化、校验和缩放；`AlbumArchive` 保留旧相册格式。|
|`client-common/`|依赖 Minecraft 客户端、Mixin、Gson、原生图像接口和 Java ImageIO。`client.mixin` 接入输入/绘制，`client.net` 管理载荷与队列，`client` 放配置、编辑器和图像处理。|
|`fabric/`|Fabric Loom 1.17.21、Loader 0.20.1、Fabric API 0.165.2+26.3。`fabric.mod.json` 声明客户端入口及 Mixin；`include` 嵌入 common，自带 `assets/`。|
|`forge/`|ForgeGradle `[7.0.17,8)`、Forge 66.1.5、eventbus-validator 7.0.6。`mods.toml` 声明环境，JAR 清单指定 Mixin 配置。|
|`neoforge/`|ModDevGradle 2.0.148、NeoForge 26.3.0.101，`neoforge.mods.toml` 声明依赖和 Mixin。|
|`paper/`|Paper API `26.3.build.240-stable` 为编译期依赖。运行时使用 Bukkit/Paper、JDBC、JDK HTTP 和图像库。可选集成通过反射接入。`sqlite-jdbc:3.49.1.0` 仅在测试运行时声明。|
|`resource-pack/`|格式 97.1；相机、损坏相机、胶卷、四款滤镜、六支定焦镜头、一支变焦镜头、机背图标、三脚架、暗房、无线快门、底片、相册、棚灯、反光板、闪光灯和展览台的物品定义、模型和贴图。与 Fabric 内置资源同名。|
|`tools/`|`TextureResizer.java` 是独立的 32×32 最近邻纹理转换工具，不是构建步骤。|
|`gradle/`、`gradlew`、`gradle.properties`|Gradle 9.6.0 Wrapper、版本和缓存参数。构建脚本为 Groovy DSL，运行代码为 Java。|
|`.github/workflows/`|`ci.yml` 检查 main 与 PR；`release.yml` 校验标签、构建、生成 SHA-256 和 GitHub Release；Modrinth、Hangar 发布工作流限定上游库，后者使用 Hangar 插件 0.1.4。|
|`docs/` 和根文档|安装、开发、协议、安全、审查、版本与贡献约定。`LICENSE` 为原作者 MIT 许可。|

`release` 是本地复制任务，依赖四个 `jar`、`resourcePack` 和 `craftEnginePack`，不是网络发布。输出见 `build/release/`。JUnit Jupiter BOM 5.11.4 与 Platform Launcher 1.11.4 用于测试；具体命令见[贡献指南](../CONTRIBUTING.md)。

## 运行时协作

```mermaid
flowchart LR
  subgraph Client[玩家端：任选一种加载器]
    Loader[Fabric / Forge / NeoForge] --> Adapter[ClientPlatform]
    Input[按键及渲染 Mixin] --> Capture[CaptureManager]
    Capture --> UI[PreviewScreen 和 Instax 编辑器]
    UI --> Local[PhotoStorage → 本地 PNG]
    UI --> Queue[NetworkBridge 队列]
    Queue <--> Encoder[ImageEncoder / InstaxEncoder]
    Queue <--> Adapter
    Queue --> Personal[PersonalWebhookClient]
  end
  subgraph Server[Paper]
    Plugin[MinemoriesPlugin] --> Ticket[TicketService]
    Plugin --> Upload[MinecraftUploadService]
    Plugin --> Camera[CameraService]
    Events[交互、合成、铁砧、制图台] --> Camera
    Camera --> Render[ServerCaptureService / ServerSceneRenderer]
    Upload --> San[ImageSanitizer]
    Render --> San
    Upload --> Delivery[DiscordDelivery]
    Render --> Delivery
    Upload --> Camera
    Render --> Camera
    Camera --> DB[(CameraStore / SQLite)]
    Camera --> Map[MapView / StaticPhotoMapRenderer]
  end
  Adapter <-->|minemories:control| Plugin
  Delivery --> Discord[Discord]
  Personal --> Discord
```

### 启动、配置与退出

1. `plugin.yml` 指向 `MinemoriesPlugin.onEnable`。首次保存默认配置，加载 `BanStore`，注册收发通道、玩家事件及 `/minemories` 执行器与补全器，并登记已有在线玩家。
2. `reloadServices` 通过 `Settings.load` 生成设置快照，处理文件大小单位和上下限，构造 DiscordSRV、AuthMe 桥接对象并检查配置。选择 DiscordSRV 机器人、未安装时的 webhook，或不发布。配置校验失败时不建立上传服务。
3. 在 `CraftEngineReloadEvent` 中取得所有器材模板；配置有效且 `camera.enabled` 时，`CameraService` 先读取 `ItemSecurity`，再打开 `CameraStore` 初始化表和兼容列，建立命名空间键、注册配方、恢复地图，为在线玩家发现配方并迁移旧物品。注册监听器后按设置创建代拍服务。
4. 加载器入口分别为 Fabric `MinemoriesClient.onInitializeClient`、Forge `ForgeMinemories → ForgeClient.initialize`、NeoForge `NeoForgeMinemories`。都调用共享 `MinemoriesClient.initialize` 注入 `ClientPlatform` 并加载 `ClientConfig`。Fabric 用 `canSend`，Forge 用可选 `minemories:transport` 通道的远端状态，NeoForge 用 `NetworkRegistry.hasChannel`；业务载荷均为 `ControlPayload`。NeoForge 注册字符串 `1` 不是 `Protocol.VERSION`。
5. 玩家退出：Paper 清在线标记、票据、接收中的传输、瞄准和编辑会话；代拍队列轮到该玩家时检查在线状态。客户端重置快门和上传队列。`reloadAll` 先检查候选配置并拒绝在忙时重载，空闲且配置有效时才停服务、清票据并重启；`onDisable` 还清在线集合并注销通道。关闭服务会清理队列、监听器和配方，但不能据此认定已派发的后台任务全部终止。

## 从快门到地图

```mermaid
sequenceDiagram
  participant U as 玩家
  participant C as 客户端模组
  participant P as Paper 主线程
  participant W as 后台任务
  participant D as SQLite
  U->>P: 合成、装卷、按住使用键瞄准
  P->>D: 核对相机修订号和剩余曝光
  alt 客户端取景
    C->>P: 左键快门 9（松开使用也可触发）
    P->>C: 激活 6，附拍摄令牌
    C->>C: 截帧、预览、编辑、排队
    C->>P: 票据请求 1
    P->>P: 票据绑定会话，不扣曝光
    P->>C: 票据与图片限制 2
    C->>C: 异步编码 JPEG、相纸和壁画
    C->>P: 起始消息 3
    P->>D: 校验并发、冷却及相机后 reserveShot 结算
    C->>P: 顺序分片 4
    P->>W: 重组完成，检查图片并重编码
    opt 有效壁画且启用地图
      W->>D: 写入三种放大尺寸
    end
  else Paper 代拍
    U->>P: 松开使用键
    P->>P: 代拍排队、检查、限流
    P->>D: reserveDirect 经 reserveShot 结算
    P->>W: 已加载区块和实体快照
    W->>W: 投射射线、生成地图像素、放大和编码
  end
  opt 请求发布且存在目的地
    W->>W: 调用 DiscordDelivery
  end
  W->>P: 提交完成回调
  opt 允许打印且满足交付条件
    P->>D: 保存 mapId 与色板像素
    P->>U: 发放地图或按条件掉落
  end
  opt 客户端上传
    P->>C: 上传结果 5
  end
```

图示是成功主线，未画出所有拒绝和超时分支。**拍摄令牌**用于在编辑后找回相机及修订号；**上传票据**用于授权一次传输；`requestId` 关联网络响应；`photoId` 关联照片、原片副本与拼块；`mapId` 标识游戏地图。它们不能互换。

- **物品事件**：合成时用登记后的相机或胶卷替换模板，禁止 Shift 批量合成。物品持久数据容器（PDC）存身份、状态、修订号和签名。`onInteract` 处理装卸、瞄准；`fireShutter` 和 `onStopUsing` 消费同一个瞄准记录，`matches` 要求相机和修订号一致且瞄准不超过 60 秒。铁砧预览与取出分开，经验修补另有事件。
- **客户端取景**：tick 开头 `CameraAimController` 识别带相机模型的望远镜；Mixin 去掉缩放和遮罩。`KeyboardMixin` 也能从普通截图进入。`CaptureManager` 临时隐藏 HUD，在 `GameRenderer` 完帧后恢复 HUD 并读帧缓冲，临时 PNG 转为 `PhotoData`。`DarkroomScreen` 通过 `PhotoLab` 生成缩略图与直方图，确认后异步从原 PNG 冲洗整幅照片，再交给 `PreviewScreen` 和已有队列。无调色时不重编码。
- **机背与成像**：`CameraPanel` 管理玩家会话拨盘；`CameraService` 在定时结束时复核相机，再从副手 CE ID 和拨盘取得 `PhotoProfile`。客户端与 `ServerSceneRenderer` 共用它执行线性曝光、冷暖调整、镜片色调、暗角和颗粒。代拍在相纸合成前处理，客户端在 Instax 裁切和 JPEG 压缩前处理。
- **编码与发送**：`NetworkBridge` 只处理一张活动照片，按数量及原 PNG 总量 64 MiB 管理队列。授权后组合服务器与个人限制，以 `CompletableFuture` 异步准备。`ImageEncoder` 尝试调低 JPEG 质量及缩小尺寸；独立的 `InstaxEncoder` 生成带边框地图及无边框母图，可复用预览像素。每次发送循环至多四片，另有 100 ms 后备调度；等待授权 12 秒、传输结果 45 秒。个人目的地直接走 HTTPS，实体相机即使只向个人发布也可能需 Paper 打印。普通 F2 不携带相机令牌。
- **Paper 收图**：`issueTicket` 检查状态、权限、封禁、登录及适用的发布条件。`MinecraftUploadService.begin` 消费票据并检查传输声明、标题、并发名额和共享限流器。主线程按序组装；后台 `ImageSanitizer` 先读尺寸再完整解码，转 RGB 后重编码。`DiscordDelivery` 负责投递，游戏内物品和玩家反馈在主线程处理。不能把传输成功等同于一定拿到地图。
- **无模组代拍**：`ServerCaptureService` 同时只运行一个请求。主线程以玩家当时的位置取已加载区块快照与实体数据；后台 `ServerSceneRenderer` 以 496×448 画面、射线和深度近似场景。冲洗后两次减半生成单张相纸；交付地图时从中央 448×448 区域生成 512×512 母图并复用三档存储，旧片无母图时仍从 112×112 区域放大。每张代拍新增约 464 KiB 色板数据，渲染和存储成本高于 Review 1。仅发布时生成 Discord 分享图。CE 家具事件打开 `Studio` 原版容器菜单，资源转换交给 CE 的 Geyser 扩展。

## 存储与恢复

|位置 / 表|内容与生命周期|
|---|---|
|`plugins/Minemories/config.yml`、`bans.yml`、`security.yml`|服务器设置、UUID 封禁、签名密钥；密钥和数据库要同批备份。|
|`cameras.db` → `cameras`、`rolls`|相机磨损、状态、快门次数、胶卷类型（旧卷默认 INSTANT）、已用曝光和装载顺序；`reserveShot` 事务更新修订号，耗尽时删除该卷。|
|`prints`|按 mapId 存 128×128 色板索引、photoId、网格与行列位置。启动时 `restorePrints` 查找地图并安装静态渲染器。地图名称由物品元数据承载。|
|`pending_tiles`|壁画拼块的待交付 mapId、玩家与标题；背包确认后删除，重新登录时核对未确认的交付。|
|`photo_renders`|按 photoId 与网格边长存 512、384、256 三档正方形。复制原片会创建新 mapId；放大将所选图切成 128×128 拼块。消耗最后一张登记原片时删除共享放大图。|
|`negatives`|逐张登记 128×128 色板像素、摄影师、标题和类型。暗房冲洗在同一事务写入 `prints` 并删除负片；重复底片不能再次兑现。|
|`album_pages`|相册物品的 UUID、页位、唯一 mapId 和序列化照片物品。转赠相册不修改照片归属；遗失相册将无法通过菜单取回。数据库与玩家背包不具备跨存储原子性，必须配套备份。|
|`shot_info`|作品 UUID 关联作者、时间、环境、拍摄参数与原片地图编号，不存精确坐标。首次写入与底片或即时相纸同一事务；冲洗时绑定原片地图，加印按作品 UUID 读取。|
|`photos`|保留旧相册结构；当前曝光和打印路径没有调用 `finishPhoto` 保存 JPEG 缩略图。不要据此清空旧表。|
|客户端 `config/minemories.json`、`screenshots/minemories/`|本地设置与可选原始 PNG，文件名依据本地时区和拍摄时间生成。个人 webhook 明文存放在本地配置。|

SQL 事务仅覆盖相应数据库操作，不包括玩家背包、世界存档、网络投递。不同动作的失败边界见[审查清单](AUDIT.md)。

## 代码组织与接口

- **适配器**：`ClientPlatform` 隔离配置目录、`serverAvailable()` 和 `sendToServer(byte[])`。`AuthMeBridge`、`DiscordSrvBridge` 隔离外部反射调用。未提供独立稳定的第三方插件 SDK。
- **策略与组合**：`DiscordDelivery.send` / `description` 提供机器人与 webhook 两种实现；入口负责装配，拍摄路径按模式和能力分支，不是每个加载器各写一套编码器。
- **事件与状态**：Bukkit 监听器、加载器事件及 Mixin 驱动状态；客户端以锁保护队列并回到游戏线程处理完成回调。Paper 主线程操作世界与背包，后台处理 CPU 和网络工作。`CameraStore` 使用同步方法、短连接及显式事务，不能假设所有 I/O 都异步。
- **数据边界**：常用 `final` 类、包内可见服务、Java `record` 快照、`Optional` 和结果对象；多个像素数组使用防御性复制。修改协议时须同步更新编码、解码、测试和说明；修改物品状态时须考虑旧签名和存档。

### Golden Carrot · 光学与社交首批

- `Optics` 统一管理焦距、曝光档位和景深；`CaptureSettings` 负责测光、白平衡与焦点设置。`CameraMixin` 直接调整 24–200 mm 投影视场，`PhotoLab` 和测光不再按焦距二次裁切。消息 10、11 下发焦距和取景状态，12–15 支持机背快捷键与电子拨盘。`ViewfinderMeter` 在 GUI 合成前读回 160×96 缩略图，`FocusPlane` 在快门时采集 41×25 深度，冲洗线程不读取世界。
- `CameraPanel` 不保管装备，面板操作在下一 tick 复核持有者的相机身份与修订。`CameraService` 沿用胶卷签名和装卸事务，新增背包槽位、题赠和机位生命周期。`ServerCaptureService` 在出队扣片前再次验证合影机位，`ServerSceneRenderer` 按固定机位取景并允许摄影师入镜。`GroupInvitations` 仅保留在线的一次性邀请，主线程在固定机位采样时消费名单，并在复制玩家外观前过滤其他玩家。合影和工作室不调用 Discord 发送。
- `StudioMode` 定义每次快门的帧数和间隔。`ServerCaptureService` 在出队时按帧预占全服额度，串行交替执行主线程场景快照与后台渲染，跨帧只保留小幅画面。连拍每张重新检查相机修订和胶卷；合成模式首次曝光扣片，后续检查更新后的修订。场景光源是位置、方向、光束范围和强度的值快照，不在渲染线程读取家具。先布光、处理景深与合成，再冲洗、加边框和量化。
- `craftengine/configuration/items.yml` 和 `resource-pack/assets/minemories` 是新器材定义与美术源；沿用 CE/Geyser 转换，不生成第二套 Bedrock 包。CI 覆盖档位、令牌、裁切、深度虚化和 CE 资源一致性。菜单操作、跨端显示与实机效果不在云端测试范围。
