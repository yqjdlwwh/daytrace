# Shared Mock Contract

## Goal

定义 Android 与 Web 高保真静态页面共用的 mock 数据结构，让双端页面在不接真实 Supabase 请求时，依然严格贴合已确认的云端数据模型。

## Principles

- 字段命名优先对齐 Supabase Cloud
- UI 可以做展示层转换，但 mock 原始数据保持云端语义
- 双端使用同一批样例任务、分类、设置与统计摘要

## Mock Entities

### Category

```json
{
  "id": "work",
  "name": "工作",
  "color": "#5BC0BE",
  "sort_order": 1,
  "is_deleted": false
}
```

字段说明：

- `id`
- `name`
- `color`
- `sort_order`
- `is_deleted`

### Task

```json
{
  "id": "task_001",
  "title": "写项目方案",
  "description": "先把第一版结构梳理出来",
  "category_id": "work",
  "task_date": "2026-03-19",
  "task_time": "09:30",
  "is_all_day": false,
  "status": "active",
  "display_color": "#FFD166",
  "importance_level": 1,
  "urgency_level": 1,
  "sort_order": 10,
  "source_type": "single",
  "recurrence_rule_id": null,
  "is_deleted": false
}
```

字段说明：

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

### Recurrence Rule

```json
{
  "id": "rule_001",
  "task_id": "task_010",
  "frequency": "weekly",
  "interval_value": 1,
  "weekdays": "1,3,5",
  "monthday": null,
  "custom_payload": null,
  "end_type": "never",
  "end_date": null,
  "occurrence_limit": null,
  "is_deleted": false
}
```

### Task Occurrence

```json
{
  "id": "occ_001",
  "task_id": "task_010",
  "recurrence_rule_id": "rule_001",
  "occurrence_date": "2026-03-21",
  "occurrence_time": "09:30",
  "status": "completed",
  "override_title": null,
  "override_description": null,
  "override_color": null,
  "sort_order": 12,
  "is_deleted": false
}
```

### App Settings

```json
{
  "id": "default",
  "default_view": "todo",
  "week_start_day": 1,
  "default_category_id": "work",
  "reminder_enabled": false,
  "theme_mode": "system"
}
```

## Shared Mock Data Sets

双端共享以下样例数据组：

### Categories

- 工作
- 生活
- 学习
- 健康

### Tasks

任务样例需覆盖：

- 未完成任务
- 已完成任务
- 全天任务
- 定时任务
- 不同分类任务
- 四象限四种组合
- 带颜色任务
- 重复任务母体

### Calendar Samples

日历样例需覆盖：

- 同一天多个任务
- 一周分散任务
- 月历格中多色块任务
- 当日过多时的折叠提示

### Stats Samples

统计样例需覆盖：

- 今日完成数
- 本周完成率
- 分类分布
- 7 日趋势

## Recommended Sample Categories

```json
[
  { "id": "work", "name": "工作", "color": "#5BC0BE", "sort_order": 1, "is_deleted": false },
  { "id": "life", "name": "生活", "color": "#F4A261", "sort_order": 2, "is_deleted": false },
  { "id": "study", "name": "学习", "color": "#8E9AAF", "sort_order": 3, "is_deleted": false },
  { "id": "health", "name": "健康", "color": "#84A59D", "sort_order": 4, "is_deleted": false }
]
```

## Recommended Sample Tasks

至少准备以下 8 条样例任务：

1. 工作 / 未完成 / 重要且紧急 / 有时间
2. 工作 / 已完成 / 有时间
3. 生活 / 未完成 / 全天
4. 学习 / 未完成 / 重要不紧急
5. 健康 / 未完成 / 不重要但紧急
6. 生活 / 未完成 / 不重要且不紧急
7. 工作 / 带重复规则母体
8. 生活 / 带自定义颜色

## UI Mapping Rules

### Status

- `active` 显示为未完成
- `completed` 显示为已完成
- `archived` 在静态页面中可先不作为主展示重点

### Importance and Urgency

- `importance_level = 1` 表示重要
- `urgency_level = 1` 表示紧急

四象限映射：

- 1 / 1 -> 重要且紧急
- 1 / 0 -> 重要不紧急
- 0 / 1 -> 不重要但紧急
- 0 / 0 -> 不重要且不紧急

### Time Display

- `is_all_day = true` 时显示“全天”
- `task_time = null` 时仅显示日期
- `task_time` 存在时显示标准时间文本

## Static Interaction Rules

高保真静态页面中允许以下模拟交互：

- 视图切换
- 筛选切换
- 表单输入演示
- 页面跳转
- 状态样例切换

当前阶段不要求：

- 真实数据写入
- 真实接口请求
- 真实持久化

## Notes

- 所有后续 Android 和 Web mock 数据文件都应以本契约为准。
- 如字段有变更，先更新本文件，再同步页面实现。
