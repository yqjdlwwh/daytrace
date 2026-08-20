# 技术架构建议文档

## 1. 总体策略

采用 Android 单端应用与 Supabase 云端服务的技术策略，围绕统一任务模型、多视图渲染、账号认证与远程数据访问展开。

## 2. 目标态架构

- Android Client
- Supabase Auth
- Supabase PostgREST

## 3. 第一阶段架构要求

- 远程数据结构需支持任务、分类、重复规则、实例记录
- 领域模型需独立于界面层
- 时间、排序、颜色、状态规则需在单一逻辑层统一处理

## 4. 推荐技术思路

- Android：可采用 Kotlin + Jetpack Compose + Room
- 接口层：Supabase PostgREST
- 数据访问层保留仓储抽象，隔离界面与远程 DTO

## 5. 关键技术难点

- 重复任务实例化策略
- 列表与日历视图的状态一致性
- 排序权重在不同视图下的解释
- Token 刷新、RLS 与远程写入一致性
