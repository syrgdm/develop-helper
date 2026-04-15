# Develop Helper 项目上下文

## 项目定位

这是一个 IntelliJ IDEA 插件项目，项目名为 `Develop Helper`。

当前仓库已经不是只有“文本转换”的演示工程，实际代码中已经包含并正在使用的能力主要有：

- 文本编码转换与命名风格转换
- SQL 工作台与 MyBatis 日志处理
- 证书解析与 ASN.1 解析工作台
- 密码算法相关工作台
- 基于大模型的翻译、Javadoc 生成、命名生成
- IntelliJ 插件配置页、启动初始化与快捷键安装逻辑

项目整体是 Kotlin 为主、Java 为辅的 IntelliJ Platform 插件代码库。

## 工作基本判断

- 必须把本仓库当作 IntelliJ Platform 插件来处理，而不是普通 Kotlin/Java 应用。
- 除非任务明确要求迁移，否则不要随意改动插件 ID、Action ID、扩展注册、配置持久化 key。
- 优先做贴合当前结构的小步修改，不要无依据地进行大范围架构重写。
- 仓库内很多 Markdown 文档带有历史规划性质，代码和当前插件描述文件才是事实来源。

## 事实来源优先级

当多个信息源冲突时，按以下顺序判断：

1. 当前用户要求
2. 根目录 `AGENTS.md`
3. `src/main` 下的实际代码
4. `src/main/resources/META-INF/plugin.xml`
5. `build.gradle.kts` 与 `settings.gradle.kts`
6. `openspec/` 下的当前规范与变更
7. 历史性说明文档、总结文档、规划文档

## 仓库结构总览

### 构建与插件元数据

- `build.gradle.kts`：IntelliJ 插件构建配置，Java 21，Kotlin 1.9.24，目标 IDEA 2024.3
- `settings.gradle.kts`：项目根名称配置
- `src/main/resources/META-INF/plugin.xml`：当前生效的插件描述文件
- `META-INF/plugin.xml`：大概率是历史遗留或重复描述；除非任务证明另有用途，否则优先以 `src/main/resources` 下的版本为准

### 主要运行时代码

- `src/main/kotlin/com/example/develophelper/core/config`：配置持久化与设置页
- `src/main/kotlin/com/example/develophelper/core/ui`：工具窗口装配
- `src/main/kotlin/com/example/develophelper/core/llm`：大模型客户端、Prompt、执行器、限速与映射工具
- `src/main/kotlin/com/example/develophelper/core/util`：快捷键安装、命名转换、编码、证书工具、UI 反馈等通用能力
- `src/main/kotlin/com/example/develophelper/actions`：命名转换、翻译、LLM 快捷动作等 IntelliJ Action
- `src/main/kotlin/com/example/develophelper/modules/text`：文本类工作台
- `src/main/kotlin/com/example/develophelper/modules/crypto`：证书、ASN.1、密码相关工作台
- `src/main/kotlin/com/example/develophelper/modules/mybatis`：MyBatis SQL 日志工具
- `src/main/java/com/example/develophelper`：仍在使用的 Java 版遗留动作与工具类

### 测试与临时文件

- `src/test/`：目前更偏样例、草稿与临时测试，不是成熟的自动化测试体系
- 根目录 `TestCertificateParse.kt`、`TestCertificateFix.kt`、`TestSm2Cert.kt`、`TestSm2Certificate.kt`：更接近探索性验证文件，除非任务要求正式化，否则不要默认把它们当稳定测试基线

### 规范与规划资料

- `openspec/specs/`：当前规范基线
- `openspec/changes/`：进行中与归档的变更提案
- `skills/`：项目根下的自定义技能统一来源目录；当前仓库自定义 skill 默认放在这里，例如 `skills/code-commit/`
- 根目录各类 Markdown，例如 `项目指南针.md`、`需求规格说明书与设计文档.md`、`开发进度记录.md`、`插件运行指南.md`：可作为背景资料，但部分内容是规划态或已过时
- `初始化加载/`：更早期的启动资料与规范快照

## 技能目录约定

- 项目根 `skills/` 是本仓库自定义 skill 的统一维护位置，路径约定为 `skills/<skill-name>/`。
- 当前仓库自定义代码提交 skill 的统一来源路径为 `skills/code-commit/`。
- `skills/README.md` 用于说明目录约定和当前自定义 skill 列表。
- 若任务涉及自定义 skill，先检查 `skills/` 下是否已有对应目录，再决定是否需要为目标 agent 生成临时镜像或同步副本。
- 对支持项目本地技能自动发现的 agent，优先让其直接读取 `skills/`。
- `.codex/`、`.amazonq/` 等 agent 专用目录不作为仓库内自定义 skill 的长期存放位置；如需适配，应按需生成，不默认提交到仓库。
- 如无特殊说明，修改自定义 skill 时只维护 `skills/` 下的统一来源，不同步提交 agent 专用目录。

## 当前功能现状

基于代码和当前插件描述文件，可以确认已经实现或至少部分实现的模块包括：

- 编码转换工作台
- SQL 工作台
- MyBatis 日志处理工具
- 证书解析工作台
- ASN.1 解析工作台
- 密码算法工作台
- 命名风格转换 Action
- 大模型翻译 Action
- 用于 Javadoc 或命名生成的 LLM 快捷动作
- 配置页与和 LLM 相关的启动初始化逻辑

不要因为旧文档里写了某个 Roadmap 功能，就默认认为它已经实现；必须先核对实际代码。

## 构建与运行规则

- 推荐环境：
  - JDK `21.0.9`
  - Gradle `8.8`
- 结合当前仓库文档，本地 `gradle wrapper` 在这个环境下可能并不稳定。
- 需要真实构建时，优先使用仓库文档中指定的外部 Gradle 路径：

```powershell
$env:JAVA_HOME='D:\koal\workspace\env\jdk\jdk-21.0.9'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
& 'D:\koal\workspace\env\gradle\gradle-8.8-bin\gradle-8.8\bin\gradle.bat' compileKotlin compileJava
& 'D:\koal\workspace\env\gradle\gradle-8.8-bin\gradle-8.8\bin\gradle.bat' runIde
& 'D:\koal\workspace\env\gradle\gradle-8.8-bin\gradle-8.8\bin\gradle.bat' buildPlugin
```

- 如果任务涉及插件注册、配置持久化、Action 绑定、证书解析、大模型调用等关键链路，条件允许时至少做一次编译级验证。

## 本仓库编码与修改约束

- 除非任务明确要求，不要随意调整包结构。
- 新增插件逻辑优先使用 Kotlin，除非周边代码本身就是 Java。
- 保持 IntelliJ Platform 现有写法与仓库风格一致。
- 改动前先检查 `plugin.xml` 中的 Action ID、Configurable ID、通知组 ID、ToolWindow ID，不要无意破坏注册关系。
- 涉及 `ConfigManager` 时要把配置兼容性当成高风险项处理，因为它直接影响 IDE 持久化数据。
- 涉及 LLM 功能时，除非任务明确要求，不要随意改变 Prompt 模板行为、截断策略、映射词库语义。
- 涉及证书解析时，优先沿用仓库现有的 Bouncy Castle 路径，不要平行引入第二套解析栈。

## 文档处理原则

- 如果任务修改了真实行为，只在必要时更新最接近当前事实的文档。
- 不要默认同步所有历史 Markdown 文档，除非用户明确要求“全面整理文档”。
- 对外总结项目时，要明确区分：
  - 已实现代码
  - 当前 OpenSpec 规范
  - 历史规划和愿景文档

## 任务处理建议

- 如果用户明确提到 proposal、design、tasks、validate、archive、sync，优先使用对应的 `openspec-*` 技能。
- 修 Bug 或做功能时，先看代码，不要直接相信老文档描述。
- 做 review 时，优先关注 IntelliJ 注册关系、配置持久化、线程/UI 生命周期、启动初始化的回归风险。
- 遇到构建失败，先检查 JDK 路径、Gradle 路径、`plugin.xml` 一致性、IntelliJ 插件版本兼容性，再决定是否深改代码。

## 高风险区域

- `plugin.xml` 中的 Action 和扩展声明
- 配置结构与持久化 key
- 启动 Activity 与快捷键安装逻辑
- LLM 请求执行、超时处理、文本截断
- 证书解析与 ASN.1 展示逻辑
- 重名或重复文件，例如多个 `LineNumberPanel.kt`，以及重复的 `plugin.xml`

## 快速入口文件

- `src/main/resources/META-INF/plugin.xml`
- `build.gradle.kts`
- `src/main/kotlin/com/example/develophelper/core/ui/DevelopHelperToolWindowFactory.kt`
- `src/main/kotlin/com/example/develophelper/core/config/ConfigManager.kt`
- `src/main/kotlin/com/example/develophelper/core/config/DevelopHelperConfigurable.kt`
- `src/main/kotlin/com/example/develophelper/actions/TranslateActions.kt`
- `src/main/kotlin/com/example/develophelper/actions/LlmShortcutAction.kt`
- `src/main/kotlin/com/example/develophelper/core/llm/LlmExecutor.kt`
- `src/main/kotlin/com/example/develophelper/modules/crypto/certificate/CertificateParseWorkbench.kt`
- `src/main/kotlin/com/example/develophelper/modules/crypto/asn1/Asn1Parser.kt`

## 对后续代理的期望行为

- 从实际代码和当前构建元数据开始工作。
- 把历史规划文档当背景，不当事实。
- 向用户汇报时，只陈述当前仓库里已经存在或已验证的信息。
- 在声称某功能已实现前，先核对代码。
- 修改代码时，遵守全局注释覆盖率与注释密度约束。
