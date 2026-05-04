# 主题模式切换设计

**日期：** 2026-03-30

**目标**

为 Android Compose 主应用增加应用内主题模式切换，支持 `跟随系统`、`浅色`、`深色` 三种模式，并在“我的”页提供切换入口。切换后全应用立即生效，第一版优先本地保存状态，不在本次改动中接入云端设置同步。

**当前状态**

- 应用入口位于 `app/src/main/java/com/schedule/app/MainActivity.kt`
- 全局导航与页面容器位于 `app/src/main/java/com/schedule/app/ui/ScheduleApp.kt`
- 全局主题位于 `app/src/main/java/com/schedule/app/ui/theme/Theme.kt`
- 当前 `ScheduleTheme` 直接依赖 `isSystemInDarkTheme()`，没有应用内显式切换能力
- 数据层已经出现 `theme_mode` 字段，说明后续可以与设置仓库对接

**设计决策**

1. 新增应用级主题模式模型，取值为 `System`、`Light`、`Dark`
2. `ScheduleTheme` 改为显式接收主题模式，并根据系统深浅色与模式共同决定最终色板
3. 主题状态提升到 `ScheduleApp` 顶层统一管理，避免页面各自维护状态
4. “我的”页增加主题模式设置卡片，以单选项形式呈现三种模式
5. 第一版使用本地可恢复状态保存选择，先保证重组与配置变化时不丢失

**交互设计**

- 入口位于“我的”页内容区域内
- 展示标题、简短说明、三个可点击选项
- 当前选项要有明确选中态
- 用户点击后立即触发全局重组并完成主题切换

**数据流**

1. 用户在 `ProfileScreen` 点击某个主题模式
2. 回调传递到 `ScheduleApp`
3. `ScheduleApp` 更新当前主题模式状态
4. `ScheduleTheme` 根据主题模式重新选择 `LightColors` 或 `DarkColors`
5. 所有使用 `MaterialTheme` 的页面自动跟随更新

**兼容与扩展**

- 模式字符串与远端 DTO 对齐，统一使用 `system`、`light`、`dark`
- 本次不改动 Supabase 同步逻辑，但保留后续接仓库的清晰扩展点

**风险点**

- 项目中存在少量写死浅色值，深色模式下可能对比度不足
- “我的”页目前几乎为空，需要补充一个最小但完整的设置界面
- 部分预览函数仍走默认主题，需要兼容新的主题函数签名

**测试策略**

1. 先为主题模式解析与最终深色判断补单元测试
2. 确认新测试先失败
3. 再实现主题模式模型与主题决策逻辑
4. 最后接入 `ScheduleApp` 和 `ProfileScreen`
5. 跑 Android 单元测试确认无回归
