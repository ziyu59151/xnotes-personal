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
