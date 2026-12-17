# Minemories 项目工作规范

- 仅通过 GitHub Actions（`.github/workflows/ci.yml`）执行构建、自动化测试和打包。禁止在本地运行 Gradle、手动编译或打包。构建结果与产物以对应提交的 Actions 记录为准。
- 不在本地搭建或运行 Minecraft 服务端进行联调，也不将实机测试作为交付前提。运行时 Bug 由用户直接反馈，再根据具体问题修复。
