# 日迹 DayTrace

日迹是一个 Android 个人任务与日程管理应用，使用 Kotlin、Jetpack Compose 和 Supabase 构建。

## 当前功能

- 邮箱注册、登录、密码修改和自动刷新登录状态
- 任务创建、编辑、完成状态与远程存储
- 今日、未来和过期任务展示
- 日历、四象限和统计页面
- 个人资料、昵称与浅色/深色主题
- Supabase RLS 用户数据隔离

## 技术栈

- Kotlin
- Jetpack Compose / Material 3
- Compose Navigation
- Ktor Client
- Kotlinx Serialization
- Supabase Auth / PostgREST

## 环境配置

在仓库根目录创建 `.env`：

```properties
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_PUBLISHABLE_KEY=your-publishable-key
```

构建时会将这两个值写入 Android `BuildConfig`。缺少配置时项目仍可编译，但云端功能不可用。

## 常用命令

```powershell
# 运行全部单元测试
.\gradlew.bat :app:testDebugUnitTest

# 构建 Debug APK
.\gradlew.bat :app:assembleDebug

# 构建 Release APK
.\gradlew.bat :app:assembleRelease
```

Debug APK 输出位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 目录结构

- `app/src/main/java/com/schedule/app/domain/`：领域模型与业务规则
- `app/src/main/java/com/schedule/app/data/`：Supabase 仓储、认证和远程 DTO
- `app/src/main/java/com/schedule/app/ui/`：Compose 页面、导航和主题
- `app/src/test/java/com/schedule/app/`：单元测试
- `supabase/`：数据库迁移、RLS 与邮件模板
- `docs/`：产品、数据模型和技术文档

## 文档入口

1. [PRD](docs/PRD.md)
2. [FSD](docs/FSD.md)
3. [信息架构](docs/IA.md)
4. [数据模型](docs/DATA_MODEL.md)
5. [技术架构](docs/TECH_ARCHITECTURE.md)
