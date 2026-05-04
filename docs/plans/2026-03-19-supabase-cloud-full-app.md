# Supabase Cloud Full App Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 将当前 Android + Supabase 原型升级为不做登录的完整云端日程管理 App，覆盖分类、任务、日历、四象限、重复任务与设置。

**Architecture:** 以 Supabase Cloud 为唯一主数据源，先升级数据库 schema，再逐步扩展 Android 领域模型、REST 仓储和 Compose 页面。保持现有工程骨架不变，按“分类/编辑 -> 待办 -> 日历 -> 四象限 -> 重复任务 -> 设置”的顺序渐进式交付。

**Tech Stack:** Supabase Cloud, PostgreSQL, PostgREST, Android, Kotlin, Jetpack Compose, Ktor, kotlinx.serialization

---

### Task 1: Upgrade Supabase schema for full task model

**Files:**
- Modify: `supabase/sql/2026-03-18_tasks_schema.sql`
- Create: `supabase/sql/2026-03-19_full_schema_upgrade.sql`
- Modify: `docs/API_AND_DB_SPEC.md`

**Step 1: Write the failing test**

明确当前 Android 端需要的完整字段清单，并列出当前 schema 无法支撑的场景：

- 任务描述
- 日期/时间/全天
- 颜色
- 重要/紧急
- 状态枚举
- 重复任务
- 分类表

**Step 2: Run test to verify it fails**

用 SQL 检查或手工对照现有 `public.tasks`。
Expected: 现有 schema 无法满足完整产品模型。

**Step 3: Write minimal implementation**

编写升级 SQL：

- 扩展 `tasks`
- 创建 `categories`
- 创建 `recurrence_rules`
- 创建 `task_occurrences`
- 创建 `app_settings`
- 添加索引
- 添加无登录模式下的最小 RLS 策略

**Step 4: Run test to verify it passes**

在 Supabase SQL Editor 中执行升级脚本并确认表与策略成功创建。
Expected: 所有核心表可查询，RLS 生效，现有 `tasks` 数据可兼容。

**Step 5: Commit**

```bash
git add supabase/sql docs/API_AND_DB_SPEC.md
git commit -m "feat: upgrade supabase schema for full schedule model"
```

### Task 2: Replace simplified task DTOs with full cloud models

**Files:**
- Modify: `app/src/main/java/com/schedule/app/data/RemoteTaskDto.kt`
- Create: `app/src/main/java/com/schedule/app/data/remote/RemoteCategoryDto.kt`
- Create: `app/src/main/java/com/schedule/app/data/remote/RemoteRecurrenceRuleDto.kt`
- Create: `app/src/main/java/com/schedule/app/data/remote/RemoteTaskOccurrenceDto.kt`
- Create: `app/src/main/java/com/schedule/app/domain/model/Task.kt`
- Create: `app/src/main/java/com/schedule/app/domain/model/Category.kt`
- Create: `app/src/main/java/com/schedule/app/domain/model/RecurrenceRule.kt`
- Create: `app/src/main/java/com/schedule/app/domain/model/TaskOccurrence.kt`
- Test: `app/src/test/java/com/schedule/app/data/`

**Step 1: Write the failing test**

补 DTO/Model 映射测试，覆盖：

- 任务状态映射
- 分类映射
- 日期时间字段映射
- 重要/紧急映射
- 重复规则映射

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Expected: 旧 DTO 无法覆盖新增字段和实体。

**Step 3: Write minimal implementation**

创建完整云端 DTO 与领域模型，并添加 mapper。

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Expected: DTO 与领域模型映射通过。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/data app/src/main/java/com/schedule/app/domain app/src/test/java/com/schedule/app/data
git commit -m "feat: add full remote and domain models"
```

### Task 3: Split repositories by bounded context

**Files:**
- Modify: `app/src/main/java/com/schedule/app/data/SupabaseTaskRepository.kt`
- Create: `app/src/main/java/com/schedule/app/data/SupabaseCategoryRepository.kt`
- Create: `app/src/main/java/com/schedule/app/data/SupabaseRecurrenceRepository.kt`
- Create: `app/src/main/java/com/schedule/app/data/SupabaseSettingsRepository.kt`
- Create: `app/src/test/java/com/schedule/app/data/SupabaseRepositoryMappingTest.kt`

**Step 1: Write the failing test**

补仓储测试，覆盖：

- 分类列表读取
- 完整任务读取
- 任务新增/编辑
- 日期范围查询
- 设置读取

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Expected: 单一旧仓储无法满足新数据边界。

**Step 3: Write minimal implementation**

拆分仓储并抽出通用请求头、错误处理和查询拼装逻辑。

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Expected: 新仓储的请求和字段映射通过测试。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/data app/src/test/java/com/schedule/app/data
git commit -m "feat: split supabase repositories by domain"
```

### Task 4: Build category management and task editor

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- Create: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`
- Create: `app/src/main/java/com/schedule/app/ui/screens/CategoryManagementScreen.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/ScheduleApp.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/androidTest/java/com/schedule/app/`

**Step 1: Write the failing test**

补 UI 测试，覆盖：

- 新建任务表单渲染
- 标题校验
- 分类选择
- 日期时间输入
- 新建分类和编辑分类

**Step 2: Run test to verify it fails**

Run: `./gradlew connectedAndroidTest`
Expected: 当前没有真实编辑页和分类管理页。

**Step 3: Write minimal implementation**

实现：

- 新建/编辑任务页
- 分类列表与增改入口
- 页面导航
- 基础表单校验

**Step 4: Run test to verify it passes**

Run: `./gradlew connectedAndroidTest`
Expected: 表单和分类关键流程通过。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/ui app/src/main/res/values/strings.xml app/src/androidTest/java/com/schedule/app
git commit -m "feat: add category management and task editor"
```

### Task 5: Upgrade todo screen to full task cards

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- Create: `app/src/main/java/com/schedule/app/domain/usecase/TaskPresentationUseCases.kt`
- Test: `app/src/test/java/com/schedule/app/domain/`

**Step 1: Write the failing test**

补测试，覆盖：

- 未完成/已完成分组
- 日期时间展示排序
- 分类和颜色标签展示
- 完成状态切换

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Expected: 当前待办页仍依赖简化 `TaskListItem`。

**Step 3: Write minimal implementation**

把待办页切到完整任务模型，保留现有完成与排序规则，并展示：

- 分类
- 日期时间
- 全天
- 颜色
- 错误态和空态

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Expected: 领域排序逻辑和待办数据映射通过。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt app/src/main/java/com/schedule/app/domain/usecase app/src/test/java/com/schedule/app/domain
git commit -m "feat: upgrade todo screen with full task model"
```

### Task 6: Connect day/week/month calendar to Supabase data

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- Create: `app/src/main/java/com/schedule/app/domain/usecase/CalendarQueryUseCases.kt`
- Test: `app/src/test/java/com/schedule/app/domain/CalendarCloudAggregationTest.kt`

**Step 1: Write the failing test**

补测试，覆盖：

- 按日聚合任务
- 按周聚合任务
- 月视图任务标记
- 全天任务优先

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Expected: 当前日历页仍使用静态假数据。

**Step 3: Write minimal implementation**

实现：

- 日期范围查询
- 日/周/月视图真实展示
- 任务色块
- 任务点击进入编辑

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Expected: 日历聚合规则通过，页面可渲染真实数据。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt app/src/main/java/com/schedule/app/domain/usecase app/src/test/java/com/schedule/app/domain
git commit -m "feat: connect calendar views to supabase tasks"
```

### Task 7: Implement quadrant view from task attributes

**Files:**
- Modify: `app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt`
- Create: `app/src/main/java/com/schedule/app/domain/usecase/QuadrantGroupingUseCase.kt`
- Test: `app/src/test/java/com/schedule/app/domain/QuadrantGroupingUseCaseTest.kt`

**Step 1: Write the failing test**

补测试，覆盖：

- 重要且紧急
- 重要不紧急
- 不重要但紧急
- 不重要且不紧急
- 象限内排序

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Expected: 当前四象限页还是占位页。

**Step 3: Write minimal implementation**

实现象限分组、列表展示和象限内排序。

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Expected: 象限映射和排序规则通过。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/ui/screens/CommonScreens.kt app/src/main/java/com/schedule/app/domain/usecase app/src/test/java/com/schedule/app/domain
git commit -m "feat: add quadrant screen from task attributes"
```

### Task 8: Add recurrence rules and occurrence handling

**Files:**
- Create: `app/src/main/java/com/schedule/app/domain/usecase/RecurrenceUseCases.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt`
- Modify: `app/src/main/java/com/schedule/app/data/SupabaseRecurrenceRepository.kt`
- Test: `app/src/test/java/com/schedule/app/domain/RecurrenceUseCaseTest.kt`

**Step 1: Write the failing test**

补测试，覆盖：

- 每天重复
- 每周指定星期重复
- 每月重复
- 单次实例完成
- 单次实例覆盖标题或颜色

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Expected: 当前没有重复规则编辑和实例处理。

**Step 3: Write minimal implementation**

实现：

- 重复规则建模
- 编辑页重复规则入口
- 实例查询
- 单次实例状态更新与覆盖

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Expected: 重复规则和实例逻辑通过。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/domain/usecase app/src/main/java/com/schedule/app/ui/screens/TaskEditorScreen.kt app/src/main/java/com/schedule/app/data/SupabaseRecurrenceRepository.kt app/src/test/java/com/schedule/app/domain
git commit -m "feat: add recurrence rules and occurrences"
```

### Task 9: Add settings screen and global preferences

**Files:**
- Create: `app/src/main/java/com/schedule/app/ui/screens/SettingsScreen.kt`
- Modify: `app/src/main/java/com/schedule/app/ui/ScheduleApp.kt`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/java/com/schedule/app/data/SettingsRepositoryTest.kt`

**Step 1: Write the failing test**

补测试，覆盖：

- 默认视图读取
- 周起始日更新
- 默认分类更新

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Expected: 当前设置能力尚未实现。

**Step 3: Write minimal implementation**

实现轻量设置页与 `app_settings` 读写。

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Expected: 设置数据读写通过。

**Step 5: Commit**

```bash
git add app/src/main/java/com/schedule/app/ui app/src/main/res/values/strings.xml app/src/test/java/com/schedule/app/data
git commit -m "feat: add settings screen and app preferences"
```

### Task 10: Verification and documentation alignment

**Files:**
- Modify: `README.md`
- Modify: `docs/README or relevant docs`
- Modify: `docs/plans/2026-03-19-supabase-cloud-full-app-design.md`

**Step 1: Write the failing test**

整理一份验收清单，覆盖：

- 分类管理
- 任务新增/编辑/完成
- 日历三视图
- 四象限
- 重复任务
- 设置

**Step 2: Run test to verify it fails**

Run: `./gradlew test`
Run: `./gradlew connectedAndroidTest`
Expected: 暴露剩余回归问题或文档未对齐项。

**Step 3: Write minimal implementation**

修复收尾问题，更新 README 与文档中的实际能力说明。

**Step 4: Run test to verify it passes**

Run: `./gradlew test`
Run: `./gradlew connectedAndroidTest`
Expected: 核心能力通过验证，文档与实现一致。

**Step 5: Commit**

```bash
git add README.md docs app
git commit -m "chore: verify supabase cloud schedule app and align docs"
```

## Notes

- 当前目录不是 git 仓库，计划中的 commit 步骤暂时只作为执行参考。
- 当前终端环境未验证 `gradlew` 是否可运行，实际执行前应先确认本机 JDK/Android 环境可用。
