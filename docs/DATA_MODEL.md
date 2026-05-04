# 数据模型文档

## 1. 设计原则

- 第一阶段使用本地存储
- 数据结构按未来双端同步标准设计
- 每个核心实体使用稳定唯一 ID
- 重复规则与任务实例拆分建模

## 2. 实体定义

## 2.1 Category

字段：
- `id`
- `name`
- `color`
- `sort_order`
- `created_at`
- `updated_at`

## 2.2 Task

字段：
- `id`
- `title`
- `description`
- `category_id`
- `start_date`
- `start_time`
- `is_all_day`
- `status`
- `display_color`
- `importance_level`
- `urgency_level`
- `sort_order`
- `recurrence_rule_id`
- `created_at`
- `updated_at`

说明：
- `status` 建议至少包含 `active`、`completed`、`archived`

## 2.3 RecurrenceRule

字段：
- `id`
- `task_id`
- `frequency`
- `interval`
- `weekdays`
- `monthday`
- `end_type`
- `end_date`
- `occurrence_limit`
- `created_at`
- `updated_at`

## 2.4 TaskOccurrence

字段：
- `id`
- `task_id`
- `occurrence_date`
- `occurrence_start_time`
- `status`
- `override_color`
- `override_title`
- `sort_order`
- `created_at`
- `updated_at`

说明：
- 用于记录重复任务的单次实例状态与局部修改

## 2.5 AppSetting

字段：
- `id`
- `default_view`
- `week_start_day`
- `default_category_id`
- `reminder_enabled`
- `created_at`
- `updated_at`

## 3. 关系说明

- 一个分类可关联多个任务
- 一个任务可选关联一个重复规则
- 一个重复规则可生成多个任务实例
- 一个任务实例继承任务主体信息，可局部覆盖显示属性

## 4. 同步预留

为未来双端同步预留以下字段或能力：
- 全局唯一 ID
- `updated_at`
- 软删除标记
- 变更版本号或脏标记

