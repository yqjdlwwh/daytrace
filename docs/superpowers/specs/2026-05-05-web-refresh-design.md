# Web 端清爽化重设计

## 背景

Web 端当前有 10 个 HTML 页面，index.html 是一个信息过载的产品展示页（hero、3 台手机 mock、9 个卡片网格），内页都套在 phone mock 框架内（status bar、刘海、dock）。整体显得杂乱、原型感过重，不像真正的 web app。

## 目标

把 Web 端从「高保真原型展示站」改造成「清爽、可直接使用的响应式 web app」。

## 设计决策

### 1. Landing 页 (index.html)

- **定位**：极简封面，不是应用本身
- **内容**：品牌名「日迹 DayTrace」+ 一句话描述 + 一个「进入应用」主按钮
- **背景**：保留莫兰迪渐变，但大幅简化
- **删除**：hero panel、3 台手机 mock、9 个卡片网格、KPI 区、premium 装饰

### 2. 应用框架（5 个应用页共享）

| 断点 | 导航 | 内容区 |
|---|---|---|
| < 768px | 底部固定 5-tab 栏（待办/日历/四象限/统计/我的） | 占满视口，底部给导航留 padding |
| ≥ 768px | 左侧固定窄边栏（icon + 文字，~180px） | 右侧内容区，max-width 720px 居中 |

- **删除**：status bar（9:41/信号/WiFi）、刘海 notch、phone 圆角外壳
- 顶部只保留当前页标题（eyebrow + title）

### 3. 页面精简（从 10 页 → 6 页）

| 保留 | 说明 |
|---|---|
| `index.html` | 极简 landing |
| `todo.html` | 待办列表（不变） |
| `calendar.html` | 日历主视图，**内嵌**周/月切换标签，删除 `week.html` / `month.html` |
| `quadrant.html` | 四象限（不变） |
| `stats.html` | 统计（不变） |
| `profile.html` | 我的，**内嵌**分类管理入口/标签，删除 `categories.html` |

| 删除/合并 | 去向 |
|---|---|
| `week.html` | 合并到 calendar.html 内 |
| `month.html` | 合并到 calendar.html 内 |
| `categories.html` | 合并到 profile.html 内 |
| `editor.html` | 改为 overlay modal，所有应用页共享 |

### 4. CSS 精简

**删除** `prototype.css` 中的 mock 专用样式：
- `.phone`, `.phone-grid`, `.screen`（phone 外壳）
- `.statusbar`（9:41 状态栏）
- `.device-showcase`, `.showcase-phone`, `.showcase-screen`, `.showcase-notch`（首页手机展示）
- `.hero-panel.premium` 及子元素（hero 装饰）
- `.home-grid`, `.mini-card`, `.mini-preview`（9 个卡片网格）
- 返回原型总览相关的 `.icon-pill[href="./index.html"]` 样式

**保留**：
- `:root` 颜色系统（Morandi 色系）
- `.button-primary`, `.button-secondary`, `.button-chip`, `.fab`, `.tab-item`（组件）
- `.list-card`, `.metric-card`, `.chart-card`, `.editor-card`（卡片）
- `.section-head`, `.eyebrow`, `.card-title`（排版）
- `.task-list`, `.task-item`, `.task-meta`（任务卡片）
- `.bar-chart`, `.distribution-track`（图表）
- `.skeleton-card`（加载态）
- `.dock`（重构成响应式导航栏）

**新增**：
- `.app-layout`：响应式容器（flex / grid）
- `.sidebar`：桌面端左侧边栏
- `.bottom-nav`：移动端底部导航
- `.content-area`：内容区自适应
- `.overlay` + `.modal`：editor 弹窗容器

### 5. 视觉风格

- 保持 Morandi 色系（`--bg`, `--surface`, `--blue`, `--green`, `--orange`, `--pink`）
- 减少装饰性阴影，卡片更扁平
- 增大留白（section padding 从 16px 提升到 20-24px）
- 字体层级更清晰

## 文件清单

| 文件 | 动作 |
|---|---|
| `web/index.html` | 重写：极简 landing |
| `web/todo.html` | 修改：去掉 phone mock，套用新框架 |
| `web/calendar.html` | 修改：去掉 phone mock，内嵌周/月切换，合并 week/month 内容 |
| `web/quadrant.html` | 修改：去掉 phone mock，套用新框架 |
| `web/stats.html` | 修改：去掉 phone mock，套用新框架 |
| `web/profile.html` | 修改：去掉 phone mock，内嵌分类管理，合并 categories 内容 |
| `web/editor.html` | 修改：从独立页面改为 modal HTML 片段，由 JS 动态插入 |
| `web/week.html` | **删除** |
| `web/month.html` | **删除** |
| `web/categories.html` | **删除** |
| `web/prototype.css` | 大幅精简 + 新增响应式布局类 |
| `web/prototype.js` | 新增：响应式导航、editor modal、calendar 周月切换、profile 分类标签 |
| `web/vercel.json` | 修改：删除已删除页面的 rewrite 规则 |
