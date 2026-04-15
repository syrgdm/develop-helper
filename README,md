# Develop Helper IDEA Plugin

一个功能全面的IntelliJ IDEA开发者工具集，提供文本处理、编码转换、SQL工具等功能。

## 功能

### 1. 文本转换
- **选中文本转小写**：在编辑器中选中文本后，右键菜单中会出现"开发助手" -> "转换为小写"选项，点击后可将选中的文本转换为小写。

### 2. 编码转换工作台
- 支持多种编码格式转换：Base64、URL、HTML、Unicode、Hex等
- 实时双向转换
- 行号显示
- 自动换行功能
- 支持历史记录

### 3. SQL工具工作台
- SQL格式化
- SQL压缩

### 4. 证书解析工作台
- 支持多种证书格式解析
- 详细的证书信息展示（版本号、序列号、有效期、颁发者、主体等）
- 主体公钥信息展示
- 证书扩展项解析（主题备用名、授权信息访问、CRL分发点等）
- 支持PEM格式添加/移除
- 多种PEM头类型选择

### 5. 大模型翻译/注释/命名
- 右键菜单提供“翻译 / 翻译并替换”
- Ctrl+\ 快捷键支持 JavaDoc 生成与命名生成
- 统一配置入口（API URL/Key/Model、超时、输入长度、翻译/注释/命名模板与映射词库）
- 代理/证书与 IDE 设置一致

### 6. 配置管理
- 功能模块动态加载/卸载（无需重启IDE）
- 文本框配置（最大字符数）
- 换行配置（全局换行长度）
- 历史记录配置（最大记录条数）
- 日志配置
- 大模型配置（连接信息、模板、映射词库、截断与语言偏好）

## 项目结构

```
develop-helper/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/develophelper/
│       │       ├── actions/
│       │       │   └── TextCaseAction.java       # 文本转换动作类
│       │       └── core/
│       │           └── config/
│       │               └── ConfigManager.java     # 配置管理类（历史/兼容）
│       ├── kotlin/
│       │   └── com/example/develophelper/
│       │       ├── core/
│       │       │   ├── config/
│       │       │   │   ├── ConfigManager.kt              # 配置管理类（统一 Kotlin）
│       │       │   │   └── DevelopHelperConfigurable.kt  # 配置面板
│       │       │   ├── llm/
│       │       │   │   ├── LlmClient.kt                  # 大模型调用
│       │       │   │   ├── LlmExecutor.kt                # 调用执行与反馈
│       │       │   │   ├── LanguageDetector.kt           # 语言判定
│       │       │   │   └── PromptBuilder.kt              # Prompt 组装
│       │       │   └── ui/
│       │       │       └── DevelopHelperToolWindowFactory.kt  # 工具窗口工厂
│       │       └── modules/
│       │           ├── crypto/
│       │           │   └── certificate/
│       │           │       └── CertificateParseWorkbench.kt  # 证书解析工作台
│       │           └── text/
│       │               ├── encoding/
│       │               │   ├── EncodingWorkbench.kt       # 编码转换工作台
│       │               │   └── LineNumberPanel.kt          # 行号面板
│       │               └── sql/
│       │                   └── SqlWorkbench.kt             # SQL工具工作台
│       └── resources/META-INF/
│           └── plugin.xml                # 插件配置文件
├── build.gradle.kts               # Gradle构建脚本
├── settings.gradle.kts            # Gradle项目配置
├── README.md                      # 项目说明文档
└── 项目指南针.md                  # 项目开发指南
```

## 如何使用

### 1. 启动环境配置

- JDK: `21.0.9`
- 推荐 Gradle: `8.8`
- 仓库内 `gradle wrapper` 可能不稳定，优先使用外部 Gradle

推荐 PowerShell 环境变量：

```powershell
$env:JAVA_HOME='D:\koal\workspace\env\jdk\jdk-21.0.9'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
```

### 2. 使用IntelliJ IDEA打开项目
- 启动IntelliJ IDEA
- 选择"Open" -> 导航到项目目录 -> 点击"OK"
- IDE会自动识别这是一个Gradle项目并导入依赖

### 3. 构建插件

```powershell
& 'D:\koal\workspace\env\gradle\gradle-8.8-bin\gradle-8.8\bin\gradle.bat' buildPlugin
```

构建产物位于 `build/libs/develop-helper-1.0.jar`。

### 4. 运行和调试插件

```powershell
& 'D:\koal\workspace\env\gradle\gradle-8.8-bin\gradle-8.8\bin\gradle.bat' runIde
```

如需只做编译校验：

```powershell
& 'D:\koal\workspace\env\gradle\gradle-8.8-bin\gradle-8.8\bin\gradle.bat' compileKotlin compileJava
```

### 5. 安装插件
- 构建完成后，在 `build/libs/` 目录下找到生成的 JAR 文件
- 在IntelliJ IDEA中，选择"File" -> "Settings" -> "Plugins"
- 点击右上角的"Install Plugin from Disk..."
- 选择生成的插件文件，点击"OK"安装
- 重启IDEA后插件生效

## 开发说明

### 主要文件说明

1. **DevelopHelperConfigurable.kt**
   - 实现了插件的配置面板
   - 提供功能模块的动态加载/卸载
   - 配置变化实时生效，无需重启IDE

2. **DevelopHelperToolWindowFactory.kt**
   - 负责创建工具窗口并集成各个功能模块
   - 根据配置动态添加或移除功能模块

3. **EncodingWorkbench.kt**
   - 编码转换工作台，提供编码转换功能
   - 支持行号显示
   - 支持自动换行

4. **SqlWorkbench.kt**
   - SQL工具工作台，提供SQL格式化和压缩功能

5. **CertificateParseWorkbench.kt**
   - 证书解析工作台，提供证书解析和信息展示功能
   - 支持多种证书格式解析
   - 详细展示证书扩展项信息
   - 支持PEM格式处理

6. **ConfigManager.kt**
   - 统一配置管理类，负责配置的读取、保存和持久化
   - 新增配置在既有结构上追加，保证向后兼容

7. **plugin.xml**
   - 插件的配置文件
   - 定义了插件的基本信息（ID、名称、版本等）
   - 注册了工具窗口和配置面板

## 技术栈

- Java 21
- Kotlin
- IntelliJ Platform SDK (兼容IntelliJ IDEA 2024.3+)
- Gradle 8.8

## 注意事项

- **开发环境**：使用IntelliJ IDEA 2024.3进行开发和测试
- **支持版本**：插件支持从IntelliJ IDEA 2024.3（内部版本243.*）到2025.3.1（内部版本253.*）
- 确保您的开发环境中已安装JDK 21
- 如果遇到构建问题，优先检查 Java 环境变量和外部 Gradle 路径
- 功能模块动态加载/卸载无需重启IDE，配置变化即时生效
- 开发时使用外部 Gradle 的 `runIde` 在 2024.3 上运行，构建产物支持 2025.3.1
- 使用外部 Gradle 的 `buildPlugin` 生成插件包
- 大模型 API Key 存储在 IDE Password Safe，不会明文显示
- Ctrl+\ 可能因 Keymap 只读导致绑定失败，需在 Settings → Keymap 手动绑定
