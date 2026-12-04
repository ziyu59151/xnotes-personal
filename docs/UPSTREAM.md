# Upstream Xnotes

This document separates the upstream feature overview, screenshots and stylus compatibility notes from the personal fork. These descriptions originate from [shardulvs/xnotes-android](https://github.com/shardulvs/xnotes-android); they are not a claim that every listed device has been tested with this fork. For this fork’s changes, installation and issue reports, see the [main README](../README.md). Upstream retains its original MIT copyright and notices.

<p align="center"><img src="readme-banner.png" width="100%" alt="Upstream xnotes: a handwriting-first notebook for Android" /></p>

## 上游界面预览

以下为上游项目随源码提供的预览图，展示保留的整体设计；个人工具栏与侧边栏有所调整。

<p align="center">
  <img src="screenshots/editor.png" width="90%" alt="The xnotes editor with a PDF open in dark mode, annotated by hand with a note, an arrow, a highlight and an underline, and page thumbnails down the left" />
  <br />
  <em>Annotating a PDF in dark mode, with the pages inverted</em>
</p>

<p align="center">
  <img src="screenshots/explorer.png" width="90%" alt="The xnotes file explorer in gallery view, showing a grid of imported book covers with page counts" />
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
- **Privacy**: no account, no ads or tracking. Notes are stored locally.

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

