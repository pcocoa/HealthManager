# HealthManager（健康管家）— Android 原生项目

一个全新设计的健康管理类 Android App，使用 **Kotlin + Jetpack Compose** 构建。
UI 风格参考了"浅灰背景 + 蓝色主色调、卡片式列表、底部四个导航（病历 / 指标 / 自诊 / 我）"的设计语言，
所有页面结构、组件、数据、文案均为重新设计，不包含原截图中任何公司名称、商标或受版权内容。

## 功能模块

- **病历**：病历记录列表，按日期展示医院与化验摘要（卡片式）
  - 点击任意病历卡片进入**详情页**，查看完整化验指标、支持删除
  - 右上角 `+` 进入**新增病历**表单，可动态添加多条化验指标
- **指标**：体检指标趋势图（自绘折线图 + 参考范围区间 + 历史数据表），支持切换多个指标标签
  - 点击"记录新数值"可为已有指标追加一条数据，或创建全新的自定义指标
- **自诊**：智能诊断 / 化验单解读 / 疾病百科 三个功能入口
- **我**：个人信息、缓存清理、版本信息、协议与账号设置等

所有病历与指标数据均通过 **Jetpack DataStore** 持久化在本机，关闭 App 重新打开后数据依然保留；首次启动会自动写入一组示例数据。

## 技术栈

- Kotlin
- Jetpack Compose + Material3
- Navigation Compose（底部导航 + 页面路由）
- 最低支持 Android 7.0（minSdk 24），目标 Android 14（targetSdk 34）
- Jetpack DataStore（Preferences）+ kotlinx.serialization 做本地 JSON 持久化

## 如何在本地编译出 APK

### 前提条件
1. 安装 [Android Studio](https://developer.android.com/studio)（建议 2023.3 / "Iguana" 及以上版本）
2. Android Studio 会自动下载所需的 JDK 17 和 Android SDK（首次打开项目时）

### 步骤

1. 解压本项目文件夹（HealthManager）
2. 打开 Android Studio → `File` → `Open` → 选择 `HealthManager` 文件夹
3. 等待 Gradle 自动同步完成（右下角进度条，首次可能需要几分钟下载依赖）
4. 连接真机或启动模拟器
5. 点击顶部工具栏的绿色运行按钮 ▶️，即可直接安装运行

### 生成可安装的 APK 文件（不运行，仅打包）

在 Android Studio 中：
- 菜单栏 `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`
- 构建完成后点击提示里的 `locate` 链接，或在以下路径查找：
  ```
  app/build/outputs/apk/debug/app-debug.apk
  ```
- 把这个 `app-debug.apk` 传到手机上安装即可（需要在手机设置里允许"安装未知来源应用"）

也可以用命令行（需要先安装好 JDK 17 并配置好 Android SDK 环境变量 `ANDROID_HOME`）：

```bash
cd HealthManager
./gradlew assembleDebug
```

生成的 APK 同样在 `app/build/outputs/apk/debug/app-debug.apk`。

> 注：本项目未附带 `gradlew` 二进制 wrapper jar（体积限制），首次在本机用命令行构建前，
> 请在 Android Studio 中打开一次项目，IDE 会自动补全 `gradle/wrapper/gradle-wrapper.jar`，
> 之后命令行方式也能正常使用；或者直接全程用 Android Studio 的图形界面构建，无需命令行。

### 签名发布版 APK（可选，用于正式分发）

1. `Build` → `Generate Signed Bundle / APK`
2. 选择 `APK`，按提示创建或选择一个签名 keystore
3. 选择 `release` 构建类型，完成后得到可直接分发安装的签名 APK

## 项目结构

```
HealthManager/
├── app/
│   ├── build.gradle.kts          # App模块构建配置
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/healthmanager/
│       │   ├── MainActivity.kt           # 应用入口
│       │   ├── ui/HealthViewModel.kt     # 共享状态管理（病历/指标）
│       │   ├── navigation/
│       │   │   ├── Screen.kt             # 路由与底部导航定义
│       │   │   └── AppNavHost.kt         # 导航容器
│       │   ├── data/
│       │   │   ├── Models.kt             # 数据模型（病历/指标，可序列化）
│       │   │   ├── HealthRepository.kt   # DataStore 本地持久化仓库
│       │   │   └── SampleData.kt         # 首次启动的种子数据 + 自诊项
│       │   └── ui/
│       │       ├── theme/                # 配色、字体、圆角/间距token、主题
│       │       ├── components/           # 可复用组件（底部导航条）
│       │       └── screens/               # 四个主页面 + 病历详情/新增、指标新增
│       └── res/                          # 图标、字符串等资源
├── build.gradle.kts               # 项目级构建配置
└── settings.gradle.kts
```

## 后续可扩展方向

- 接入真实后端 API 或云端同步（当前为纯本地 DataStore 存储）
- 指标数据迁移到 Room 数据库，支持更复杂的查询与多端同步
- 智能诊断接入 AI 问诊接口
- 用户登录注册体系
