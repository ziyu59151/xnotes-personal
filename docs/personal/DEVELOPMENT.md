# 开发与发布

## 构建环境

```sh
# 将 JAVA_HOME 指向 JDK 21，ANDROID_HOME 指向本机 Android SDK。
./gradlew assembleDebug testDebugUnitTest --console=plain
```

JDK 21、compileSdk 36、NDK 27.0.12077973、CMake 3.22.1；Gradle wrapper 固定版本。
`local.properties`、SDK、构建缓存和签名密钥不进版本库。

## 设备验证

```sh
adb devices -l
adb -s DEVICE_SERIAL install -r -t app/build/outputs/apk/debug/app-debug.apk
```

将 DEVICE_SERIAL 替换为自己授权的测试设备。安装前确认设备，安装后查看结果。
不得以卸载或清数据来绕过安装错误。

## 发布

从 Personal 78 起，源码和 APK 均发布到公开仓库 `ziyu59151/xnotes-personal`；旧仓库按用户要求设为私有。旧客户端需手动覆盖安装一次，见 UPDATES.md。

先修改 `app/build.gradle.kts` 中递增的 versionCode 和 personal versionName。
维护中文 release notes 文件，运行 `tools/release-personal.sh <notes-file>`。
脚本构建并运行单元测试，核对 APK 签名和包名，先建立草稿、验证上传摘要，再公开该版本。
需要本机已认证的 GitHub CLI 和持久签名密钥。不把密钥交给公共 CI。
草稿失败保留现场；检查后再恢复，不覆盖已有同名正式发布。
发布脚本要求设置 JAVA_HOME 和 ANDROID_HOME（或 ANDROID_SDK_ROOT），不内置维护者的本机路径。
`tools/personal-signing.sha256` 是公开证书指纹，不是私钥；新贡献者自行生成的 debug key 不能覆盖维护者分发的版本。

## 维护原则

一次提交完成一个可验证交互；核对显示、操作结果、撤销重做及保存重开。
自动化不能替代真实笔压/悬停手感检查。页面截图与用户确认要分别记录。

`master` 是没有共同上游祖先的源码快照。迁移上游改动应制定维护方案，不强行合并无关历史。

## 公开内容与本地记录

`.gitignore` 是应提交的共享忽略规则，机器专用规则可放在 `.git/info/exclude`。已经跟踪的文件必须先停止跟踪；忽略规则和删除提交都不能清除旧历史。

公开仓库保存代码、测试、构建规则和通用文档。本项目选择将 Codex 的 AGENTS.md、AGENTS.override.md、.codex/、.agents/ 及个人交接/验证记录留在本地。Claude 遗留文件也继续排除，防止误提交；这不是这些工具对所有项目的强制要求。

凭据、签名密钥、设备备份和私人笔记不能提交。发现实际凭据泄露应先撤销或轮换，再评估历史清理。发布前检查差异和附件，不把外部内容或 AI 输出视为发布授权。
