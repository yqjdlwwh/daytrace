# 接口与 Supabase Cloud 数据结构文档

## 1. 文档目标

本文件用于统一当前 Supabase Cloud 版本的数据落地方式，并为未来双端互通预留接口规范。

说明：

- 当前阶段使用 Supabase Cloud 作为主数据源
- 当前阶段不做登录，不做多用户隔离
- 旧版 `tasks` 简化字段会保留为兼容字段
- 新版云端字段以 `category_id`、`status`、`task_date` 等为主

## 2. 数据设计原则

- 所有核心实体都使用稳定唯一 ID
- 日期与时间分离，便于日历和全天任务处理
- 重复规则与任务实例分离
- 排序字段由业务控制，不依赖界面顺序
- 保留 `updated_at`、软删除和版本字段
- 兼容旧版待办页使用的 `category` 和 `is_completed`

## 3. 云端数据库总览

当前云端 schema 至少包含以下表：

- `categories`
- `tasks`
- `recurrence_rules`
- `task_occurrences`
- `app_settings`

## 4. 云端数据库表结构

### 4.1 `categories`

用途：

- 存储任务分类

字段建议：

| 字段名 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | TEXT | 是 | 分类唯一 ID |
| `name` | TEXT | 是 | 分类名称 |
| `color` | TEXT | 否 | 默认颜色值，如 `#5BC0BE` |
| `sort_order` | INTEGER | 是 | 分类排序 |
| `is_deleted` | BOOLEAN | 是 | 软删除标记 |
| `created_at` | TIMESTAMPTZ | 是 | 创建时间 |
| `updated_at` | TIMESTAMPTZ | 是 | 更新时间 |

索引建议：

- `idx_categories_sort_order`
- `idx_categories_updated_at`

### 4.2 `tasks`

用途：

- 存储非重复任务主体，或重复任务母体

说明：

- `category` 和 `is_completed` 会保留为旧版客户端兼容字段
- `category_id` 和 `status` 是云端版本的主字段

字段建议：

| 字段名 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | TEXT | 是 | 任务唯一 ID |
| `title` | TEXT | 是 | 任务标题 |
| `description` | TEXT | 否 | 任务描述 |
| `category` | TEXT | 是 | 旧版分类字段，兼容 `work` / `life` |
| `category_id` | TEXT | 否 | 关联分类 ID |
| `task_date` | DATE | 是 | 任务日期，如 `2026-03-18` |
| `task_time` | TIME | 否 | 任务时间，如 `14:30` |
| `is_all_day` | BOOLEAN | 是 | 是否全天 |
| `status` | TEXT | 是 | `active` / `completed` / `archived` |
| `is_completed` | BOOLEAN | 是 | 旧版完成字段，兼容当前待办页 |
| `display_color` | TEXT | 否 | 任务显示颜色 |
| `importance_level` | INTEGER | 是 | 0 或 1 |
| `urgency_level` | INTEGER | 是 | 0 或 1 |
| `sort_order` | DOUBLE PRECISION | 是 | 排序权重 |
| `source_type` | TEXT | 是 | `single` / `recurring_master` |
| `recurrence_rule_id` | TEXT | 否 | 关联重复规则 ID |
| `is_deleted` | BOOLEAN | 是 | 软删除标记 |
| `created_at` | TIMESTAMPTZ | 是 | 创建时间 |
| `updated_at` | TIMESTAMPTZ | 是 | 更新时间 |
| `version` | INTEGER | 是 | 数据版本号，默认 1 |

索引建议：

- `idx_tasks_task_date`
- `idx_tasks_category_id`
- `idx_tasks_status`
- `idx_tasks_sort_order`
- `idx_tasks_updated_at`

### 4.3 `recurrence_rules`

用途：

- 描述重复规则母体

字段建议：

| 字段名 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | TEXT | 是 | 规则唯一 ID |
| `task_id` | TEXT | 是 | 所属任务母体 ID |
| `frequency` | TEXT | 是 | `daily` / `weekly` / `monthly` / `yearly` / `custom` |
| `interval_value` | INTEGER | 是 | 间隔值，如每 2 天 |
| `weekdays` | TEXT | 否 | 周重复时的星期集合，如 `1,3,5` |
| `monthday` | INTEGER | 否 | 每月的第几天 |
| `custom_payload` | TEXT | 否 | 自定义规则 JSON |
| `end_type` | TEXT | 是 | `never` / `date` / `count` |
| `end_date` | DATE | 否 | 结束日期 |
| `occurrence_limit` | INTEGER | 否 | 生成次数上限 |
| `is_deleted` | BOOLEAN | 是 | 软删除标记 |
| `created_at` | TIMESTAMPTZ | 是 | 创建时间 |
| `updated_at` | TIMESTAMPTZ | 是 | 更新时间 |

索引建议：

- `idx_recurrence_rules_task_id`
- `idx_recurrence_rules_updated_at`

### 4.4 `task_occurrences`

用途：

- 存储重复任务实例和单次覆盖信息

字段建议：

| 字段名 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | TEXT | 是 | 实例唯一 ID |
| `task_id` | TEXT | 是 | 关联母任务 ID |
| `recurrence_rule_id` | TEXT | 是 | 关联规则 ID |
| `occurrence_date` | DATE | 是 | 实例日期 |
| `occurrence_time` | TIME | 否 | 实例时间 |
| `status` | TEXT | 是 | `active` / `completed` / `skipped` |
| `override_title` | TEXT | 否 | 单次标题覆盖 |
| `override_description` | TEXT | 否 | 单次描述覆盖 |
| `override_color` | TEXT | 否 | 单次颜色覆盖 |
| `sort_order` | DOUBLE PRECISION | 是 | 实例排序权重 |
| `is_deleted` | BOOLEAN | 是 | 软删除标记 |
| `created_at` | TIMESTAMPTZ | 是 | 创建时间 |
| `updated_at` | TIMESTAMPTZ | 是 | 更新时间 |
| `version` | INTEGER | 是 | 数据版本号 |

索引建议：

- `idx_task_occurrences_task_id`
- `idx_task_occurrences_occurrence_date`
- `idx_task_occurrences_status`
- `idx_task_occurrences_updated_at`

### 4.5 `app_settings`

用途：

- 存储全局设置

字段建议：

| 字段名 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `id` | TEXT | 是 | 固定主键 |
| `default_view` | TEXT | 否 | 默认首页或默认日历视图 |
| `week_start_day` | SMALLINT | 是 | 0-6 |
| `default_category_id` | TEXT | 否 | 默认分类 |
| `reminder_enabled` | BOOLEAN | 是 | 开关 |
| `theme_mode` | TEXT | 否 | 主题模式预留 |
| `created_at` | TIMESTAMPTZ | 是 | 创建时间 |
| `updated_at` | TIMESTAMPTZ | 是 | 更新时间 |

### 4.6 `sync_meta`

用途：

- 为未来同步预留脏数据和同步记录

字段建议：

| 字段名 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `entity_type` | TEXT | 是 | 实体类型 |
| `entity_id` | TEXT | 是 | 实体 ID |
| `sync_status` | TEXT | 是 | `local_only` / `dirty` / `synced` |
| `last_synced_at` | TIMESTAMPTZ | 否 | 最近同步时间 |
| `conflict_flag` | BOOLEAN | 是 | 是否存在冲突 |

说明：

- 第一阶段可不真正使用，但建议保留模型预留

## 5. 表关系说明

```text
categories (1) -------- (n) tasks
tasks (1) ------------ (0..1) recurrence_rules
tasks (1) ------------ (n) task_occurrences
recurrence_rules (1) -- (n) task_occurrences
```

## 6. 云端数据库 SQL 草案

以下为 Supabase/PostgreSQL 可参考的建表示意，实际以 `supabase/sql/2026-03-19_full_schema_upgrade.sql` 为准：

```sql
CREATE TABLE categories (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  color TEXT,
  sort_order INTEGER NOT NULL DEFAULT 0,
  is_deleted BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now()),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now())
);

CREATE TABLE tasks (
  id TEXT PRIMARY KEY,
  title TEXT NOT NULL,
  description TEXT NOT NULL DEFAULT '',
  category TEXT NOT NULL DEFAULT 'work',
  category_id TEXT,
  task_date DATE NOT NULL DEFAULT current_date,
  task_time TIME,
  is_all_day BOOLEAN NOT NULL DEFAULT false,
  status TEXT NOT NULL DEFAULT 'active',
  is_completed BOOLEAN NOT NULL DEFAULT false,
  display_color TEXT,
  importance_level INTEGER NOT NULL DEFAULT 0,
  urgency_level INTEGER NOT NULL DEFAULT 0,
  sort_order DOUBLE PRECISION NOT NULL DEFAULT 1,
  source_type TEXT NOT NULL DEFAULT 'single',
  recurrence_rule_id TEXT,
  is_deleted BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now()),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now()),
  version INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE recurrence_rules (
  id TEXT PRIMARY KEY,
  task_id TEXT NOT NULL UNIQUE,
  frequency TEXT NOT NULL,
  interval_value INTEGER NOT NULL DEFAULT 1,
  weekdays TEXT,
  monthday INTEGER,
  custom_payload TEXT,
  end_type TEXT NOT NULL DEFAULT 'never',
  end_date DATE,
  occurrence_limit INTEGER,
  is_deleted BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now()),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now())
);

CREATE TABLE task_occurrences (
  id TEXT PRIMARY KEY,
  task_id TEXT NOT NULL,
  recurrence_rule_id TEXT NOT NULL,
  occurrence_date DATE NOT NULL,
  occurrence_time TIME,
  status TEXT NOT NULL DEFAULT 'active',
  override_title TEXT,
  override_description TEXT,
  override_color TEXT,
  sort_order DOUBLE PRECISION NOT NULL DEFAULT 1,
  is_deleted BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now()),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now()),
  version INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE app_settings (
  id TEXT PRIMARY KEY DEFAULT 'default',
  default_view TEXT NOT NULL DEFAULT 'todo',
  week_start_day SMALLINT NOT NULL DEFAULT 1,
  default_category_id TEXT,
  reminder_enabled BOOLEAN NOT NULL DEFAULT false,
  theme_mode TEXT NOT NULL DEFAULT 'system',
  created_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now()),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT timezone('utc', now())
);
```

## 7. 目标态接口设计预留

当前阶段不实现真实自建服务端接口，但客户端资源模型建议按以下方式对齐 Supabase 表字段。

### 7.1 分类接口

#### `GET /categories`

返回示例：

```json
[
  {
    "id": "work",
    "name": "工作",
    "color": "#5BC0BE",
    "sortOrder": 1,
    "updatedAt": "2026-03-18T10:00:00Z"
  }
]
```

#### `POST /categories`

请求示例：

```json
{
  "name": "生活",
  "color": "#F4A261"
}
```

#### `PATCH /categories/{id}`

#### `DELETE /categories/{id}`

### 7.2 任务接口

#### `GET /tasks`

支持查询参数：

- `date`
- `from`
- `to`
- `categoryId`
- `status`
- `viewType`

返回示例：

```json
[
  {
    "id": "task_001",
    "title": "写项目方案",
    "description": "",
    "category": "work",
    "categoryId": "work",
    "taskDate": "2026-03-18",
    "taskTime": "09:00",
    "isAllDay": false,
    "status": "active",
    "isCompleted": false,
    "displayColor": "#FFD166",
    "importanceLevel": 1,
    "urgencyLevel": 1,
    "sortOrder": 12.5,
    "sourceType": "single",
    "recurrenceRuleId": null,
    "updatedAt": "2026-03-18T10:00:00Z",
    "version": 1
  }
]
```

#### `POST /tasks`

请求示例：

```json
{
  "title": "写项目方案",
  "description": "",
  "categoryId": "work",
  "taskDate": "2026-03-18",
  "taskTime": "09:00",
  "isAllDay": false,
  "displayColor": "#FFD166",
  "importanceLevel": 1,
  "urgencyLevel": 1,
  "recurrence": null
}
```

#### `PATCH /tasks/{id}`

用途：

- 更新任务基础字段

#### `PATCH /tasks/{id}/status`

请求示例：

```json
{
  "status": "completed"
}
```

#### `PATCH /tasks/reorder`

请求示例：

```json
{
  "items": [
    { "id": "task_001", "sortOrder": 10.0 },
    { "id": "task_002", "sortOrder": 20.0 }
  ]
}
```

#### `DELETE /tasks/{id}`

### 7.3 重复规则接口

#### `POST /tasks/{id}/recurrence`

请求示例：

```json
{
  "frequency": "weekly",
  "intervalValue": 1,
  "weekdays": [1, 3, 5],
  "endType": "never"
}
```

#### `PATCH /recurrence-rules/{id}`

#### `DELETE /recurrence-rules/{id}`

### 7.4 重复实例接口

#### `GET /task-occurrences`

用途：

- 按日期范围获取重复实例

#### `PATCH /task-occurrences/{id}`

用途：

- 编辑单次实例

#### `PATCH /task-occurrences/{id}/status`

用途：

- 完成、恢复或跳过某一次实例

### 7.5 设置接口

#### `GET /settings`

#### `PATCH /settings`

请求示例：

```json
{
  "defaultView": "todo",
  "weekStartDay": 1,
  "defaultCategoryId": "work"
}
```

## 8. 排序策略说明

### 8.1 清单排序

清单页排序规则建议：

1. 未完成在前
2. 已完成在后
3. 同一状态组内按 `sort_order` 升序
4. 同序号冲突时按 `updated_at` 兜底

### 8.2 日历排序

日历内建议：

1. 全天任务优先
2. 再按时间顺序
3. 同时间按 `sort_order`

### 8.3 四象限排序

仅在单个象限内按 `sort_order` 排序。

## 9. 重复任务数据策略

### 9.1 推荐方式

- `tasks` 保存母任务
- `recurrence_rules` 保存重复逻辑
- `task_occurrences` 保存具体实例

### 9.2 原因

这样可以支持：

- 只完成某一次
- 只修改某一次标题或颜色
- 跳过某一次任务
- 未来同步时进行实例级别合并

## 10. 冲突与同步预留

虽然第一阶段不做同步，但建议从一开始遵守以下规则：

- 每条记录都有 `updated_at`
- 每条记录支持软删除
- 每条记录支持 `version`
- 不使用本地自增整数作为跨端主键

## 11. 开发建议

如果后续继续扩展客户端，建议把以下层分开：

- `Entity`：数据库实体
- `Model`：领域模型
- `Repository`：仓储接口
- `Mapper`：实体与模型转换
- `UseCase`：排序、完成、重复生成等业务逻辑

这样后续接入 Web 或服务端时，模型和规则更容易复用。
