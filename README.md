# Schedule App 项目总览

## 项目简介

这是一个面向个人效率管理的日程应用项目，目标形态为：

- 安卓 App
- Web App
- 双端共享统一的任务逻辑与数据模型

当前阶段的产品策略为：

- 目标态按“双端互通”设计
- 第一阶段按“本地优先 MVP”实施
- 先打磨任务、日历、四象限等核心体验
- 暂不实现登录、云同步和多人协作

## 当前项目状态

当前仓库已经进入“前后端分离、双端页面先行”的阶段，现状包括：

- Android 高保真静态前端页面壳
- Web 高保真静态前端页面壳
- Supabase Cloud 数据结构设计与迁移脚本
- 产品、交互、数据和实施文档

目前目录下主要包含：

- 参考样式图
- 产品与开发文档
- 实施计划
- Android 项目骨架
- Web 前端静态原型

## 文档目录

### 核心必读

- [产品需求文档](d:/project/schedule/docs/PRD.md)
- [功能规格说明](d:/project/schedule/docs/FSD.md)
- [设计总文档](d:/project/schedule/docs/plans/2026-03-18-schedule-app-design.md)

### 产品与结构文档

- [MVP 范围说明](d:/project/schedule/docs/MVP_SCOPE.md)
- [信息架构 IA](d:/project/schedule/docs/IA.md)
- [用户流程文档](d:/project/schedule/docs/USER_FLOWS.md)
- [交互规则文档](d:/project/schedule/docs/INTERACTION_RULES.md)

### 界面与原型文档

- [页面原型与界面说明](d:/project/schedule/docs/UI_SPEC.md)
- [低保真线框图文档](d:/project/schedule/docs/WIREFRAMES.md)

### 数据与技术文档

- [数据模型文档](d:/project/schedule/docs/DATA_MODEL.md)
- [接口与本地数据库表结构文档](d:/project/schedule/docs/API_AND_DB_SPEC.md)
- [技术架构建议文档](d:/project/schedule/docs/TECH_ARCHITECTURE.md)

### 开发计划文档

- [实施计划](d:/project/schedule/docs/plans/2026-03-18-schedule-app-implementation.md)

### 当前代码骨架

- [Android 项目设置](d:/project/schedule/settings.gradle.kts)
- [根构建脚本](d:/project/schedule/build.gradle.kts)
- [App 模块构建脚本](d:/project/schedule/app/build.gradle.kts)
- [应用入口](d:/project/schedule/app/src/main/java/com/schedule/app/MainActivity.kt)
- [底部导航壳子](d:/project/schedule/app/src/main/java/com/schedule/app/ui/ScheduleApp.kt)
- [首个领域测试](d:/project/schedule/app/src/test/java/com/schedule/app/domain/TaskListOrderingUseCaseTest.kt)
- [Web 前端入口](d:/project/schedule/web/src/App.tsx)
- [共享前端 mock 参考](d:/project/schedule/docs/frontend/mock-data-reference.json)

## 推荐阅读顺序

如果你要快速理解整个项目，建议按这个顺序看：

1. [PRD.md](d:/project/schedule/docs/PRD.md)
2. [FSD.md](d:/project/schedule/docs/FSD.md)
3. [IA.md](d:/project/schedule/docs/IA.md)
4. [UI_SPEC.md](d:/project/schedule/docs/UI_SPEC.md)
5. [WIREFRAMES.md](d:/project/schedule/docs/WIREFRAMES.md)
6. [DATA_MODEL.md](d:/project/schedule/docs/DATA_MODEL.md)
7. [API_AND_DB_SPEC.md](d:/project/schedule/docs/API_AND_DB_SPEC.md)
8. [2026-03-18-schedule-app-implementation.md](d:/project/schedule/docs/plans/2026-03-18-schedule-app-implementation.md)

## 产品核心定义

本项目当前已经明确的核心能力包括：

- 分类管理
- 任务清单
- 完成状态与删除线
- 已完成任务下沉
- 组内拖拽排序
- 日视图、周视图、月视图
- 任务颜色设置
- 重复规则
- 四象限管理

## 第一阶段 MVP 边界

第一阶段会优先实现：

- 本地数据存储
- 安卓端核心体验
- 可扩展的数据模型

第一阶段暂不实现：

- 登录注册
- 云同步
- 多端实时互通
- 多人协作

## 设计参考

项目中已有参考样式图：

- `参照样式.jpg`

其视觉方向偏向：

- 清爽
- 多色块月历
- 轻量底部导航
- 高信息密度但不杂乱

## 后续开发建议

建议后续按以下顺序推进：

1. 继续打磨 Android 与 Web 的高保真静态页面
2. 统一双端 mock 数据与状态表现
3. 将 Web 与 Android 页面逐步接入真实状态管理
4. 按 Supabase Cloud schema 接入真实接口
5. 完成日历、四象限、统计与设置的真实数据绑定

## 本地启动说明

当前已经补好了一个可继续扩展的 Android Studio 工程骨架，以及一个可运行的 Web 前端静态原型。

### Android

包含：

- Kotlin + Compose + Navigation 的基础结构
- 5 个底部导航页
- 任务编辑页与分类管理页
- 双端对齐的高保真静态页面状态
- 一组领域与前端 helper 测试

启动建议：

1. 使用 Android Studio 打开当前目录 `d:\project\schedule`
2. 如果本机未安装 JDK，先在 Android Studio 中配置 JDK 17
3. 使用 Android Studio 生成或同步 Gradle Wrapper
4. 执行同步后，先运行单元测试，再启动模拟器查看界面骨架

终端验证命令：

```bash
.\gradlew.bat :app:testDebugUnitTest
```

### Web

Web 端使用 Vite + React，当前用于承载高保真静态页面原型。

启动建议：

1. 进入目录 `d:\project\schedule\web`
2. 安装依赖
3. 启动开发服务器或执行构建

命令：

```bash
npm install
npm run dev
```

构建验证：

```bash
npm run build
```

当前环境限制：

- 终端环境可运行仓库内 JDK 和 Web 工具链
- 当前已验证 Android 单元测试和 Web 构建
- 尚未在这个会话里连接真实 Supabase Cloud 做页面数据绑定验证

## 备注

- 当前目录不是 git 仓库，因此文档尚未提交版本管理
- 如果后续初始化仓库，建议优先提交当前文档基线
- 如果准备进入开发，可直接从实施计划文档开始执行
# daytrace
# daytrace
