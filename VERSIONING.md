# Minemories 版本策略

采用[语义化版本](https://semver.org/lang/zh-CN/)。`gradle.properties` 中的 `minemories_version` 是统一版本来源。`common`、`client-common`、Fabric、Forge、NeoForge、Paper 和资源包一起发布，同批客户端与插件必须使用相同基础版本。

- **PATCH**（如 `1.0.1`）：向后兼容的修复，不改变协议，无需迁移或管理员操作。
- **MINOR**（如 `1.1.0`）：新增功能，兼容同一主版本的客户端与数据。
- **MAJOR**（如 `2.0.0`）：协议、配置、物品签名身份或持久化格式存在不兼容变更且无法自动迁移。

`Protocol.VERSION` 独立于项目版本。若现有客户端不再兼容，应提升主版本，或明确提供协商与兼容机制。Minecraft 目标版本和加载器依赖不是协议号。

## 发布流程

1. 更新 `minemories_version` 和 [CHANGELOG.md](CHANGELOG.md)，同步[中文日志](CHANGELOG.zh-CN.md)。Modrinth 工作流按 `## [版本]` 提取条目，请保持原格式。
2. 推送 `main` 后等待 GitHub Actions 的 CI 对应提交通过，确认四个 JAR、CraftEngine 内容包和独立资源包齐全。
3. 稳定版发布前分别确认 Fabric、Forge、NeoForge 可用同一协议版本连接 Paper。未完成实机验证时只发布 Review 预览版并注明限制。
4. 在已通过主线 CI 的发布提交上创建签名或带注释的 `vX.Y.Z` 标签。`vX.Y.Z-review.N` 标签复用同一提交的主线 CI 产物，生成 SHA-256 校验清单并发布为 GitHub Pre-release。其他标签沿用原流程：推送标签后，GitHub Actions 校验标签与项目版本一致，构建并附上产物和 SHA-256 校验和。

不同内容或不同协议的构建不得复用同一版本号。
