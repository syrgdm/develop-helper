## Purpose
定义大模型调用框架的统一行为、并发与错误处理规范。

## Requirements

### Requirement: Single-shot non-stream LLM invocation
系统 SHALL 通过 OpenAI 兼容 chat/completions 接口以非流式方式发起调用，messages 每次重新构造且不复用上下文；model、base URL 从设置读取，无重试。

#### Scenario: Request payload per call
- **WHEN** 触发任一大模型功能
- **THEN** 请求体包含单独的 messages 数组与设置中的 model/base URL，未包含历史对话或流式参数。

### Requirement: IDE proxy and certificate compliance
系统 MUST 复用 HttpConfigurable 读取 IDE 代理与证书配置；调用不提供独立代理 UI。

#### Scenario: Follows IDE proxy
- **WHEN** 用户在 IDE 设置代理后发起翻译
- **THEN** 请求通过该代理发送且 TLS 证书信任链与 IDE 保持一致。

### Requirement: Concurrency guard
任一动作在同一时间仅允许一个进行中的请求；若已有请求 in-flight，新的触发 SHALL 被忽略并通过状态栏提示“已有调用进行中，已忽略本次请求”。

#### Scenario: Second trigger ignored
- **WHEN** 用户连续两次触发翻译且第一次尚未完成
- **THEN** 第二次请求不被发送，状态栏提示被忽略。

### Requirement: Input sanitization and length checks
调用前 SHALL 进行文本清洗：保留字母/数字/空格及 @ . / : - + # ? =，其他符号替换为空格并压缩连续空格，移除零宽字符；同时校验选区长度不超过设置上限（1024~20000，默认 4000），超出 SHALL 直接拒绝调用并通知“选区过长，请缩小范围”。

#### Scenario: Over-limit selection rejected
- **WHEN** 选中文本长度超过当前上限
- **THEN** 调用未发送，状态栏与通知给出拒绝提示。

### Requirement: Result truncation policy
系统 SHALL 按场景截断结果：翻译使用“翻译截断长度”配置（默认 4096，512~16384）；命名超过 2048 字符截断并附 “(已截断)” 提示；注释生成超过安全上限（约 4000）截断并提示。

#### Scenario: Naming truncated
- **WHEN** 模型返回命名结果长度 3000 字符
- **THEN** 系统截断为 2048 字符并在状态栏提示已截断。

### Requirement: Unified progress and feedback
所有调用 MUST 使用 ProgressManager.run() 启动后台任务，显示可取消进度（用户点击取消不终止请求，只关闭进度界面）；状态栏显示“正在调用/调用完成/调用失败：<model>”；通知采用 IDE 气泡，成功绿色、失败黄色，摘要不含敏感信息且无交互按钮。

#### Scenario: Timeout feedback
- **WHEN** 调用因超时失败
- **THEN** 状态栏显示“调用失败：<model> - 网络超时...”，并弹出黄色通知摘要后自动消失。

### Requirement: Error categorization and messages
系统 SHALL 按错误类型输出固定文案：401/403 → “调用失败：<model> - 检查 API KEY 是否正确 / 是否已开通权限”；429 → “调用失败：<model> - 触发限流，请稍后重试”；超时 → “调用失败：<model> - 网络超时，可检查代理 / 网络环境 / URL”；解析或 content 为空 → “调用失败：<model> - 响应异常”。所有失败不重试，直接提示。

#### Scenario: Rate limit message
- **WHEN** 服务端返回 429
- **THEN** 通知与状态栏显示限流文案且请求不再重试。

### Requirement: Configuration source consistency
调用框架 MUST 统一从 Kotlin 配置管理读取配置（API URL/Key/Model/超时/长度等），不得另建独立配置源；新增配置在既有配置结构上追加并保持向后兼容。

#### Scenario: Single source of truth
- **WHEN** 配置在 Settings 中被更新
- **THEN** 调用框架读取到最新配置且未引入额外配置存储或迁移步骤。
