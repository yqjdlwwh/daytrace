# Design Tokens

## Goal

定义 Android 与 Web 高保真静态页面共享的视觉 token，保证双端在色彩、间距、层级和状态表达上保持同一产品语言。

## Brand Direction

- 明亮
- 清爽
- 有效率感
- 高信息密度但不压迫

## Color Tokens

### Core

- `color.bg.app = #F7F8F4`
- `color.bg.surface = #FFFFFF`
- `color.bg.subtle = #EEF1EA`
- `color.text.primary = #1F2933`
- `color.text.secondary = #667085`
- `color.text.inverse = #FFFFFF`
- `color.border.soft = #D9E0D4`

### Accent

- `color.accent.primary = #5BC0BE`
- `color.accent.secondary = #FFD166`
- `color.accent.tertiary = #8E9AAF`
- `color.accent.warm = #F4A261`
- `color.accent.success = #84A59D`
- `color.accent.error = #D66A6A`

### Category

- `color.category.work = #5BC0BE`
- `color.category.life = #F4A261`
- `color.category.study = #8E9AAF`
- `color.category.health = #84A59D`

### Quadrant

- `color.quadrant.q1 = #FFD166`
- `color.quadrant.q2 = #5BC0BE`
- `color.quadrant.q3 = #F4A261`
- `color.quadrant.q4 = #CBD5E1`

## Radius Tokens

- `radius.sm = 10`
- `radius.md = 16`
- `radius.lg = 22`
- `radius.pill = 999`

## Spacing Tokens

- `space.1 = 4`
- `space.2 = 8`
- `space.3 = 12`
- `space.4 = 16`
- `space.5 = 20`
- `space.6 = 24`
- `space.7 = 32`

## Elevation Tokens

- `elevation.none = none`
- `elevation.soft = 0 6 18 rgba(31,41,51,0.06)`
- `elevation.card = 0 10 24 rgba(31,41,51,0.08)`

规则：

- 页面以浅色背景为主
- 卡片和浮层阴影轻
- 不使用厚重暗色阴影

## Typography Tokens

### Roles

- `type.display = 30 / 38 / semibold`
- `type.headline = 24 / 32 / semibold`
- `type.title = 18 / 26 / semibold`
- `type.body = 15 / 22 / regular`
- `type.label = 13 / 18 / medium`
- `type.caption = 12 / 16 / medium`

### Use Rules

- 页面主标题使用 `display` 或 `headline`
- 卡片标题使用 `title`
- 普通说明文字使用 `body`
- 标签、状态和辅助信息使用 `label` 或 `caption`

## Component Surface Rules

- 页面背景使用 `color.bg.app`
- 卡片背景使用 `color.bg.surface`
- 轻分组背景使用 `color.bg.subtle`
- 边框统一使用 `color.border.soft`

## Interaction Tokens

- `state.hover.opacity = 0.92`
- `state.press.scale = 0.98`
- `state.disabled.opacity = 0.45`

## Motion Tokens

- `motion.fast = 160ms`
- `motion.base = 220ms`
- `motion.slow = 320ms`

规则：

- 页面切换和卡片过渡使用 `motion.base`
- 按钮反馈使用 `motion.fast`
- 避免装饰性夸张动画

## Layout Tokens

### Android

- 页面左右内边距：`space.4`
- 模块间距：`space.4` 到 `space.6`
- 列表卡片间距：`space.3`

### Web

- 主内容区左右留白：`space.6` 到 `space.7`
- 多栏布局间距：`space.6`
- 页面模块间距：`space.5` 到 `space.7`

## Accessibility Rules

- 文字与背景颜色对比优先保证可读性
- 重要状态不能只靠颜色表达
- 按钮和可点击卡片保持足够触控面积

## Notes

- 这份 token 用于统一设计语言，不限定具体实现技术。
- Android 和 Web 可以各自映射成平台 token，但语义必须保持一致。
