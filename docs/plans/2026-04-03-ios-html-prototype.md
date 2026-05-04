# iOS HTML Prototype Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 将 Web 端重构为一套完整的 iOS 风格多 HTML 日程原型页面，并保留基础可演示交互。

**Architecture:** 采用多页面静态原型结构，在 `web` 根目录放置独立 HTML 页面，通过共享的 `prototype.css` 与 `prototype.js` 统一视觉系统与轻交互。保留 Vite 作为本地开发和静态构建容器，不依赖 React 入口承载原型内容。

**Tech Stack:** HTML5、Tailwind CSS CDN、Font Awesome、原生 JavaScript、Vite

---

### Task 1: 建立共享设计系统文件

**Files:**
- Create: `web/prototype.css`
- Create: `web/prototype.js`

**Step 1: 写共享视觉样式**

- 定义全局色板、间距、阴影、设备画板、卡片、导航、按钮、筛选器、图表和表单样式
- 封装所有页面都会用到的 UI 基元，避免把样式散落在各 HTML 页面

**Step 2: 写基础交互脚本**

- 实现筛选器切换、Tab 选中态、分段控制切换、简单 mock 提示
- 通过 `data-*` 属性驱动页面交互，减少页面内重复脚本

**Step 3: 自查共享资源覆盖度**

- 确认首页、列表页、日历页、表单页、统计页都可以复用同一套样式与脚本

### Task 2: 重写主入口与首页总览

**Files:**
- Modify: `web/index.html`

**Step 1: 将入口页改为静态 HTML 原型首页**

- 替换现有 React 挂载结构
- 引入 Tailwind、Font Awesome、共享 CSS、共享 JS

**Step 2: 实现双列模块预览**

- 每行放置两个功能模块预览卡片
- 为所有核心页面提供跳转入口

**Step 3: 补充品牌头部与页面说明**

- 强化“这是 iOS 原型集”的首屏识别

### Task 3: 实现核心业务页面

**Files:**
- Create: `web/todo.html`
- Create: `web/calendar.html`
- Create: `web/week.html`
- Create: `web/month.html`
- Create: `web/quadrant.html`
- Create: `web/stats.html`
- Create: `web/profile.html`
- Create: `web/editor.html`
- Create: `web/categories.html`

**Step 1: 待办页**

- 实现顶部摘要、日期筛选、任务分组、卡片列表和底部导航

**Step 2: 日历相关页面**

- `calendar.html` 做日历总览与视图入口
- `week.html` 做时间轴与一周安排
- `month.html` 做月历网格与任务标记

**Step 3: 其他功能页**

- `quadrant.html` 做四象限优先级看板
- `stats.html` 做关键指标、趋势与分类分布
- `profile.html` 做设置、偏好与数据状态
- `editor.html` 做任务编辑表单
- `categories.html` 做分类管理与新增入口

### Task 4: 验证静态原型可构建

**Files:**
- Verify: `web/*.html`
- Verify: `web/prototype.css`
- Verify: `web/prototype.js`

**Step 1: 运行构建**

Run: `npm run build`

**Expected:**

- Vite 成功产出静态页面与共享资源

**Step 2: 检查输出结构**

- 确认 `dist` 中包含多 HTML 页面
- 确认页面资源引用正常

**Step 3: 记录风险**

- 说明当前仍保留旧 React 源文件但不作为原型主入口使用
- 如需彻底清理，可在后续单独做工程收口
