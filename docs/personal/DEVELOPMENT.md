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
