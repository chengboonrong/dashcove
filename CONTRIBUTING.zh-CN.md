# TS7 开发说明

[English](CONTRIBUTING.md)

两个安装包都按[构建及上车步骤](README.zh-CN.md)和[性能预算](docs/TS7.md)验收。保持 API 26 兼容，只用 Java、系统控件和本地 XML，不申请权限。保留原桌面，由使用者主动选择默认桌面。

- `Tiles.java` 决定应用匹配顺序。新增机型时核实实际包名和清单中的包可见性声明，保留 `KeywordsTest.java` 的匹配测试。
- `MainActivity`、`HomeTheme`、`NightMode` 和 `ClockText` 管理当前界面、手动主题、车灯事件、分钟时钟和中文日期。
- 极简版使用 `app/src/main/res/layout/home.xml`，座舱版由 `app/src/cockpit/res/` 覆盖资源。座舱卡片用 `illustration_width` 给插画预留文字之外的空间。
- `AppList`、`AppAdapter` 和 `AppDrawer` 按需查询应用，只为可见单元加载图标。检查离开网格后是否释放适配器并取消队列。

界面改动需覆盖 1024×600 与 1280×720、两种主题、英文系统、大字体及暗屏。用签名构建测试冷启动和反复操作，分开记录模拟器和实车结果。

保留 [MIT 许可](LICENSE)，新增授权素材时同步更新[版权说明](NOTICE.md)。
