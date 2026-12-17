# 开发与贡献指南

感谢你参与 Minemories。普通构建无需发布令牌、Discord 服务或正在运行的游戏服务器。首次构建需要联网下载 Gradle、插件、游戏依赖和测试库。

## 云端构建

1. 首次使用 Fork 时，在仓库的 **Actions** 页面按提示启用工作流。普通 CI 只读仓库，不需要配置发布令牌。
2. 推送到 `main`、创建或更新 PR 会触发 `CI`。也可打开 [CI 工作流](https://github.com/GoldenCarrotMCS/Minemories/actions/workflows/ci.yml)，选择 **Run workflow** 和待构建分支。手动触发要求工作流已经合入默认分支，且操作者有写入权限。
3. GitHub 托管的 Ubuntu 运行器使用 Temurin 25 和仓库自带 Wrapper 运行完整测试及打包。成功后打开该次运行，在 **Artifacts** 下载 `minemories-<提交 SHA>`，解压后按平台选用。此操作不会创建 GitHub Release，也不会发布到 Modrinth 或 Hangar。
4. 若失败，在 `build` 作业中查看失败步骤及异常堆栈。若测试已生成 HTML 报告，下载 `test-reports-<提交 SHA>`；依赖下载或配置阶段失败可能没有报告。

## 从 Fork 开始（本地可选）

准备 Git 与 **JDK 25**，确认 `java -version` 和 `javac -version` 一致。仓库包含 Gradle 9.6.0 Wrapper，无需另装 Gradle。下例使用 POSIX shell；Windows 可使用 Git Bash 或 WSL，仓库未附 `gradlew.bat`。

```bash
git clone https://github.com/GoldenCarrotMCS/Minemories.git
cd Minemories
git switch -c docs/my-change
./gradlew clean test release
```

其他 Fork 请替换远端地址。从最新 `main` 建分支，避免混入不相关修改。根项目会先解析各平台插件；即使只跑一个子项目，也可能需要访问其他平台的 Maven 仓库。

## 修改位置与测试

|改动|先看这些入口|对应命令|
|---|---|---|
|消息、色板、旧相册|`common` 的 `Protocol`、`MapPaletteCodec`、`AlbumArchive`|`./gradlew :common:test`|
|拍摄、编辑、发布队列|`client-common` 的 `CaptureManager`、`PreviewScreen`、`NetworkBridge`|`./gradlew :fabric:test`（共享测试在 Fabric 下运行）|
|平台事件、注册、发送|`fabric`、`forge`、`neoforge` 的入口和 `ClientPlatform` 实现|`./gradlew :fabric:jar :forge:jar :neoforge:jar`|
|物品、地图、存储、渲染、投递|`paper` 的 `MinemoriesPlugin`、`CameraService`、`CameraStore`、`MinecraftUploadService`、`ServerCaptureService`|`./gradlew :paper:test`|
|资源包|`resource-pack` 及 Fabric 自带的 `assets/`|`./gradlew resourcePack craftEnginePack`|

`./gradlew clean check release` 可执行各项目的检查任务。与 CI 一致的提交前命令为 `./gradlew clean test release`，产物在 `build/release/`：

- `minemories-fabric-<version>.jar`
- `minemories-forge-<version>.jar`
- `minemories-neoforge-<version>.jar`
- `minemories-paper-<version>.jar`
- `minemories-resource-pack-<version>.zip`
- `minemories-craftengine-<version>.zip`（解压至 `plugins/CraftEngine/resources/`）

`release` 仅在本地汇总文件，不要求 `MODRINTH_TOKEN`。上游的 Modrinth 和 Hangar 工作流限制了仓库身份。构建日志中若先出现 Wrapper 下载或插件解析失败，应先排查网络和仓库可达性，不要删除模块、跳过测试或改游戏版本来消除错误。

## 提交前

1. 阅读[架构说明](docs/ARCHITECTURE.md)。区分加载器适配与共享逻辑；访问游戏世界、玩家、纹理和界面前确认线程归属。按现有包布局写 Java 和 JUnit 测试，源文件用 UTF-8。
2. 修改消息、持久格式或物品签名前先读[协议](docs/PROTOCOL.md)和[版本策略](VERSIONING.md)，同步评估三端、Paper 与旧存档。不要用生产存档做实验。
3. 改动尽可能聚焦，为行为变化补对应测试。网络或生命周期改动还要在隔离世界检查连接、取景、退出与重启恢复，记录实际验证的平台。仅运行单元测试不等于验证了客户端与 Paper 互通。
4. 不提交世界、日志、数据库、私人截图、生产配置、webhook、令牌或 `security.yml`。保留 MIT 许可与原作者署名。提交 PR 时说明原行为、新行为、测试结果及未验证事项。安全问题使用[私下报告渠道](SECURITY.md)。
