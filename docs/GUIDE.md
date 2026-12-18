# 玩家与服务器管理员指南

**简体中文** | [English](GUIDE.en.md) | [Español](GUIDE.es.md) · [文档索引](README.md)

## 安装与配置

此分支面向 Minecraft Java 26.3 和 Java 25。四个 JAR 分开发放，在[上游版本页](https://github.com/Becerritoo/Minemories/releases)核对游戏版本和 SHA-256。不要把客户端 JAR 放进 Paper。

### CraftEngine

CE 注册 `minemories:camera`、`minemories:camera_broken`、`minemories:film_roll` 及下方的负片、滤镜、定焦镜头、三脚架、暗房、无线快门、底片和相册。升级时请同步覆盖 CE 内容包，缺少任何模板会阻止新相机服务启动。相机和胶卷通过工作台配方登记并签名；`/minemories give` 可发放相机和即时相纸；`/ce give` 只会给出外观模板。不要在 CE 中重复注册同一配方。旧物品在验证通过后接入 CE，不要手动改签名或数据库。

本分支的 Paper 插件必须安装 [CraftEngine 26.11](https://github.com/Xiao-MoMi/craft-engine/releases)。升级前停服，成套备份世界、插件目录（含 `cameras.db` 及其 WAL、`security.yml`）。请使用本分支同一次构建的 Paper JAR 与 CE 包，而非上游旧包。

1. 将 CE 插件放入 `plugins/`，解压 `minemories-craftengine-<version>.zip` 到 `plugins/CraftEngine/resources/`，确认 `minemories/pack.yml`、`minemories/configuration/items.yml`、`minemories/configuration/furniture.yml` 和 `minemories/resourcepack/assets/` 同级归属。将 `minemories-paper-<version>.jar` 放入服务器 `plugins/`，重启一次，检查 `plugins/Minemories/config.yml`。已安装的服务器请对照[带中文注释的默认配置](../paper/src/main/resources/config.yml)手动合并，勿覆盖自己的设置。
2. 不发布到 Discord 时，保持 webhook 为空、保留地图发放并关闭代拍自动发布。若已装 DiscordSRV，机器人仍可能用作客户端主动发布的目的地。下例是要合并的片段，**不要重复定义同名 YAML 节点**。

```yaml
server-name: "Golden Carrot（金胡萝卜）"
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
4. 运行 `/minemories reload`，再用 `/minemories status` 检查传输、发布目的地和相机状态。配置无效或拍摄传输尚未结束时重载会被拒绝。使用 `/ce reload all` 生成并按 CE 的托管设置分发合并包，客户端接受资源包。不要把 CE 内容包当作原版资源包直接发送，也不必重复推送独立 ZIP。模组仍含模型。基岩互通使用 CraftEngine 配套 Geyser 扩展转换与分发，不要再部署另一份手工转换包。
5. 玩家按加载器选择 `minemories-fabric-<version>.jar`、`minemories-forge-<version>.jar` 或 `minemories-neoforge-<version>.jar` 放入 `mods/`。Fabric 另装 Fabric API。建议与 Paper 采用同一发行版本。

**流量与画质**：默认 JPEG 目标 `200K`，允许 `64K`–`500K`。可填字节数或 `0.25M`、`200KiB` 等，K、KB、KiB 都按 1024 计算。目标是软限制，JPEG 硬上限固定 500 KiB；地图与壁画另计。默认最大 1920×1080，最多 2,073,600 像素，调高宽高时须同时检查像素上限。默认个人冷却 10 秒，全服每分钟 20 次，客户端上传并发 2。上传票据默认 30 秒，和编辑会话不是同一个期限。

## 相机与胶卷

加入时自动发现配方，可在工作台配方书中查找。请逐件合成，不用 Shift 批量取出。相机配方可左右镜像：

```text
金锭      遮光玻璃    金锭
铜锭      望远镜      铜锭
红石粉    钻石        荧石粉
```

一卷即时相纸默认可拍 12 张：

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

### Golden Carrot 金胡萝卜摄影社

主手拿已登记相机，输入 **`/minemories camera`** 打开摄影面板。Java 和 Geyser 玩家都可以只用单击完成操作，不需要管理员权限、副手或左右键组合。背包内放入胶卷，点「装卷」选择背包中已登记的胶卷；点「退卷」取回最后装入的胶卷。原来的副手操作保留。点「快门」沿当前朝向拍摄，普通代拍是否自动发布到 Discord 由服主配置决定。

**互通服**：采用 `camera.capture-mode: AUTO`、启用 `camera.server-renderer.enabled`、`render-entities` 与 `give-map`。没有 Java 模组时由 Paper 代拍，玩家以简化造型呈现，不含真实皮肤和客户端光影。CE 负责转换标准物品模型和图标；交互使用原版箱子菜单，Java 的 HUD、暗房不会变成基岩原生界面。已有配置不会覆盖，服名可手动改为上面的 `server-name`，新照片会显示服名与摄影师。

**定焦镜头**：工作台四角放铜锭，上下放遮光玻璃，中央放望远镜。左右各放一份同种材料：紫水晶碎片 → 50 mm（日常）、金胡萝卜 → 85 mm（人像）、钻石 → 135 mm（长焦）。对应 CE ID 为 `minemories:prime_50`、`prime_85`、`prime_135`。自带 35 mm；把镜头放进背包，点「定焦」循环选择，无须把道具交给菜单。物品移走时回到内置视角。Java 客户端通过中心裁切模拟焦距，长焦会降低输出分辨率；Paper 通过缩小射线视场实现，不增加区块加载距离。

**好友合影**：合成 `minemories:tripod`，既可随身携带定时合影，也可放置后配对无线快门。

```text
空     红石粉   空
铁锭   铜锭     铁锭
木棍   空       木棍
```

1. 建议先选 35 mm，面对合照位置，打开面板点「好友合影」。固定此时的眼部位置和方向，10 秒倒计时，机位有粒子和提示音。
2. 松开潜行，主手保持相机，走到镜头前转身；再次潜行取消。保持同世界、距机位不超过 12 格。离开、丢失三脚架、机位被实心方块封住或换机校验失败均会取消。忙时在代拍队列出队时采集场景。
3. 合影只在游戏内交付照片或底片，不自动发布到 Discord。普通代拍仍沿用原设置。制图台用照片和空地图加印一份，和朋友交换。
4. 主手拿一张登记的 1×1 照片，背包备一个普通墨囊，输入 **`/minemories note 记得我们第一次在金胡萝卜过冬吗？`**。最多 64 字，签名自动添加，不改像素或标题。题赠在物品说明中，一张只能写一次，复印会保留签名，建议先复印再分别留言。不会同步到其他已存在的副本。

### 即时相纸与负片

`/minemories` 进入摄影中心。主手持相机点「相机面板 → 装卷」，从背包选择胶卷。机背显示下一张使用的胶卷和总余片；先装先用，退卷不改变胶卷类型。下表的材料替换基础胶卷配方顶行中间的纸，其他八格不变。

|顶行中央|胶卷|感光度|容量|游戏内交付|
|---|---|---|---|---|
|纸|即时相纸 `film_roll`|可调|默认 12|直接交付照片|
|向日葵|日光彩负 `film_daylight`|ISO 100|36|清透、高饱和底片|
|金胡萝卜|人像彩负 `film_portrait`|ISO 400|24|暖色、柔和底片|
|紫水晶碎片|夜景黑白 `film_mono`|ISO 800|18|高反差、明显颗粒的黑白底片|

旧胶卷按即时相纸处理。负片的 ISO 固定，AUTO 会调整快门保持中性亮度，M 模式按实际档位模拟曝光。拍摄时先处理滤镜，再应用胶片色彩。Java 请更新同批模组以获得胶片效果。开启 `give-map` 时，负片每次成功交付一张独立的 `studio_negative`，不用等整卷拍完；可以赠送给其他玩家冲洗。**底片只改变游戏内交付物，不会延迟或阻止原有的 Discord 发布或客户端本地保存。** 原片地图从交付开始约 8 秒逐渐显影，手持地图可观察；重启、加印和拼块直接显示最终画面。

### 暗房、相册与无线快门

下列配方每行从左至右，`—` 表示留空。家具使用 CE 地面放置规则，交互打开原版容器菜单。CE 与 Geyser 扩展负责资源转换；无需安装第二套基岩资源包。

|物品|第一行|第二行|第三行|
|---|---|---|---|
|暗房工作台 `studio_darkroom`|遮光玻璃、红石火把、遮光玻璃|铁锭、望远镜、铁锭|铜锭、炼药锅、铜锭|
|摄影相册 `studio_album`|皮革、线、皮革|纸、书、纸|皮革、线、皮革|
|无线快门 `studio_remote`|—、石按钮、—|铜锭、红石粉、铜锭|—、铁锭、—|

- **暗房**：与工作台交互，选择「冲洗底片」，点选底片，消耗 1 张普通纸，照片放回底片原位。也可选择 2×2、3×3、4×4 放大，选择照片后确认，消耗所选照片与 4、9、16 张普通纸。预留同等数量的空位；想保留原片请先加印。操作期间保持在工作台 6 格内。
- **相册**：主手使用相册或执行 `/minemories album`。三排分别收藏好友合照、旅行记录、服务器纪念，每排 9 张。点空页选择背包内的单张登记照片，点已收藏的照片取回原件，保留题赠与标题。不是创建副本。相册可转赠，持有者能取出内容，请妥善保管。
- **无线快门**：放置合影三脚架，交互选择左转或右转，每次 15°，镜头水平。携带无线快门，点「配对无线快门」，在同世界 12 格内主手拿相机，点面板的「无线快门」或使用 `/minemories shutter`。不等 10 秒，由服务器从架设位置代拍，沿用合影权限和不自动发布策略。出队时会检查设备和朝向；离线或重载服务后需重新配对。

### 合成与换镜

工作台中央放一块玻璃板，上下各一块铜锭，左右各放一份同种材料，四角留空。镜片靠 CE 身份识别，不是靠改名；使用不耗镜片，副手滤镜优先，没有副手滤镜时按面板选择。取景时提示镜片、曝光补偿与剩余张数，画面颜色在拍后冲洗时生效。

|左右材料|滤镜（CE 命名空间 `minemories`）|效果与建议场景|
|---|---|---|
|蜜脾|琥珀 · `lens_amber`|暖色高光，试试黄昏或火把下的人像|
|铁锭|银盐 · `lens_silver`|高反差黑白，适合矿井与建筑剪影|
|海晶砂粒|极地 · `lens_polar`|冷色调，突出海面和雪地的蓝色，不模拟真实偏振消反光|
|粉红色染料|复古 · `lens_fade`|提亮黑位，降低饱和度，适合旧相册风格|

### 机背面板（无需客户端模组）

- 上排显示胶卷、耐久和眼部方块的环境亮度（不是画面测光）。轻触循环、右键反向；选择背包里的镜头与滤镜可组合使用，设置在退出或服务重载后清除。
- AUTO 保留原亮度；A 光圈优先、S 快门优先自动配平另一档，M 全手动。参考 F4、1/125 秒、ISO 100。光圈 F2–F16、快门 1/30–1/2000 秒、即时相纸可调 ISO 100–6400；快门只模拟进光量，ISO 增加噪点。面板显示相对曝光；叠加补偿后按 ±6 EV 限幅。Paper 代拍利用中心区域射线深度模拟对焦和景深，35 mm AUTO 保持原效果，客户端不模拟深度虚化。
- 另有曝光补偿 ±2 EV（半档）、冷暖 −2 至 +2、颗粒 0–2、暗角开关、普通定时 0/3/10 秒（结束时按当时视角拍摄）。定时期间保持同一相机，潜行可取消，不扣片。普通定时不同于合影固定机位。

### 客户端暗房

装有本版模组时，取景器以金角和三分线标出 Instax 中央 124∶112 裁切区，浅灰区域仍保留在 PNG 和 Discord 图中，定焦镜头外的深灰区域会裁掉。启用滤镜或调色后自动进入暗房；普通相机预览可按 **Lab** 进入，不影响 F2 普通截图。

- 下方为缩略图的亮度直方图，左暗右亮，红色两端提示极暗或极亮像素。**A / B** 切换原片与冲洗预览，回到 B 后按 **确认调整** 确认。可单独调整本张照片的曝光、冷暖、颗粒和暗角，滤镜由拍摄时所持镜片决定。
- **重置参数** 还原快门时的设定。从预览重进 Lab 后，**返回** 放弃本轮调整。再次冲洗始终使用未调色的底片，而非重复叠加。底片只在本次编辑中保留，不额外写入磁盘。
- 确认后，本地 PNG、Discord、Instax 地图和壁画母图均以冲洗结果为源。缩略图颗粒、压缩和地图色板会造成视觉差异。原来的 **Editar Instax** 仍只调整地图与母图。无模组的 Paper 代拍直接按机背设置冲洗，不提供暗房预览。

## 预览、打印与壁画

在世界中也可按普通截图键（默认 `F2`），`Ctrl + F2` 保留原版全景操作，世界外保留普通截图行为。默认服务器要求实体相机，普通截图可用于个人发布。启用隐藏 HUD 后捕获下一帧；可写标题、选择坐标、本地副本和下次截图是否隐藏 HUD。代拍没有预览或标题，按服务器配置自动发布。

预览可切换全幅照片和 Instax。用编辑按钮或齿轮进入编辑器，选择柔和、均衡、锐利，或调整双三次/Lanczos 滤镜、锐度、对比度、饱和度与抖动。客户端将中央画面缩放到 124×112，再映射到 128×128 地图色板。Instax 编辑设置仅作用于地图图像，不改变 Discord JPEG。发送时任务进入本地队列，可在后台处理。保存的 PNG 可达数 MB，保存在 `screenshots/minemories/`；Discord 图片会被压缩，服务器托管时还会重新编码。

|在制图台放入|得到什么|
|---|---|
|一张 1×1 原片 + 空地图|保留原片，另得独立 mapId 的副本；有母图时两张均可放大|
|可放大原片 + 恰好 4、9 或 16 张纸|消耗该原片，分别获得 4、9 或 16 张无边框地图；预留相应背包空位，按行列拼接|

照片可以在铁砧改名、交易、装框。拼块可用原版机制复制，不能继续放大。客户端实体相机提供 512×512 母图，最后一张登记原片被放大或销毁时清理共享源图。没有独立母图的 Paper 代拍照片也支持按需放大，使用中央正方形像素，不会增加原始画面细节。重启后按数据库中的地图编号恢复像素，不依赖原胶卷。请同时备份世界、`cameras.db` 和 `security.yml`，详见[存储说明](ARCHITECTURE.md#存储与恢复)。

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
|`/minemories` 或 `/minemories menu`|玩家打开摄影中心；控制台无参数查询状态|
|`/minemories help`|列出当前权限可用的子命令|
|`/minemories camera`|主手持相机打开机背|
|`/minemories note <留言>`|主手持照片，消耗普通墨囊题赠|
|`/minemories album`|主手持相册打开收藏页|
|`/minemories shutter`|触发已配对的三脚架|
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
