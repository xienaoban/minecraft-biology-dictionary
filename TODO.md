# TODO

## 生物辞典界面

- 左上角的“返回”书签（`AbstractBiologyDictionaryScreen.OpenBdHomeScreenBookmark`）应当返回**上一页**（来源界面 / 上一级视图），而不是无脑打开主页；没有上一级时才回主页。
- 把这个“返回”书签改大一点（目前与其它书签同尺寸：宽 `3 × Widget.WIDGET_WIDTH`、高 `Widget.WIDGET_HEIGHT`）。

## 平台封装

- `ScreenRenderingContext#renderTexture(TextureInfo, RenderPipeline, float, float, float, float)` 在 26.4 起已降为 `private`（26.4 的 GUI 只认 `GuiPipeline`，且全部调用点都不传 pipeline）。26.3 及更低版本待同步：确认无外部调用点后，同样把它降为 `private`。

## 构建与 CI

- `settings.gradle` 里的 `org.gradle.toolchains.foojay-resolver-convention` 插件要删掉。它在 GitHub runner 上会偶发解析失败（`could not resolve plugin artifact ...:1.0.0`），而且失败发生在 Gradle 加载任何任务之前，整个构建直接报销，重跑才过。它只负责"本机缺 JDK 时自动下载"，但 CI 由 `actions/setup-java` 提供 JDK 25、本地 `~/.gradle/jdks` 也已安装，去掉它不影响两端 toolchain 探测。
