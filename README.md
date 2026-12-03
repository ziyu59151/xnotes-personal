# Xnotes · 个人定制版

基于 [shardulvs/xnotes-android](https://github.com/shardulvs/xnotes-android) 的个人手写笔记版本。
保留原作者精美的界面、笔记编辑能力和 MIT 许可，为自己与亲友调整日常交互。

<p align="center">
  <img src="docs/readme-banner.png" width="100%" alt="xnotes: a handwriting-first notebook for Android" />
</p>

<p align="center">
  <a href="https://github.com/ziyu59151/xnotes-personal-releases/releases/latest"><img src="https://img.shields.io/badge/下载-个人定制版-ec6cb9?style=flat-square" alt="下载个人定制版" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-orange?style=flat-square" alt="MIT License" /></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3ddc84?style=flat-square" alt="Android 8.0+" />
</p>

## 安装与更新

从[下载页面](https://github.com/ziyu59151/xnotes-personal-releases/releases/latest)获取 `xnotes-personal-*.apk`。
本版包名 `com.xnotes.debug`，可以与原版共存；后续直接覆盖安装，避免卸载丢失应用存储中的笔记。
首页侧边栏发现更新后显示入口，点击下载并打开系统安装确认。首次安装需允许来自该来源的应用。

## 个人定制

- 三档笔宽、三种常用颜色常驻工具栏，重复点击打开细调或 15 色盘。
- 笔尖双击切换橡皮擦与原工具；主要面向分页笔记，无限画布尚未完整接入。
- 自由套索保留闭合曲线，圈内笔点击或手指长按打开文字菜单；缩放入口支持自由拉伸。
- 侧边栏按两级“主题 / 文件夹”组织笔记。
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
