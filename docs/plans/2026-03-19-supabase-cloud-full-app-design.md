# Supabase Cloud Full App Design

## Goal

在不做登录的前提下，将当前 Android + Supabase 原型升级为完整的云端日程管理 App，覆盖分类、任务、日历、四象限、重复任务与设置，并以 Supabase Cloud 作为唯一主数据源。

## Current State

当前项目已经具备以下基础：

- Android Compose 工程骨架
- 底部导航结构
- Supabase URL 和 publishable key 注入
- `public.tasks` 的简化表结构
- 待办页对 Supabase 的基础读写
- “我的”页面上的连接状态检查

当前主要缺口在于：数据模型仍是简化版，只覆盖标题、完成状态、排序、分类；页面上只有待办页接入真实数据，其余页面仍是占位或假数据。

## Product Direction

本阶段按“Supabase Cloud 主后端”推进，而不是“本地优先”。Android 端直接通过 Supabase REST/PostgREST 访问云端数据。首期不做登录，不做多端用户隔离，也不做离线优先和冲突合并。

目标是先跑通单空间、单租户风格的真实云端产品闭环，再为未来的账号体系和 RLS 隔离预留演进边界。

## Chosen Approach

采用“渐进式云端扩展”路线：

1. 保留当前 Android 工程和 Supabase 接入方式
2. 在 Supabase 中把简化 schema 升级为完整业务 schema
3. 在 Android 端重构领域模型、DTO 和仓储层
4. 按页面依赖顺序逐步替换占位页
5. 最后接入重复任务这类高复杂度能力

这样做的原因：

- 与现有代码连续，返工最少
- 待办页可以在演进过程中保持可用
- 先稳定基础 CRUD，再引入重复任务和多视图聚合

## Architecture

### Backend

Supabase Cloud 作为唯一主数据源，当前阶段直接使用：

- PostgreSQL 表
- PostgREST 接口
- RLS 策略

首期不引入自建业务后端，不引入 Edge Functions 作为主链路。Android 客户端直接访问 Supabase REST 接口。

### Android

Android 端保留 Kotlin + Jetpack Compose 架构，按以下层次组织：

- `data/remote`：Supabase DTO、请求参数、REST 仓储
- `domain/model`：任务、分类、重复规则、重复实例等业务模型
- `domain/usecase`：排序、过滤、四象限归类、日历聚合、重复实例处理
- `ui/screens`：Compose 页面与交互状态

页面不直接承载复杂业务规则，排序、四象限和重复任务逻辑统一放入领域层。

## Data Model

云端首期保留以下核心表：

- `categories`
- `tasks`
- `recurrence_rules`
- `task_occurrences`
- `app_settings`

### categories

用于任务分类，包含：

- `id`
- `name`
- `color`
- `sort_order`
- `is_deleted`
- `created_at`
- `updated_at`

### tasks

任务表同时承载单次任务和重复任务母体，包含：

- `id`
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
- `sort_order`
- `source_type`
- `recurrence_rule_id`
- `is_deleted`
- `created_at`
- `updated_at`
- `version`

其中：

- `status` 使用字符串枚举，如 `active`、`completed`、`archived`
- `source_type` 使用 `single` 或 `recurring_master`

### recurrence_rules

描述重复规则本身，包含频率、间隔、自定义星期、截止日期、次数上限等字段。

### task_occurrences

保存重复任务实例，并承载单次实例的状态和覆盖字段。这样可支持：

- 完成某一次
- 跳过某一次
- 修改某一次标题、描述、颜色、时间

### app_settings

首期做轻量全局配置，包含：

- `default_view`
- `week_start_day`
- `default_category_id`

## No-Login Strategy

本阶段不做登录，因此：

- 首期不加 `user_id`
- 所有数据视为单空间共享数据
- RLS 不做用户隔离，只开放 App 所需最小权限

这与当前原型一致，但 Android 端仓储和模型命名要保留未来加 `user_id` 的演进空间，避免后续强耦合在“公共数据”假设上。

## Migration Strategy

为兼容当前已经上线到原型层的 `public.tasks`，数据库迁移分三步：

1. 先在现有 `tasks` 上追加缺失字段，并兼容老数据
2. 新建 `categories`、`recurrence_rules`、`task_occurrences`、`app_settings`
3. Android 端从旧 DTO 逐步切换到新 DTO 和新查询方式

这样可以保证待办页在迁移期间持续可用，不必停机式重做。

## Feature Rollout

功能按以下顺序落地：

1. 分类管理 + 新建/编辑任务
2. 待办页升级为完整任务卡片
3. 日历页接真实云端数据
4. 四象限页接真实归类逻辑
5. 重复任务规则与实例
6. 设置页和收尾体验

这个顺序的原因是：

- 分类和编辑页是数据录入入口
- 待办、日历、四象限共享同一批任务数据
- 重复任务会影响查询、展示和完成状态，是后置复杂能力

## Repository Strategy

当前单一的 `SupabaseTaskRepository` 将拆分为：

- `SupabaseCategoryRepository`
- `SupabaseTaskRepository`
- `SupabaseRecurrenceRepository`
- `SupabaseSettingsRepository`

拆分后每个仓储只负责单一实体边界，减少后续字段扩展和问题定位成本。

## UI Strategy

### Task Editing

优先补齐新建/编辑任务页，支持：

- 标题
- 描述
- 分类
- 日期
- 时间
- 全天
- 颜色
- 重要/紧急
- 重复规则入口

### Todo

待办页升级为真实任务列表视图，保留：

- 未完成在上、已完成在下
- 完成后删除线
- 组内排序

并新增：

- 日期时间展示
- 分类色彩与标签
- 更完整的错误反馈

### Calendar

日历页不再使用假数据，改为：

- 日视图按选中日期查询
- 周视图按日期区间查询
- 月视图显示任务分布与色块标记

### Quadrant

四象限页根据任务的 `importance_level` 与 `urgency_level` 自动归类，先支持象限内展示和排序，不支持拖拽跨象限改属性。

## Repeating Tasks Strategy

重复任务采用“母体 + 规则 + 实例”模型，不在客户端查询时动态推导最终状态。

推荐策略：

- `tasks` 保存母体
- `recurrence_rules` 保存规则
- `task_occurrences` 保存实例

这样可以稳定支持日历展示、单次完成、单次跳过、单次编辑与未来同步升级。

## Error Handling

错误统一分为三类：

### Config Errors

例如：

- `.env` 缺失
- `BuildConfig` 注入失败
- URL 或 Key 为空

这类错误在“我的”页面和相关功能页直接明确提示。

### Network or Permission Errors

例如：

- `401`
- `403`
- `404`
- `5xx`

统一转为可读中文信息，不将原始技术细节直接暴露给最终用户。

### Validation Errors

例如：

- 标题为空
- 分类不存在
- 重复规则不完整

尽量在客户端提交前拦截。

## Data Strategy

首期采用“云端为主源，前端轻缓存”的数据策略：

- 进入页面优先拉取 Supabase 云端数据
- 页面内允许短期内存态缓存
- 首期不引入 Room 双写缓存
- 首期不做离线优先

这样可以显著降低复杂度，并与“无登录、单空间”阶段的目标保持一致。

## Testing Strategy

测试分三层推进：

### Domain Tests

覆盖：

- 排序规则
- 四象限归类
- 月历网格
- 重复实例生成

### DTO and Repository Tests

覆盖：

- 字段映射
- 请求载荷
- 状态枚举转换

### UI Tests

优先覆盖关键路径：

- 待办列表渲染
- 新建任务
- 编辑任务
- 切换完成状态

## Implementation Order

1. 升级 Supabase schema，并兼容当前 `tasks`
2. 扩展 Android 领域模型、DTO 和仓储边界
3. 完成分类管理与任务编辑页
4. 升级待办页为真实任务视图
5. 接入日历页真实数据
6. 接入四象限页真实数据
7. 实现重复任务规则与实例
8. 完成设置页与收尾体验

## Risks

主要风险包括：

- 当前简化 `tasks` 表向完整模型迁移时的兼容性
- 重复任务对查询和展示逻辑的复杂度提升
- 无登录模式下 RLS 过宽导致误操作风险
- 页面全部依赖云端后，网络异常时的体验退化

对应策略：

- 迁移时先兼容旧字段，再切客户端
- 把重复任务放到后期单独推进
- RLS 只开放最小必要权限
- 统一错误态和空态展示

## Notes

当前目录不是 git 仓库，因此本次只落地设计文档，不执行 commit。
