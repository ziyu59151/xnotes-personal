# 开发与发布

## 本机环境

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME=/Users/ziyu/Documents/deepseek-harness/default-workspace/toolchain/android-sdk
./gradlew assembleDebug testDebugUnitTest --console=plain
```

JDK 21、compileSdk 36、NDK 27.0.12077973、CMake 3.22.1；Gradle wrapper 固定版本。
`local.properties`、SDK、构建缓存和签名密钥不进版本库。

## 当前平板

```sh
adb -P 5038 devices -l
adb -P 5038 -s BY99TKXKZHMR89FM push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/xnotes-personal.apk
adb -P 5038 -s BY99TKXKZHMR89FM shell pm install -r -t /data/local/tmp/xnotes-personal.apk
adb -P 5038 -s BY99TKXKZHMR89FM shell am start -n com.xnotes.debug/com.xnotes.MainActivity
```

本机 Git 直连偶发失败时，读取 `scutil --proxy`，按当前系统代理为单次 Git 命令传入 `-c http.proxy=...`；不要改写历史来绕过网络问题。

5038 和 push 安装是本机已验证的绕法，不是所有 Android 设备的要求。安装前确认设备，安装后查看结果。
不得以卸载或清数据来绕过安装错误。

## 发布

从 Personal 78 起，源码和 APK 均发布到公开仓库 `ziyu59151/xnotes-personal`；旧仓库按用户要求设为私有。旧客户端需手动覆盖安装一次，见 UPDATES.md。

先修改 `app/build.gradle.kts` 中递增的 versionCode 和 personal versionName。
维护中文 release notes 文件，运行 `tools/release-personal.sh <notes-file>`。
脚本构建并运行单元测试，核对 APK 签名和包名，先建立草稿、验证上传摘要，再公开该版本。
需要本机已认证的 GitHub CLI 和持久签名密钥。不把密钥交给公共 CI。
草稿失败保留现场；检查后再恢复，不覆盖已有同名正式发布。

## 维护原则

一次提交完成一个可验证交互；核对显示、操作结果、撤销重做及保存重开。
自动化不能替代真实笔压/悬停手感检查。页面截图与用户确认要分别记录。

`master` 是历史重建后的快照分支，`upstream-history` 保存本地原始谱系。
两者没有共同祖先。旧 HANDOVER 中直接 merge 上游的操作已经过时。
后续建立从上游基线派生的维护分支并迁移个人改动，不强行合并无关历史。

## AI 助手调研 · 2026-12-04

用户希望在书写工具栏打字和笔宽之间增加 DeepSeek 入口，菜单先提供“助手”；打开后左侧保留文档，右侧显示 dsh，整个 Xnotes 文档库作为工作区。目前仅调研，尚未接入或在平板验证。

- 社区已有安卓内置运行时移植，参考 [DSH Mobile](https://github.com/sorsama/deepseek-harness-mobile/blob/main/harness/ON-DEVICE.md) 和 [Android 原生移植](https://github.com/Soodok/Deepseek-Harness-Local-Android)。这不等于官方安卓支持或本机验证。
- 独立验证用户账号登录、模型响应、重启保留登录。[官方账号组件](https://github.com/deepseek-ai/deepseek-harness/blob/master/packages/account/deepseek-account/README.md)提供浏览器及本地回调；API key 接入不能证明账号登录可用。
- 保持 targetSdk 36；不照搬降至 28 以执行私有目录二进制的移植方式。评估 APK 打包运行时、ABI、原生依赖和生命周期，参见 [Android 执行限制](https://developer.android.com/about/versions/10/behavior-changes-10#execute-permission)。
- 工作目录不是安全边界。通过受控笔记工具访问文档库；账号凭据、设置、备份不属于工作区。禁用任意 shell、插件安装及绕过工具的文件读写；如保留任意执行能力，需独立身份隔离方案及越界访问测试。
- 助手可检索整个文档库，但需通过 Xnotes 解析笔记；手写识别、PDF 提取另行验证。建议首版只读；后续修改经过编辑器接口和撤销机制，避免直接改正在自动保存的原文件。
- OpenTabs/TabStrip 管理现有分屏和标签。助手作为独立面板接入，不伪装成笔记编辑器，不丢弃原右侧文档。先验证运行时、登录和权限边界，再接工具栏与自动分屏。
- 本地运行的是 agent 后端，模型推理仍需联网。
