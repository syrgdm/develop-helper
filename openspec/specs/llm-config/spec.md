## Purpose
定义大模型全局配置与持久化的主规格。

## Requirements

### Requirement: Global LLM settings UI and persistence
Settings 页面 SHALL 以中文呈现大模型配置（模型配置 JSON 数组、超时时间、输入长度上限、翻译/注释/命名模板与映射词库、截断长度、强制目标语言开关），并使用 PersistentStateComponent 持久化字段。模型配置 JSON 数组中的每项包含 name/apiUrl/apiKey/model/enabled。

#### Scenario: Save and reload settings
- **WHEN** 用户填写有效字段并点击保存后重启 IDE
- **THEN** 所有非 Key 字段保持原值，API Key 仍可用于调用但不以明文显示。

### Requirement: Connection and limits validation
超时时间字段 MUST 仅接受 1~60 的整数；输入长度上限 MUST 仅接受 1024~20000 的整数；翻译截断长度 MUST 仅接受 512~16384 的整数，非法输入 SHALL 阻止保存并给出校验提示。模型配置 JSON 需为非空数组，且每项 apiUrl 必须为 http/https，model 不可为空。

#### Scenario: Invalid timeout rejected
- **WHEN** 用户输入超时时间 0 或 61
- **THEN** 配置保存被拒绝并显示校验错误信息。

### Requirement: Translation configuration fields
翻译配置 SHALL 包含领域、目标语言下拉（中文/英文，默认中文）、“强制使用设置目标语言”复选框（默认关闭）、中文→英文输出格式选项（保持原文/空格/下划线/中划线/camelCase/PascalCase，仅在目标语言为英文时生效；仅“翻译并替换”时应用该格式；仅“翻译”时固定为空格分隔）、翻译 Prompt 模板（可含占位符 {{DOMAIN}} 与 {{TARGET_LANG}}，系统内部注入 {{MAPPING}}/{{TEXT}}）、映射词库文本域（key=value 每行，支持 # 注释与空行忽略），以及翻译结果截断长度字段。

#### Scenario: Mapping formatting preserved
- **WHEN** 用户输入多行 key=value 及 # 注释并保存
- **THEN** 重新打开设置时文本保持原格式，空行与注释被保留但调用时会被正确忽略。

### Requirement: Default prompt content and placeholders
默认翻译/注释/命名模板 MUST 包含“如遇邮箱、URL、路径、版本号等带符号串请完整保留其符号”提示，并保留占位符：翻译模板包含 {{DOMAIN}}/{{TARGET_LANG}}（系统注入 {{MAPPING}}/{{TEXT}}）；类注释模板包含 {{CLASS_NAME}} 与 {{PUBLIC_METHODS}}；方法注释模板包含 {{METHOD_SIGNATURE}}；命名模板包含 {{TEXT}}。用户可编辑模板但占位符须继续可替换。

#### Scenario: Placeholder retained
- **WHEN** 用户恢复默认模板或首次安装
- **THEN** 模板文本内含上述提示语且占位符完整，可被系统注入对应值；删除必需占位符时保存应提示或阻止调用失败。

### Requirement: Author sourcing for annotations
代码注释配置 MUST 提供可选作者字段；生成注释时作者来源顺序 SHALL 为 设置页自定义 → FileTemplate USER → system property user.name；三者皆空则不输出 @author。

#### Scenario: Author fallback order
- **WHEN** 设置页作者已配置
- **THEN** 生成的注释使用设置页作者；若设置页为空且 FileTemplate USER 存在，则使用 USER；若两者皆空且 system user.name 存在，则使用 system user.name。

### Requirement: Defaults, required fields, and model link
Settings MUST 预置默认值：模型配置 JSON 数组包含默认项（apiUrl=https://api-inference.modelscope.cn/v1、model=moonshotai/Kimi-K2.5、enabled=true），超时时间默认 10 秒，输入长度上限默认 4000；翻译截断长度默认 4096；领域默认 PKI，目标语言默认中文，强制目标语言开关默认关闭。配置页标题旁 SHALL 提供“获取模型连接”链接，跳转 https://modelscope.cn/models/moonshotai/Kimi-K2.5。调用前若 API Key 缺失 SHALL 阻止并提示。

#### Scenario: Defaults and validation
- **WHEN** 首次打开设置页
- **THEN** 字段显示上述默认值且链接可打开模型页面；保存时若 API URL 为空或非 http/https、或 Model 为空、或缺少 API Key 触发调用，系统给出校验/错误提示并阻止调用。

### Requirement: Configuration compatibility and language choice
新增配置 SHALL 在既有配置结构与持久化格式基础上追加，避免破坏旧配置与默认行为。配置管理与设置页实现 MUST 统一使用 Kotlin，以减少 Java/Kotlin 混用的维护成本；性能差异可忽略。

### Requirement: Speed test and selection
设置页 SHALL 提供“重新测速”按钮；IDE 启动时 SHALL 自动测速一次。测速使用固定请求文本“hello”，每个配置保留最近 3 次耗时平均值，按平均耗时选择最快配置。enabled=false 的配置不参与测速与调用；调用失败时 SHALL 按速度排序回退到下一配置。

#### Scenario: Manual speed test
- **WHEN** 用户点击“测速”
- **THEN** 进行一次测速流程，并更新最快配置选择。

### Requirement: Scroll behavior
配置页文本域在未获得焦点时，滚轮 SHALL 滚动设置页本身；仅当文本域获得焦点后，滚轮才滚动文本域内容。

#### Scenario: Backward-compatible config extension
- **WHEN** 用户从旧版本升级并首次打开设置页
- **THEN** 既有配置字段保持原值且新增字段使用默认值，不发生读取失败或重置原配置。
