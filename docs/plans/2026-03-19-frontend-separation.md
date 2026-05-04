# Frontend Separation Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 在前后端分离前提下，先建立 Android 与 Web 双端共享信息结构的高保真静态页面体系，并确保页面字段与既定 Supabase Cloud 数据结构一致。

**Architecture:** 先定义共享页面与组件语义，再分别实现 Android 与 Web 的可运行静态页面。页面使用统一样例数据和统一字段结构，不直接依赖真实 Supabase 请求。交付重点是页面系统、导航关系、组件规范与交互状态，而不是后端集成。

**Tech Stack:** Android, Kotlin, Jetpack Compose, Web frontend stack to be chosen from current repo context, static mock data, design tokens

---

### Task 1: Define shared frontend information architecture and mock data contract

**Files:**
- Create: `docs/frontend/shared-page-map.md`
- Create: `docs/frontend/shared-mock-contract.md`
- Modify: `docs/plans/2026-03-19-frontend-separation-design.md`

**Step 1: Write the failing test**

写一份页面与字段核对清单，确认双端是否都覆盖以下页面：

- 待办
- 日历
- 四象限
- 统计
- 我的 / 设置
- 任务编辑
- 分类管理

并确认字段是否覆盖：

- `title`
- `description`
- `category_id`
- `task_date`
- `task_time`
- `is_all_day`
- `status`
- `display_color`
- `importance_level`
- `urgency_level`
- `source_type`
- `recurrence_rule_id`

**Step 2: Run test to verify it fails**

对照当前代码和文档手工检查。
Expected: 当前没有一份真正共享的前端页面映射和 mock 契约。

**Step 3: Write minimal implementation**

建立：

- 共享页面地图
- 共享字段契约
- 样例数据结构

**Step 4: Run test to verify it passes**

重新核对清单。
Expected: 双端页面与字段契约一致。

**Step 5: Commit**

```bash
git add docs/frontend docs/plans/2026-03-19-frontend-separation-design.md
git commit -m "docs: define shared frontend page map and mock contract"
```

### Task 2: Extract cross-platform design tokens and shared visual rules

**Files:**
- Create: `docs/frontend/design-tokens.md`
- Create: `docs/frontend/component-rules.md`

**Step 1: Write the failing test**

列出页面设计检查项：

- 颜色语义统一
- 任务卡片规则统一
- 分类标签规则统一
- 日历色块规则统一
- 四象限卡片规则统一

**Step 2: Run test to verify it fails**

检查当前仓库。
Expected: 尚无跨端统一 token 与组件规范文档。

**Step 3: Write minimal implementation**

定义：

- 颜色 token
- 间距规则
- 圆角 / 阴影规则
- 页面标题区规则
- 表单布局规则
- 卡片与标签规则

**Step 4: Run test to verify it passes**

手工核对规则表。
Expected: 双端设计语言可被一致复用。

**Step 5: Commit**

```bash
git add docs/frontend/design-tokens.md docs/frontend/component-rules.md
git commit -m "docs: define shared frontend design tokens and component rules"
```

### Task 3: Build Android high-fidelity static app shell

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/ScheduleApp.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- Create: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`
- Create: `app/src/main/java/com/schedule/app/ui/screens/CategoryManagementScreen.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/java/com/schedule/app/ui/`

**Step 1: Write the failing test**

补页面结构测试或纯 Kotlin state 测试，覆盖：

- 底部导航保留
- 任务编辑页字段顺序
- 分类管理页状态逻辑
- 页面入口可达

**Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest`
Expected: 当前静态页面体系不完整。

**Step 3: Write minimal implementation**

实现 Android 高保真静态页面：

- 待办
- 日历
- 四象限
- 统计
- 我的 / 设置
- 任务编辑
- 分类管理

使用统一静态样例数据，不依赖真实仓储。

**Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest`
Expected: 页面状态和结构测试通过。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/ui app/src/main/res/values/strings.xml app/src/test/java/com/schedule/app/ui
git commit -m "feat: build android high-fidelity static screens"
```

### Task 4: Build Web high-fidelity static app shell

**Files:**
- Create: `web/` relevant frontend root
- Create: `web/src/` relevant pages/components
- Create: `web/src/mock/` shared sample data
- Test: `web/` relevant test files

**Step 1: Write the failing test**

补页面结构测试，覆盖：

- Web 首页导航
- 待办 / 日历 / 四象限 / 统计 / 设置页面存在
- 任务编辑页与分类管理页存在
- 样例数据能驱动页面展示

**Step 2: Run test to verify it fails**

Run: Web frontend test command
Expected: 当前仓库还没有 Web 前端页面实现。

**Step 3: Write minimal implementation**

实现 Web 高保真静态页面壳与共享样例数据。

**Step 4: Run test to verify it passes**

Run: Web frontend test command
Expected: 页面存在且静态渲染通过。

**Step 5: Commit**

```bash
git add web
git commit -m "feat: build web high-fidelity static screens"
```

### Task 5: Align Android and Web screen semantics

**Files:**
- Modify: `docs/frontend/shared-page-map.md`
- Modify: `docs/frontend/component-rules.md`
- Modify: Android and Web screen files as needed

**Step 1: Write the failing test**

建立语义对齐清单，检查：

- 同名页面是否表达同一功能
- 同一字段是否展示一致
- 同一卡片与标签是否遵循同一语义

**Step 2: Run test to verify it fails**

手工比对 Android 与 Web 页面。
Expected: 初稿之间存在风格或信息层级偏差。

**Step 3: Write minimal implementation**

调整页面命名、字段展示和组件表达方式，保证双端语义一致。

**Step 4: Run test to verify it passes**

重新核对清单。
Expected: 双端页面在结构和语义上对齐。

**Step 5: Commit**

```bash
git add docs/frontend app web
git commit -m "refactor: align android and web screen semantics"
```

### Task 6: Add full static states for empty, loading, and error views

**Files:**
- Modify: Android and Web screen files
- Create: `docs/frontend/state-matrix.md`

**Step 1: Write the failing test**

列出状态矩阵，检查每个核心页面是否包含：

- 正常状态
- 空状态
- 加载状态
- 错误状态

**Step 2: Run test to verify it fails**

检查现有页面。
Expected: 当前大多数页面只有理想态。

**Step 3: Write minimal implementation**

为双端核心页面补齐完整状态展示。

**Step 4: Run test to verify it passes**

重新核对状态矩阵。
Expected: 所有核心页面具备完整静态状态。

**Step 5: Commit**

```bash
git add docs/frontend/state-matrix.md app web
git commit -m "feat: add static empty loading and error states"
```

### Task 7: Verification and delivery alignment

**Files:**
- Modify: `README.md`
- Modify: `docs/plans/2026-03-19-frontend-separation-design.md`
- Modify: relevant frontend docs

**Step 1: Write the failing test**

建立最终验收清单，覆盖：

- 双端页面是否完整
- 页面字段是否对齐数据库设计
- 导航是否闭环
- 高保真状态是否完整

**Step 2: Run test to verify it fails**

执行 Android / Web 测试与手工核对。
Expected: 暴露剩余不一致项。

**Step 3: Write minimal implementation**

修复最后的页面差异，更新 README 与交付说明。

**Step 4: Run test to verify it passes**

Run: Android test command
Run: Web test command
Expected: 双端高保真静态页面体系通过验证。

**Step 5: Commit**

```bash
git add README.md docs app web
git commit -m "chore: verify dual-platform frontend static delivery"
```

## Notes

- 当前目录不是 git 仓库，计划中的 commit 步骤仅作为执行参考。
- Web 前端具体技术栈需要在实施前结合仓库现状再做最小确认。
