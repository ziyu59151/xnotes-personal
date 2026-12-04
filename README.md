# Xnotes · 个人定制版

基于 [shardulvs/xnotes-android](https://github.com/shardulvs/xnotes-android) 的个人手写笔记版本。
保留原作者精美的界面、笔记编辑能力和 MIT 许可，为自己与亲友调整日常交互。

<p align="center">
  <img src="docs/readme-banner.png" width="100%" alt="xnotes: a handwriting-first notebook for Android" />
</p>

<p align="center">
  <a href="https://github.com/ziyu59151/xnotes-personal/releases/latest/download/xnotes-personal.apk"><img src="docs/android-download.svg" width="240" alt="下载 Android 版 APK" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-orange?style=flat-square" alt="MIT License" /></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3ddc84?style=flat-square" alt="Android 8.0+" />
</p>

## 安装与更新

从[下载最新版 APK](https://github.com/ziyu59151/xnotes-personal/releases/latest/download/xnotes-personal.apk)直接获取安卓安装包。
本版包名 `com.xnotes.debug`，可以与原版共存；后续直接覆盖安装，避免卸载丢失应用存储中的笔记。
首页侧边栏发现更新后显示入口，点击下载并打开系统安装确认。首次安装需允许来自该来源的应用。

从 Personal 78 起，源码、安装包、更新和问题反馈统一在本仓库。77 及更早版本需要从上方链接手动覆盖安装一次，之后恢复应用内更新；请勿卸载旧版。

## 个人定制

- 三档笔宽、三种常用颜色常驻工具栏，重复点击打开细调或 15 色盘。
- 笔尖双击切换橡皮擦与原工具；主要面向分页笔记，无限画布尚未完整接入。
- 自由套索保留闭合曲线，圈内笔点击或手指长按打开文字菜单；缩放入口支持自由拉伸。
- 首页是文档根目录；主题仅位于最外层，普通文件夹可以与主题并列并自由嵌套。
- 文档区第一张虚线“新建”卡片统一收纳笔记、画布、PDF 导入和文件夹操作；双击按偏好设置在当前目录快速创建草稿。
- 偏好设置提供外部文件三档访问控制，默认仅访问用户选择授权的文件和目录。
- GitHub 应用内更新提示、下载完整性校验及系统覆盖安装。

[改动记录](CHANGES.md) · [笔记保存与备份](docs/personal/DATA.md) · [开发与发布](docs/personal/DEVELOPMENT.md) · [更新机制](docs/personal/UPDATES.md) · [参与说明](CONTRIBUTING.md) · [验证记录](docs/personal/VERIFICATION.md)

## 界面预览

以下为上游项目随源码提供的预览图，展示保留的整体设计；个人工具栏与侧边栏有所调整。

<p align="center">
  <img src="docs/screenshots/editor.png" width="90%" alt="The xnotes editor with a PDF open in dark mode, annotated by hand with a note, an arrow, a highlight and an underline, and page thumbnails down the left" />
  <br />
  <em>Annotating a PDF in dark mode, with the pages inverted</em>
</p>

<p align="center">
  <img src="docs/screenshots/explorer.png" width="90%" alt="The xnotes file explorer in gallery view, showing a grid of imported book covers with page counts" />
  <br />
  <em>Browsing imported PDFs in the gallery view</em>
</p>

---

## Features

- **Ink that feels like a pen**: pressure-sensitive and low latency, with pens and highlighters.
- **Neon glow**: make any pen glow.
- **Disappearing ink**: ink that fades away on its own, great for teaching and presenting.
- **Tape**: cover answers with tape and tap to peel it back, for testing yourself.
- **Shape snapping**: draw a rough shape, hold, and it snaps clean.
- **Sharp at any zoom**: ink and PDFs stay crisp however far you zoom in.
- **Notebooks and an infinite canvas**: pages when you want structure, endless space when you don't.
- **Book layouts**: single, double or cover pages, scrolling or page flips.
- **PDF import**: bring in any PDF and write all over it.
- **Room for side notes**: widen a PDF's margins on any edge and take notes on the side.
- **Insert space**: drag anywhere on a page to open up room there, even in the middle of a PDF.
- **PDF text markups**: highlight, underline and strike out text, add comments, search it.
- **PDF colour filters**: invert, sepia, contrast, brightness, multiply and screen.
- **Images stay untouched**: filter a PDF and its photos and images keep their true colours.
- **Dark and OLED modes**: easy on the eyes at night, true black on OLED screens.
- **Real PDF export**: sharp vector output with selectable text, links and bookmarks.
- **Markdown**: write in markdown and it formats as you type.
- **Typed notes**: tables, LaTeX equations and code highlighting, right on the page.
- **Audio recording**: record a lecture as you write, and your ink replays in sync with it.
- **20+ page templates**: Cornell, planners, music staves, isometric and more.
- **Endless themes**: any accent colour, eight styles for each, dual tone and Material You.
- **Make it yours**: rearrange the toolbar, float it or dock it on any edge, and pick its size.
- **Split view**: two notes side by side.
- **A real file explorer**: grid, gallery, list, column and timeline views, with plenty to customise.
- **Your notes, your folders**: notes are saved as files in a folder you choose, not locked away in an app's database, so you stay in full control of them.
- **Works with stylus pens**: S Pen and many others.
- **Always editable**: nothing gets flattened, so every stroke can be moved, restyled or erased later.
- **Privacy**: no account, no ads or tracking. This personal build connects to GitHub only for update checks and APK downloads; notes stay on your device.

## Stylus pens

These are the pens that users reported problems with, and support for them has been added. This is not an exhaustive list: xnotes works with many other pens as well.

How a pen's button behaves depends on what the pen reports to Android:

- **Hold:** hold the button to switch to a tool (eraser, pan) while you write, or while hovering if "Activate during hover" is on.
- **Click:** a click runs an action (toggle eraser, undo).

| Pen | Button | What you can set |
|---|---|---|
| Samsung S Pen | Hold | A tool while held |
| OnePlus Stylo | Hold and click | A tool while held, an action on a click |
| Xiaomi Focus Pen Pro | Pinch, as hold and click | A tool while pinched, an action on a quick pinch. Double-tap and slides need Xiaomi's own software ([#378](https://github.com/shardulvs/xnotes-android/issues/378)). |
| Redmi Smart Pen | Two buttons, click | An action for each button |
| Positivo Vision Pen | Two buttons, hold | A tool for each button |
| Honor Magic-Pencil 4s | Click | An action on a click |
| Huawei M-Pencil 3 | Double-tap on the barrel | An action on a double-tap |
| Lenovo Tab Pen Plus | Click | An action on a click |

You set all of these in Preferences, under Input.

**If your pen is not listed above** and its button doesn't work, install [stylus diagnostics](https://github.com/shardulvs/stylus-diagnostics/releases), record yourself pressing the button, and attach the report to a [new issue](https://github.com/shardulvs/xnotes-android/issues/new). If Android passes the button to apps at all, support can usually be added.

## 构建

工具链、真机安装和发布命令见[开发说明](docs/personal/DEVELOPMENT.md)。
完整源码、原生依赖源码及许可均保留；SDK、缓存和签名密钥不属于源码分发内容。

## 致谢与许可

应用和上述设计来自 [shardulvs/xnotes-android](https://github.com/shardulvs/xnotes-android)。
感谢上游作者及贡献者。本定制版不是官方发布，Google Play 和 F-Droid 上的原版不会更新这个渠道。
项目采用 [MIT License](LICENSE)；原有第三方许可随源码保留。

## 本地预览交互

- 文件夹与文档右上角的五角星可切换收藏，侧边栏“收藏”集中查看。
- 文件夹名称旁的小下尖打开更多操作；长按文件夹可拖入其他目录，也可保持按住、用另一根手指点路径或侧边栏导航后放下。
- 顶部路径可点击上级名称返回；视图选项统一收在右上角“更多 → 视图”中。

这些更改目前仅在本地预览，尚未推送或发布。

笔记编辑采用“文档工具与信息 → 标签（未分屏等宽，分屏随文档比例） → 书写工具”三层布局；一个文档时隐藏标签栏，长按其他标签可在旁边打开分屏。双指撤销可在偏好设置调整；重做使用右上角按钮。主题采用书库图形，与普通文件夹区分；侧边栏主题长按可在自定义面板改名并选择预设颜色，圆点、名称和图形同步。PDF 文字批注提供选择、高亮、下划线、删除线和波浪线；搜索不含手写 OCR。

文档分享入口提供“导出本页／全部导出”，居中选择 PDF 或 PNG，完成后进入系统分享面板，可交给已安装应用或保存到本机文件；页面缩略图菜单中的“多选”打开批量页面面板，可拷贝、旋转、导出、标记已查看、移动和移除页面。
