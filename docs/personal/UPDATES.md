# GitHub 应用内更新

## 用户体验

首页侧边栏左下方平时不显示更新项。进入首页或恢复前台时检查 GitHub，最多每 15 分钟一次。
检查失败保持安静；只有发现更高版本的正式发布且存在有效 APK 时，显示“有可用更新”。
点击后下载，显示进度，验证 SHA-256、包名、版本及签名后打开 Android 安装界面。
首次需允许 Xnotes“安装未知应用”；授权返回后再点“安装更新”。系统确认不能跳过。
取消安装后可再次点击安装；下载失败可重试。应用被系统结束时下载不保证继续，重开后重新获取。

## 发布协议

2026-12-04 用户明确授权公开源码仓库 `ziyu59151/xnotes-personal`，已完成并核对匿名访问。
从 Personal 78 起，`AppUpdates.kt`、发布脚本、README 下载和关于页反馈统一指向 `ziyu59151/xnotes-personal`。
用户要求旧仓库 `ziyu59151/xnotes-personal-releases` 改为私有，不再维持匿名更新。
77 及更早版本仍请求旧地址，改为私有后静默检查失败；必须从公开源码仓库手动覆盖安装 78 或更高版本一次，之后继续应用内更新。不要卸载或清除数据。
匿名下载仓库必须公开，不得把私有仓库 token 放进 APK。

- 正式 release tag：`personal-<versionCode>`，如 `personal-79`。
- 1.0.0 对应 versionCode 79、tag `personal-79`；展示版本独立于更新序号。后续版本继续递增 versionCode，保留现有包名和签名。
- APK asset：`xnotes-personal-<versionCode>.apk`，完整通用 debug APK，支持三种现有 ABI。
- 从 77 起同时提供相同字节的 `xnotes-personal.apk`，供 README 固定直链 `/releases/latest/download/xnotes-personal.apk` 使用；旧客户端继续按版本化名称检查更新。两个附件均核对远端 SHA-256 后才发布。
- 使用 GitHub asset 自带的 `digest: sha256:...` 和 `size`；无校验值的版本不提示更新。
- 草稿、预发布、旧版本及缺失 APK 的发布均忽略。
- 只接受配置仓库下精确匹配的 HTTPS 下载地址。
- APK 必须是 `com.xnotes.debug`，版本码与 tag 相符，签名与当前安装一致。

元数据来自 `https://api.github.com/repos/<owner>/<repo>/releases/latest`。
联网仅用于 GitHub 版本检查和用户点击后的 APK 下载，不发送笔记内容。

## 签名

无需商店账户或上架流程，但 Android 所有 APK 都必须签名。
本渠道继续使用已安装版本的本机 debug key，以维持现有覆盖更新能力。
这是小范围分发的简化方案；密钥遗失或替换会破坏更新连续性。
单独保管 `~/.android/debug.keystore`，不要提交仓库或放到公开下载处。
迁移开发机器时带走此密钥；不要用新机器自动生成的同名密钥代替。

不直接发布默认 release variant：它目前使用上游 `com.xnotes` 包名，不属于这个更新渠道。
