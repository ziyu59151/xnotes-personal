## 0.9.12-personal.3 / versionCode 76（2026-12-03）

- 完整侧边栏与收起导航栏都接入更新提示及前台检查。
- 改善联网检查失败的诊断信息。76 为推荐安装版本。

## 0.9.12-personal.2 / versionCode 75（2026-12-03）

74 是仅用于本机覆盖升级验证的引导版本；首次对外发布为 75。

- 首页侧边栏仅在存在 GitHub 新版本时显示更新入口；点击下载并交给系统确认安装。
- 更新校验 SHA-256、包名、递增版本和当前签名，保留已有笔记与设置。
- 整理定制版首页、分发说明、数据保存和开发流程，保留上游设计与 MIT 署名。
- 补更新元数据测试，并同步旧测试对个人工具栏/三色默认值的预期。

# Changes in this build

A personal build of [xnotes](https://github.com/shardulvs/xnotes-android), modified for a tablet
with a stylus. Upstream is MIT licensed; these notes say what is different, so a future merge with
upstream knows where to look.

## Writing

- **Pen double tap toggles the eraser** on any note: two quick taps of the stylus, anywhere on the
  page, swap the eraser in and the tool it covered back out. The dots the two taps leave are taken
  back from the undo stack, so the page stays clean. Generic: works with any pen, no vendor SDK.
- **The OPPO Pencil's barrel double tap** is received where the device allows it: IPeManager's
  `PENCIL_DOUBLE_CLICK` broadcast is handled (it is a normal permission), though on tested OPPO
  builds that service only broadcasts to apps it has signed an agreement with.
- **Toolbar rebuilt in the order a GoodNotes bar leads with**, with one pen instead of five, and
  the nib's three widths and three colours always on the bar. Tapping an armed width or colour
  opens that tool's own popup (fine slider, fifteen presets); the pen's popup keeps its own
  settings. Tape, ruler, laser pointer, scan and the pen variants are hidden by default and can be
  turned back on in the toolbar customiser.
- **Lasso selections keep the loop they were drawn with**, closed through a Catmull-Rom spline,
  instead of a bounding box. The pen drags it; a pen tap or a held finger opens a word menu (cut,
  copy, colour, scale, more). Scale shows a dashed box with one diagonal double-arrow grip, which
  resizes each axis on its own.

## Library

- **Subjects and folders in the sidebar**, two levels deep, read straight off the note tree's
  folders, with the subject as a coloured dot so the two levels read apart.
