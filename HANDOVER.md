> **接手后的当前说明（2026-12-03）**：本文件保留为历史记录。
> 当前构建/安装/发布以 [开发说明](docs/personal/DEVELOPMENT.md) 为准，数据保护见 [保存与备份](docs/personal/DATA.md)。
> 迁移必须另行备份现有签名密钥；主分支与上游无共同祖先，不能直接照本文 merge；
> 端口和安装问题仅为当时本机观察。插值优化不需要 root。笔尖双击的撤销隔离仍需边界验证。

# xnotes 个人定制版 — 迁移与复现手册

这份文档记录这次会话里做过的**全部工作**：从零搭起来的工具链、代码改了哪些地方、怎么重新构建和安装、设备侧要准备什么、以及哪些事没做完。换一台电脑时按第 4 节从头做一遍就能得到完全一样的结果。

---

## 0. 一分钟概览

| 项目 | 位置 / 值 |
|---|---|
| 代码仓库 | `/Users/ziyu/Documents/deepseek-harness/default-workspace/projects/xnotes-android` |
| GitHub（私有） | https://github.com/ziyu59151/xnotes-personal |
| 上游项目 | https://github.com/shardulvs/xnotes-android（MIT，基线 0.9.12 / commit `324c0dc`） |
| 构建产物 | `app/build/outputs/apk/debug/app-debug.apk`（debug，约 62MB，包名 `com.xnotes.debug`） |
| 工具链 | `.../default-workspace/toolchain/android-sdk`（3.2GB） |
| 截图存档 | `.../default-workspace/projects/screens/`（本轮所有验证截图） |
| 目标设备 | OPPO Pad 6，`OPD2601`，Android 17，序列号 `BY99TKXKZHMR89FM` |

关键点：**debug 版包名是 `com.xnotes.debug`**，和 Play 版 `com.xnotes` 并存，互不影响，装坏了卸载即可，不会丢原版笔记。

---

## 1. 代码变更总览

相对上游 0.9.12：**19 个文件，+1089 / −37 行**，其中 4 个新文件。

```
CHANGES.md                                         |  28 +   新增
README.md                                          |   5 +   顶部加"个人修改版"说明
app/src/main/AndroidManifest.xml                   |  14 +   双击广播权限 + receiver
app/src/main/java/com/xnotes/EditorActivity.kt     |  84 +   笔尖双击手势、文本菜单渲染
app/src/main/java/com/xnotes/canvas/InteractionController.kt | 154 +-  套索圈、缩放、命中判定
app/src/main/java/com/xnotes/core/geometry/SmoothLoop.kt     |  39 +   新增：闭合样条
app/src/main/java/com/xnotes/core/tools/ToolbarLayout.kt     |  51 +-  新默认布局 + 占位项
app/src/main/java/com/xnotes/platform/PenGestures.kt         |  55 +   新增：OPPO 广播接收
app/src/main/java/com/xnotes/settings/Settings.kt            |  21 +-  布局预设迁移 + 色板数量
app/src/main/java/com/xnotes/ui/Backstage.kt                 | 245 +-  侧边栏主题/文件夹
app/src/main/java/com/xnotes/ui/CanvasMenus.kt               | 121 +   新增：横条文字菜单
app/src/main/java/com/xnotes/ui/Editor.kt                    |  55 +-  撤销标记、缩放入口、tick
app/src/main/java/com/xnotes/ui/Labels.kt                    |   3 +   新工具项文案
app/src/main/java/com/xnotes/ui/PenPresets.kt                | 163 +   新增：粗细/色盘/缩放按钮
app/src/main/java/com/xnotes/ui/Popups.kt                     |  16 +-  笔弹层去掉宽度与颜色
app/src/main/java/com/xnotes/ui/Toolbar.kt                   |  53 +-  宽度工具、颜色入口
app/src/main/java/com/xnotes/ui/ToolbarCustomizer.kt         |   3 +   新工具项图标
app/src/main/res/values-b+zh+Hans/strings.xml                |   8 +
app/src/main/res/values/strings.xml                          |   8 +
```

### 1.1 手写笔

- **笔尖双击切换橡皮擦**（任何笔都能用）：`EditorActivity.dispatchTouchEvent` 跟踪笔尖两次轻点（260ms 内、位移 <24dp、单指），命中后调用 `Editor.onPenDoubleTap()`；两次点击留下的墨点通过 `Editor.undoMark()/undoTo()` 从撤销栈精确撤回（只撤这两笔，绝不误伤别的）。
- **只认笔尖**：手指双击不触发，避免连点工具栏撤销时误切换。
- **OPPO Pencil 笔身双击**：`PenGestures.kt` + 清单里的 `OplusPenReceiver`，监听 `com.oplus.ipemanager.action.PENCIL_DOUBLE_CLICK`。实测该服务**只向 OPPO 签约应用发广播**（权限是 normal，但发送端有白名单），所以在 OPPO 上收不到是系统限制，不是代码问题；留着不影响别的设备。

### 1.2 工具栏（对齐 GoodNotes）

- 默认布局：`首页 · 侧边栏 ‖ 钢笔 荧光笔 橡皮擦 ‖ 套索 形状 文本 ‖ 插入 ‖ 粗细三点 · 三色 ‖ 撤销 重做 搜索 ‖ ⚙`
- **粗细三点常驻**：图形是三条粗细递增的圆头横线（不是圆点，避免和颜色混淆），点任意一档**切回钢笔并应用该宽度**；点当前档打开宽度工具自己的弹层（细调滑杆）。
- **颜色三圈**：点别的颜色直接切；点当前颜色打开 **15 色盘（3×5）+ 自定义颜色**，和工具栏共用同一份 `PalettePopup`。
- 笔的弹层只剩笔设置：压感、防抖、不透明度、发光、缩放比例；荧光笔等仍保留自己的宽度滑杆。
- **迁移机制**：`ToolbarLayout.DEFAULT` 改动后必须把 `Settings.TOOLBAR_PRESET` 加 1，否则老设备上的已存布局不会更新（本轮已从 1 走到 5）。
- 隐藏但可在自定义里找回：虚线笔、书法笔、速度笔、收尖笔、平移、选择、截图、插入空白、文本框、消失墨迹、胶带、直尺、激光笔、扫描文档。
- 工具栏宽度高亮曾有一个 bug：`toolConfigs` 是普通 Map 不是 Compose state，改宽度不触发重组。已用 `Editor.toolConfigTick` 修复。

### 1.3 套索

- **保留手绘的闭合圈**，用 `SmoothLoop.kt` 的 Catmull-Rom 闭合样条平滑，替代原来的包围方框。
- 套索选中的内容**只显示虚线圈**，不再有 8 个缩放手柄、不再自动弹出图标栏。
- **笔在圈内点一下** 或 **手指长按圈内** → 弹出横向文字条：`颜色 · 缩放 · 剪切 · 复制 · 删除 │ 更多工具`。
  - 颜色：15 色盘 + 自定义（直接 `restyleSelection`）。
  - 缩放：把虚线圈换成**虚线方框**，右下角出现**圆形按钮 + 双向斜箭头**（函数 `doubleArrowPath` 生成，非手绘）；拖动时**两轴独立**缩放（`obbResizeFree`），横拖只改宽、竖拖只改高、斜拖按比例同时改，连续无跳变。
  - 更多工具：复制一份、置顶/置底、组合/取消组合、裁剪、编辑文字、复制为图片、锁定。
- 命中判定用**圈内多边形**（`Geometry.pointInPolygon`），不是包围盒。

### 1.4 侧边栏（对齐 Notability）

- 结构：`首页 / 最近` 在上，中间 **主题**（彩色圆点 + 笔记数），下面 **文件夹**（缩进），底部 `回收站/偏好设置/关于` 不变。
- 数据直接读磁盘文件夹树：主题 = 根目录下的文件夹，文件夹 = 其子文件夹，两级。
- 主题右侧 **`+`** → 「新建主题 / 新建文件夹」；**长按主题或文件夹** → 重命名。
- 主题颜色按名字哈希固定分配（6 色循环），刷新不会变色。
- 刷新时机：切换文件夹、新建/重命名后（`subjectEpoch`）。

---

## 2. 这台机器上装了什么

### 2.1 Homebrew（用户级）

| 包 | 版本 | 用途 |
|---|---|---|
| `openjdk@21` | 21.0.13.1 | Gradle/AGP 编译 |
| `android-platform-tools` | adb 37.0.3 | 连设备、装 APK |

`/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home` 是 JAVA_HOME。

### 2.2 Android SDK（**不在** Homebrew，直连 Google 下载）

目录：`/Users/ziyu/Documents/deepseek-harness/default-workspace/toolchain/android-sdk`，共 3.2GB。

| 组件 | 版本 | 必需性 |
|---|---|---|
| cmdline-tools | 21.0（`commandlinetools-mac-15641748_latest.zip`） | 必需 |
| platform-tools | 37.0.3 | 必需 |
| platforms;android-36 | compileSdk 36 | 必需 |
| build-tools;36.0.0 | AGP 8.12 默认 | 必需 |
| **ndk;27.0.12077973** | 与 `app/build.gradle.kts` 的 `ndkVersion` 严格一致 | **必需**（有 tree-sitter 的 C 代码） |
| cmake;3.22.1 | 同上，`externalNativeBuild` 指定 | **必需** |

> 踩过的坑：`brew install --cask android-commandlinetools` 会卡在 `formulae.brew.sh` 的索引刷新（一个 curl 挂了十分钟），与下载量无关。改成直连 `dl.google.com` 后 145MB 只用 12 秒。

---

## 3. 构建与安装

### 3.1 构建（每次改完代码）

```bash
cd /Users/ziyu/Documents/deepseek-harness/default-workspace/projects/xnotes-android

export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME=/Users/ziyu/Documents/deepseek-harness/default-workspace/toolchain/android-sdk

./gradlew assembleDebug --console=plain
```

- 首次构建约 12 分钟（下载 Gradle 8.13 + 依赖 + 编 NDK），之后增量 **2–20 秒**。
- 产物：`app/build/outputs/apk/debug/app-debug.apk`。
- `local.properties` 里写死了本机 SDK 路径，**不进版本库**，换机要重写：
  ```
  sdk.dir=/你的/Android/sdk
  ```

### 3.2 安装到设备（ColorOS 上的正确姿势）

```bash
A="adb -P 5038"          # 端口问题见 3.3；新机器一般直接用 adb 即可
$A push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/t.apk
$A shell pm install -r -t /data/local/tmp/t.apk
$A shell am start -n com.xnotes.debug/com.xnotes.MainActivity
```

> **不要用 `adb install`**：在这台 ColorOS 机器上流式安装会挂死（等 8 分钟无响应），而 `adb push` 能跑满 35MB/s。`push` + `pm install` 立刻成功。

### 3.3 本机特有的 adb 端口问题

`127.0.0.1:5037` 被一个 TIME_WAIT 状态占死（`bind` 报 `Address already in use`，但 `lsof` 看不到监听），所以本次会话全程用 `-P 5038`。**新机器大概率没有这个问题**，直接用默认端口即可；若遇到同样报错，`adb -P 5038 ...` 是现成的绕法。

### 3.4 设备侧准备

1. 设置 → 关于本机 → 连点版本号开开发者选项。
2. 开发者选项 → 打开「USB 调试」。
3. 插线后平板弹「允许 USB 调试吗」→ 勾选「一律允许」→ 允许。
4. `adb devices` 出现 `device`（不是 `unauthorized`）即可。

---

## 4. 换一台电脑从零复现

```bash
# 1) JDK + adb
brew install openjdk@21 android-platform-tools

# 2) Android SDK（只要这些，约 3GB）
export SDK="$HOME/android-sdk"
mkdir -p "$SDK/cmdline-tools"
curl -L -o /tmp/clt.zip https://dl.google.com/android/repository/commandlinetools-mac-15641748_latest.zip
unzip -q /tmp/clt.zip -d /tmp/clt && mv /tmp/clt/cmdline-tools "$SDK/cmdline-tools/latest"
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
yes | "$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" --licenses
"$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" \
  "platform-tools" "platforms;android-36" "build-tools;36.0.0" "ndk;27.0.12077973" "cmake;3.22.1"

# 3) 代码（私有仓库，需要登录 gh 或提供 token）
gh auth login
git clone https://github.com/ziyu59151/xnotes-personal.git
cd xnotes-personal
echo "sdk.dir=$SDK" > local.properties

# 4) 构建 + 装
export ANDROID_HOME="$SDK"
./gradlew assembleDebug
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/t.apk
adb shell pm install -r -t /data/local/tmp/t.apk
```

> macOS（Intel 与 Apple Silicon 通用）用 `commandlinetools-mac-*.zip`；Linux 换成 `commandlinetools-linux-*.zip`，Windows 用 `-win`。JDK 17 或 21 都可以（项目编译目标是 17）。

---

## 5. 版本与依赖速查

| 组件 | 版本 |
|---|---|
| Gradle | 8.13（wrapper 自带） |
| AGP | 8.12.3 |
| Kotlin | 2.2.21 |
| compileSdk / targetSdk / minSdk | 36 / 36 / 26 |
| NDK | 27.0.12077973 |
| CMake | 3.22.1 |
| JDK | 21（17 亦可） |

---

## 6. 改完之后怎么自测

| 功能 | 步骤 |
|---|---|
| 笔双击 | 任意笔记页面，用笔尖任意位置快速点两下 → 切到橡皮擦、两个墨点消失；再双击回原工具 |
| 工具栏粗细 | 点三档横线中的任意一档 → 切回钢笔并应用；点当前档 → 弹细调滑杆 |
| 工具栏颜色 | 点非当前色 → 直接切；点当前色 → 15 色盘 + 自定义 |
| 套索 | 画一圈 → 笔点圈内或手指长按 → 横条菜单；拖动 → 只移动 |
| 缩放 | 菜单点「缩放」→ 虚线圈变虚线方框 + 右下角圆按钮；横/竖/斜拖分别只改宽/高/同时改 |
| 侧边栏 | 主题右侧 `+` 新建主题/文件夹；长按主题或文件夹重命名；点任意一级进入该文件夹 |

---

## 7. 已知限制与未完成

1. **OPPO 笔身双击**：系统只对签约 App 广播，第三方收不到；已保留接收代码，不影响其他设备。
2. **无限画布**未接入新的套索交互，也未接入"双击撤销墨点"（画布有独立撤销栈，混用会撤错）。
3. **拖动排序**未做（真移动文件归属，比 UI 排序复杂）。
4. **右下角新建 FAB 未隐藏**：它同时是新建笔记的唯一入口；要照 Notability 改成右上角「+ 新建」才能去掉。
5. **套索闭合曲线**目前是 Catmull-Rom 采样（每段 8 点），手感优化阶段计划解锁 root 后对比几种插值。
6. 缩放时**框边缘与指尖**可能有半个 margin 的偏差（`obbResizeFree` 不处理 chrome margin），需要时再补。
7. 工具栏/侧边栏的**默认值迁移**靠版本号，改默认布局记得 +1（见 1.2）。

---

## 8. 排障

| 现象 | 原因 / 处理 |
|---|---|
| `Unresolved reference` 一片，指向文件前部 | 多半是文件里有**未闭合的块注释**把后半段吞了（本次就踩过一次双写 `/**`）。`grep -c '/\*'` 与 `'\*/'` 数量不等就能确认 |
| `adb device` 显示 `unauthorized` | 平板没点「允许」，或需撤销 USB 调试授权后重插 |
| `adb install` 卡住 | 用 `push` + `pm install`（见 3.2） |
| 构建报找不到 NDK/CMake | `sdkmanager` 装的版本必须与 `app/build.gradle.kts` 里写死的完全一致 |
| 改了默认布局但设备没变 | `TOOLBAR_PRESET` 没加 1（见 1.2） |
| 推送 GitHub 报 `index-pack failed` | 上游完整历史 117MB 的 pack 传不上去；当前仓库已是单提交历史，增量推送正常 |

---

## 9. 迁移时到底要拷什么

- **必须**：`projects/xnotes-android`（或直接 `git clone` 私有仓库）。
- **建议**：`projects/screens/`（本轮所有验证截图，见下表），便于对照 UI。
- **不必拷**：`toolchain/android-sdk`（3.2GB，按第 4 节重装更快更干净）、`app/build/`、`local.properties`。
- **留在本机的**：`upstream-history` 分支（上游完整历史，用于将来 merge、`git remote add upstream` 后即可用）。

### 截图索引（`projects/screens/`）

| 文件 | 内容 |
|---|---|---|
| `xnotes-debug-running.png` | 首次跑起来的 debug 版 |
| `xnotes-toolbar-goodnotes.png` | 工具栏按 GoodNotes 重排的第一版 |
| `xnotes-toolbar-width-colors.png` | 粗细+颜色搬上工具栏（五点版本） |
| `xnotes-toolbar-width-lines.png` | 粗细改三条横线、宽度常驻 |
| `xnotes-toolbar-final.png` | 最终工具栏（主题/文件夹之后） |
| `xnotes-pen-presets.png` | 曾放在笔弹层里的三档粗细+三色（已移出） |
| `xnotes-width-popup.png` | 宽度工具自己的弹层（细调滑杆） |
| `xnotes-palette-15.png` | 15 色盘（笔弹层时期） |
| `xnotes-colour-palette.png` | 15 色盘（点当前颜色时） |
| `xnotes-width-toggle-fixed.png` | 宽度高亮 bug 修复后的三档切换 |
| `xnotes-scale-grip.png` | 缩放按钮（圆底双向箭头） |
| `xnotes-subjects-sidebar.png` | 侧边栏主题/文件夹初版 |
| `xnotes-subjects-open.png` | 点主题后高亮并进入该文件夹 |
| `xnotes-subject-dots.png` | 主题改彩色圆点 + `+` 后 |
