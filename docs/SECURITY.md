# 信任边界与备份

**简体中文** | [English](SECURITY.en.md) | [Español](SECURITY.es.md) · [私下报告](../SECURITY.md)

## Paper 管理的发布

服务器 webhook 留在 `plugins/Minemories/config.yml`，不作为协议字段发送。使用 DiscordSRV 时复用已有机器人会话，无需在 Minemories 配置中填写机器人令牌。玩家 UUID、名称和位置取自 Paper 会话。传输复用已有 Minecraft 连接，不额外监听端口。

- 每名玩家只保留一张待使用的上传票据。令牌由 256 位随机数据生成，短时有效，消费时移除，玩家断线时撤销待用票据。
- Paper 检查权限、封禁和适用的集成状态。接收阶段限制单个 UUID 的进行中传输、全局并发、个人冷却和每分钟总量。
- JPEG 上限 500 KiB，壁画数据另计。接收前核对声明长度和片数；分片至多 24 KiB，顺序和最后一片长度必须匹配。格式详见[协议](PROTOCOL.md)。
- `ImageSanitizer` 检查图片头，再由 `ImageReader` 读取宽高并判断像素数，然后解码、合成 RGB 并重新编码 JPEG。发布的是重新生成的图像，而非直接转发客户端文件。
- 相机与胶卷的身份、修订号及状态由 HMAC-SHA256 签名。SQLite 保存当前修订号；装卷、曝光等操作按事务推进状态。物品副本尚未使用时可能无法区分，状态变化后再使用旧修订副本会被判定失效。已打印的地图独立存在。

这些措施不能证明像素真的来自玩家屏幕，也不能证明标题来自官方客户端。标题按不可信文本处理，限制长度、按发送格式转义并禁用 Discord 提及。仍需社区审核、频道保留策略及适当的账号管理。

## 个人目的地

个人 webhook 以明文保存在 `config/minemories.json`，客户端通过 HTTPS 直连 Discord，不把个人地址发给 Paper。该投递不受服务器权限、封禁、配额、AuthMe 或 DiscordSRV 管理；本地队列、大小和频率限制不能替代服务端控制。不要在聊天、日志或公开工单中贴出配置。地址泄露后在 Discord 删除或重新生成。

## 管理与恢复

1. 已要求绑定 Discord 的社区可启用 `discordsrv.require-linked-account`。机器人只授予目标频道所需权限。按社区规模设置冷却和总量，使用有人工审核的频道。
2. 需要限制某个玩家时，撤销 `minemories.use` 或执行 `/minemories ban <玩家或UUID>`。封禁记录保存在 `plugins/Minemories/bans.yml`；这不是撤回已发消息或中止所有在途投递的命令。
3. 不公开含真实 webhook 的 `config.yml`；频道 ID 本身不是令牌。撤销服务器 webhook 后同步更新配置。
4. 在一致的停服快照中备份世界、`cameras.db` 和 `security.yml`，另保留配置及封禁记录。丢失签名密钥会影响已有物品验证；不得公开签名文件。恢复时先在隔离副本确认相机状态、地图编号及像素，再恢复线上操作。
