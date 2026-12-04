# Xnotes · 1.0.0

面向日常手写、文档阅读与整理的 Android 笔记应用，由 ziyu 维护的个人定制分支。
基于 [shardulvs/xnotes-android](https://github.com/shardulvs/xnotes-android)，保留上游笔迹引擎、PDF 能力与设计基础，重点打磨书库、文档操作和手写交互。

<p align="center">
  <a href="https://github.com/ziyu59151/xnotes-personal/releases/latest/download/xnotes-personal.apk"><img src="docs/android-download.svg" width="280" alt="下载 Xnotes Android 安装包" /></a>
</p>

<p align="center">
  <a href="https://github.com/ziyu59151/xnotes-personal/releases/tag/personal-79">1.0.0 更新说明</a> ·
  <a href="https://github.com/ziyu59151/xnotes-personal/releases">历史版本</a> ·
  <a href="https://github.com/ziyu59151/xnotes-personal/issues">问题与建议</a> ·
  <a href="LICENSE">MIT License</a>
</p>

## 安装与更新

[点击直接下载最新版 APK](https://github.com/ziyu59151/xnotes-personal/releases/latest/download/xnotes-personal.apk)。支持 Android 8.0 及以上，安装包包含 arm64-v8a、armeabi-v7a 和 x86_64。

本分支包名为 `com.xnotes.debug`，可与 Google Play / F-Droid 原版共存。已有本分支时直接覆盖安装，笔记和设置会保留；请不要先卸载。首次安装按系统提示允许来自浏览器或文件管理器的应用。

首页侧边栏仅在发现新版本时显示更新入口。点击后下载、校验并打开 Android 安装确认。本仓库统一提供源码、APK、应用内更新与反馈；Personal 77 及更早版本需从上方链接手动覆盖安装一次，之后即可继续应用内更新。

## 本分支的定制与改进

以下为个人分支在上游基础上的交互调整；上游原有能力另见[上游功能与界面](docs/UPSTREAM.md)。

### 手写与图形

- 三档笔宽、三种常用颜色常驻书写工具栏，重复点击可细调。
- 笔画末端长按识别几何图形后，保持落笔即可继续拖动调整，无需先抬笔操作选框；抬笔一次保存、一次撤销。
- 线段支持水平、竖直和 45° 八向吸附；圆与椭圆固定中心调整大小；矩形、三角形支持固定锚点拖动，以及正方形、等腰和正三角形吸附。慢速接近吸附，快速移动或拖远可脱离。
- 增强手掌防误触，兼顾抬笔、重新落笔与主动双指操作；双指撤销可在偏好设置中配置。
- 笔身双击动作可配置，已在 OPPO Pencil Pro 上验证切换橡皮擦。需设备和系统传递相应事件；容易误触的笔尖双击切换已停用。
- 套索保留自由闭合轮廓，支持文字操作菜单与自由缩放。

### 书库与文档整理

- 首页为文档根目录；主题只位于最外层，普通文件夹可与主题并列，也可自由嵌套。
- 主题采用书库图形，普通文件夹保留文件夹外形；主题名称、圆点和封面颜色对应，侧边栏长按可改名、选择预设色或自定义颜色。
- 新建笔记、画布、导入 PDF 和新建文件夹统一收在第一张虚线“新建”卡片。双击按偏好在当前目录快速创建草稿。
- 文档、主题与文件夹右上角的星标切换收藏；侧边栏集中查看收藏，树形目录可展开、收起。
- 长按文件夹可拖入其他目录；保持按住时，可用另一根手指点击路径或侧边栏切换目标位置。
- 路径中的上级名称可点击返回；布局设置统一收在“更多 → 视图”。

### 阅读、页面与导出

- 顶部依次为文档工具与信息、标签页、书写工具；仅一个文档时隐藏标签栏。多标签均匀分布，分屏标签跟随文档比例。
- 长按其他标签可在旁边打开分屏；分隔位置可吸附到三分之一、二分之一和三分之二。
- 文档信息位于标题下方，提供改名、位置与移动操作；书签、搜索、页面插入和旋转等常用操作集中整理。
- 分享入口支持导出本页或全部页面，选择 PDF / PNG 后进入系统分享面板，也可保存到本机文件。
- 页面缩略图支持多选，可批量拷贝、旋转、导出、标记已查看、移动与确认移除。
- 搜索覆盖已有文本、PDF 文字、书签和大纲，不包含手写 OCR。

## 隐私、权限与数据

不需要账号，没有广告或跟踪。应用联网用于 GitHub 更新检查及安装包下载，不发送笔记内容。AI 助手尚未接入本版。

外部文件和图像访问提供分档控制，初始仅访问用户选择授权的内容；相机按需授权。笔记可保存在应用目录或用户授权的目录，建议定期导出备份。应用内存储中的笔记会随卸载被移除，覆盖更新请保留原应用。

悬空笔尖预览可选，仅作显示、不写入笔记；感应高度取决于设备报告的数据，部分设备无法精确限制为 1mm。系统多指手势也可能优先接管输入，重做始终可使用工具栏按钮。

[笔记保存与备份](docs/personal/DATA.md) · [应用内更新机制](docs/personal/UPDATES.md) · [版本记录](CHANGES.md)

## 上游项目与致谢

原始 Xnotes 的界面、笔迹引擎、PDF 编辑及大量基础功能来自 **[shardulvs/xnotes-android](https://github.com/shardulvs/xnotes-android)**，感谢原作者及所有贡献者。

为区分归属，上游功能介绍、原版截图及手写笔兼容列表单独放在 **[上游项目介绍](docs/UPSTREAM.md)**；其中截图展示上游版本，并非本分支 1.0.0 的界面截图。本 README 的定制与改进章节介绍本分支的变化。

本分支由 ziyu 独立维护，不是原作者的官方发布；原版商店渠道不会更新本分支。项目保留 [MIT License](LICENSE) 与第三方许可。请向[本仓库 Issues](https://github.com/ziyu59151/xnotes-personal/issues)反馈本分支的问题或建议。

## 构建与参与

完整源码和原生依赖源码随仓库提供，SDK、构建缓存、签名密钥和个人笔记不属于源码分发内容。

[构建与发布](docs/personal/DEVELOPMENT.md) · [参与说明](CONTRIBUTING.md)
