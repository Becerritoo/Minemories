# 玩家与服务器管理员指南

**简体中文** | [English](GUIDE.en.md) | [Español](GUIDE.es.md) · [文档索引](README.md)

## 安装与配置

此分支面向 Minecraft Java 26.3 和 Java 25。四个 JAR 分开发放，在[上游版本页](https://github.com/Becerritoo/Minemories/releases)核对游戏版本和 SHA-256。不要把客户端 JAR 放进 Paper。

### CraftEngine

CE 注册 `minemories:camera`、`minemories:camera_broken`、`minemories:film_roll` 和下方四枚滤镜。升级时请同步覆盖 CE 内容包，缺少任何模板会阻止新相机服务启动。相机和胶卷必须通过原工作台配方或 `/minemories give` 生成带数据库身份和签名的物品；`/ce give` 只会给出外观模板。不要在 CE 中重复注册同一配方。旧物品在验证通过后接入 CE，不要手动改签名或数据库。

本分支的 Paper 插件必须安装 [CraftEngine 26.11](https://github.com/Xiao-MoMi/craft-engine/releases)。升级前停服，成套备份世界、插件目录（含 `cameras.db` 及其 WAL、`security.yml`）。请使用本分支同一次构建的 Paper JAR 与 CE 包，而非上游旧包。

1. 将 CE 插件放入 `plugins/`，解压 `minemories-craftengine-<version>.zip` 到 `plugins/CraftEngine/resources/`，确认 `minemories/pack.yml`、`minemories/configuration/items.yml` 和 `minemories/resourcepack/assets/` 同级归属。将 `minemories-paper-<version>.jar` 放入服务器 `plugins/`，重启一次，检查 `plugins/Minemories/config.yml`。已安装的服务器请对照[带中文注释的默认配置](../paper/src/main/resources/config.yml)手动合并，勿覆盖自己的设置。
2. 不发布到 Discord 时，保持 webhook 为空、保留地图发放并关闭代拍自动发布。若已装 DiscordSRV，机器人仍可能用作客户端主动发布的目的地。下例是要合并的片段，**不要重复定义同名 YAML 节点**。

```yaml
server-name: "我的服务器"
camera:
  enabled: true
  required-for-server: true
  capture-mode: AUTO
  capture-session-seconds: 900
  durability: 64
  roll-slots: 3
  roll-capacity: 12
  repair-per-gold: 8
  server-renderer:
    enabled: true
    max-distance: 48
    max-queue: 4
    discord-upscale: 4
    render-entities: true
    publish-to-discord: false
    give-map: true
```

3. `AUTO` 优先选择监听通道的模组，否则代拍；`CLIENT` 要求兼容模组；`SERVER` 强制代拍。AUTO 回退和 SERVER 强制代拍都要确认渲染器可用。`give-map` 同时影响客户端实体相机。代拍逐张处理，仅取已加载区块，不能还原客户端光影、资源包和粒子特效。
4. 运行 `/minemories reload`，再用 `/minemories status` 检查传输、发布目的地和相机状态。配置无效或拍摄传输尚未结束时重载会被拒绝。使用 `/ce reload all` 生成并按 CE 的托管设置分发合并包，客户端接受资源包。不要把 CE 内容包当作原版资源包直接发送，也不必重复推送独立 ZIP。模组仍含模型。Bedrock 资源显示和按键映射需在实际 Geyser 环境核对。
5. 玩家按加载器选择 `minemories-fabric-<version>.jar`、`minemories-forge-<version>.jar` 或 `minemories-neoforge-<version>.jar` 放入 `mods/`。Fabric 另装 Fabric API。建议与 Paper 采用同一发行版本。

**流量与画质**：默认 JPEG 目标 `200K`，允许 `64K`–`500K`。可填字节数或 `0.25M`、`200KiB` 等，K、KB、KiB 都按 1024 计算。目标是软限制，JPEG 硬上限固定 500 KiB；地图与壁画另计。默认最大 1920×1080，最多 2,073,600 像素，调高宽高时须同时检查像素上限。默认个人冷却 10 秒，全服每分钟 20 次，客户端上传并发 2。上传票据默认 30 秒，和编辑会话不是同一个期限。

## 相机与胶卷

加入时自动发现配方，可在工作台配方书中查找（相机可试 `camara`）。请逐件合成，不用 Shift 批量取出。相机配方可左右镜像：

```text
金锭      遮光玻璃    金锭
铜锭      望远镜      铜锭
红石粉    钻石        荧石粉
```

一卷胶卷默认可拍 12 张：

```text
空地图    纸          空地图
墨囊      荧石粉      墨囊
空地图    红石粉      空地图
```

- 主手持相机，副手持胶卷，潜行右键装入；潜行左键取出最后装入且未用完的胶卷。默认可装三卷，先用最早装入的胶卷，最后一次曝光后自动消耗并换卷。
- 按住右键举起相机，使用原版望远镜姿势。模组会去掉缩放与遮罩，左键按快门；无模组时松开右键。潜行松开可取消。附近玩家能听到快门并看到闪光。
- 客户端编辑会话默认 15 分钟，可设 60–7200 秒；绑定玩家和相机修订号，断线失效。上传开始前保持原相机在主手。**票据不扣曝光；通过上传开始检查后扣除，之后传输或发布失败不自动退款。**
- 基础耐久 64。铁砧每个金锭默认恢复 8 点，耗费 `1 + 使用的金锭数` 级经验。可用“耐久”和“经验修补”附魔。耐久耗尽时保留胶卷并切换为损坏模型，维修后再用。

## 摄影工坊

**快速上手**：先装胶卷，再把滤镜放到副手。主手拿相机，潜行右键打开机背面板，按普通方式拍照。副手是已登记的胶卷时仍优先装卷。没有镜片或调色设置时，保留原快速预览路径。

### 合成与换镜

工作台中央放一块玻璃板，上下各一块铜锭，左右各放一份同种材料，四角留空。镜片靠 CE 身份识别，不是靠改名；使用不耗镜片，换下副手即恢复自然色。取景时提示镜片、曝光补偿与剩余张数，画面颜色在拍后冲洗时生效。

|左右材料|滤镜（CE 命名空间 `minemories`）|效果与建议场景|
|---|---|---|
|蜜脾|Ámbar · `lens_amber`|暖色高光，试试黄昏或火把下的人像|
|铁锭|Plata · `lens_silver`|高反差黑白，适合矿井与建筑剪影|
|海晶砂粒|Polar · `lens_polar`|冷色调，突出海面和雪地的蓝色，不模拟真实偏振消反光|
|粉红色染料|Retro · `lens_fade`|提亮黑位，降低饱和度，适合旧相册风格|

### 机背面板（无需客户端模组）

- 上排显示镜片、胶卷余量和玩家眼部所在方块的亮度（0–15）。建议值只作参考，不代表被摄物的光线，也不会自动改动曝光。
- 中排左键升档、右键降档：曝光 −2 至 +2 EV（半档）、冷暖平衡 −2 至 +2、颗粒 0–2、暗角开关、定时 0/3/10 秒。红石重置，绿色按钮关闭面板。调整立即生效，按玩家保留到退出或相机服务重载。
- 定时拍照仍需手持同一相机。倒计时可转身构图，潜行取消，不扣胶卷。倒计时结束时读取副手滤镜，代拍排队时保存该次调色参数，场景仍在出队时取样。

### 客户端暗房

装有本版模组时，取景器以金角和三分线标出 Instax 中央 124∶112 裁切区，灰色区域依然保留在全幅 PNG 和 Discord 图中。启用滤镜或调色后自动进入暗房；普通相机预览可按 **Lab** 进入，不影响 F2 普通截图。

- 下方为缩略图的亮度直方图，左暗右亮，红色两端提示极暗或极亮像素。**A / B** 切换原片与冲洗预览，回到 B 后按 **Revelar** 确认。可单独调整本张照片的曝光、冷暖、颗粒和暗角，滤镜由拍摄时所持镜片决定。
- **Restablecer** 还原快门时的设定。从预览重进 Lab 后，**Volver** 放弃本轮调整。再次冲洗始终使用未调色的底片，而非重复叠加。底片只在本次编辑中保留，不额外写入磁盘。
- 确认后，本地 PNG、Discord、Instax 地图和壁画母图均以冲洗结果为源。缩略图颗粒、压缩和地图色板会造成视觉差异。原来的 **Editar Instax** 仍只调整地图与母图。无模组的 Paper 代拍直接按机背设置冲洗，不提供暗房预览。

## 预览、打印与壁画

在世界中也可按普通截图键（默认 `F2`），`Ctrl + F2` 保留原版全景操作，世界外保留普通截图行为。默认服务器要求实体相机，普通截图可用于个人发布。启用隐藏 HUD 后捕获下一帧；可写标题、选择坐标、本地副本和下次截图是否隐藏 HUD。代拍没有预览或标题，按服务器配置自动发布。

预览可切换全幅照片和 Instax。用编辑按钮或齿轮进入编辑器，选择柔和、均衡、锐利，或调整双三次/Lanczos 滤镜、锐度、对比度、饱和度与抖动。客户端将中央画面缩放到 124×112，再映射到 128×128 地图色板。Instax 编辑设置仅作用于地图图像，不改变 Discord JPEG。发送时任务进入本地队列，可在后台处理。保存的 PNG 可达数 MB，保存在 `screenshots/minemories/`；Discord 图片会被压缩，服务器托管时还会重新编码。

|在制图台放入|得到什么|
|---|---|
|一张 1×1 原片 + 空地图|保留原片，另得独立 mapId 的副本；有母图时两张均可放大|
|可放大原片 + 恰好 4、9 或 16 张纸|消耗该原片，分别获得 4、9 或 16 张无边框地图；预留相应背包空位，按行列拼接|

照片可以在铁砧改名、交易、装框。拼块可用原版机制复制，不能继续放大。客户端实体相机提供 512×512 母图，最后一张登记原片被放大或销毁时清理共享源图。Paper 代拍没有这份母图。重启后按数据库中的地图编号恢复像素，不依赖原胶卷。请同时备份世界、`cameras.db` 和 `security.yml`，详见[存储说明](ARCHITECTURE.md#存储与恢复)。

## 客户端配置

首次启动在加载器配置目录创建 `minemories.json`，优先使用界面调整。文件使用 UTF-8，编辑前备份。以下是 `ClientConfig` v4 的默认值与允许区间。

|键|默认值与用途|
|---|---|
|`configVersion`|`4`，本地迁移标识，不是网络协议版本|
|`cleanHud`、`includeCoordinates`、`saveLocalCopy`|依次为 `true`、`false`、`true`：隐藏 HUD、附坐标、保留本地副本|
|`maxUploadWidth`、`maxUploadHeight`|1920（640–7680）、1080（360–4320），个人目的地输出限制|
|`jpegQuality`、`maxQueuedPhotos`|0.95（0.5–0.98）、5（1–20，含活动任务），原始 PNG 合计另限 64 MiB|
|`personalTargetFileBytes`、`personalCooldownSeconds`|204800 字节（64–500 KiB）、3 秒（0–300）|
|`destinationMode`|`AUTOMATIC` 按服务器通道是否可用选路；另有 `SERVER_ONLY`、`PERSONAL_ONLY`、`SERVER_AND_PERSONAL`。服务器拒绝并不等于自动改发个人频道|
|`personalWebhooks`|默认空数组，最多 10 项。每项含 `id`、`name`（最多 48）、`webhookUrl`（最多 512）、`enabled`。在齿轮菜单添加、测试、保存官方 Discord webhook|
|`instaxFilter`、`instaxDithering`|`LANCZOS`（可选 `BICUBIC`）、`true`|
|`instaxSharpness`、`instaxContrast`、`instaxSaturation`|0.50（0–1）、1.025 和 1.04（后两项均为 0.80–1.20）|

个人投递通过 HTTPS 直连 Discord，复用同一优化 JPEG，不受 Paper 的限制；实体相机仍可能通过 Paper 打印。**个人地址明文存储，不要分享配置文件。**

## 可选集成

安装 DiscordSRV 时复用其机器人会话。`channel-id` 留空使用 `Channels` 中的主频道；指定频道请用带引号的 17–20 位数字。机器人需要查看、发送、附加文件及嵌入链接的权限。下例要求发布到 Discord 的账号已绑定：

```yaml
discordsrv:
  channel-id: ""
  require-linked-account: true
authme:
  require-authenticated: true
```

使用兼容的 AuthMe 时先登录再申请；FastLogin 不需要专用配置，使用 Paper 会话最终 UUID。未安装 DiscordSRV 时可设置备用 webhook（仅示例，保持 `require-linked-account: false`）：

```yaml
discord:
  webhook-url: "https://discord.com/api/webhooks/ID/TOKEN"
```

例如消息可显示“玩家名 · 花了三天，灯塔终于完工了”、服务器、可选位置和绑定状态，附 JPEG。`privacy.allow-coordinates` 默认开启，玩家仍须选择；`privacy.show-player-uuid` 默认关闭。具体投递和内容审核见[安全说明](SECURITY.md)。

## 命令和权限

|命令|用途|
|---|---|
|`/minemories status`|查看传输、集成、封禁和相机状态|
|`/minemories reload`|重载设置并重建服务|
|`/minemories ban <玩家或UUID>`|禁止该 UUID 使用服务端摄影服务|
|`/minemories unban <玩家或UUID>`|解除限制|
|`/minemories give <在线玩家> <camera或rollo> [数量]`|发放登记物品；也接受 `camara`、`roll`，数量默认 1，限制为 1–64|

`minemories.use` 默认所有玩家拥有；`minemories.admin` 默认仅 OP，控制管理命令；`minemories.bypass.cooldown` 默认仅 OP，只跳过个人冷却，不跳过全局配额。

[构建与贡献](../CONTRIBUTING.md) · [版本策略](../VERSIONING.md) · [项目架构](ARCHITECTURE.md)。原作者 Becerritoo，采用 [MIT](../LICENSE)。

### 26.3 部署检查

- 先在副本安装 Paper、CraftEngine 和 Minemories，执行 `/ce reload all` 后检查 `/minemories status` 中相机已激活。启动日志若提示 JDBC 不可用，请核对目标 Paper 的 SQLite 驱动可见性，不要删除存档或密钥。不要把测试用驱动当成服务器插件。
- 分别用 Fabric、Forge、NeoForge 测试加入、按住瞄准、左键一次、关闭预览、上传打印、重连；`SERVER` 模式仍须代拍。无模组在 `AUTO` 下松手代拍，检查资源包接受和拒绝后的行为。Geyser 的按键与外观独立核验。
- 单独加入 AuthMe、DiscordSRV 后分别检查登录前后、绑定要求、纯打印和发布；启用了 AuthMe 但其 API 不可用时，要求登录的操作会暂停。未安装 AuthMe 的纯净服不受影响。
- 更换 CE 模板时保持 `spyglass`、`paper` 载体及 `item_model` 不变，避免启用会改写这些模型 ID 的混淆。用升级前的已签名相机和胶卷验证合成、装卸、磨损、维修与物品迁移。放大时如有未交付的拼块，腾出背包空间后重新加入；缺少对应世界地图时需检查备份。
