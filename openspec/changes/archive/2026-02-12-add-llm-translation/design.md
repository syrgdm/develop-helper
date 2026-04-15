## Context

- 现有插件缺少统一的大模型调用与翻译/注释/命名功能；需要在 IDE 内提供非流式、单次会话的大模型能力，并确保可配置、可感知、可回退。
- 目标 IDE 2024.3，JDK 21，Gradle 8.8；依赖 com.intellij.java，必须遵循 IDE 代理/证书和 Write Command 等平台规范。
- 输入来源包括编辑器选区、类/方法 PSI 位置；输出涉及通知、状态栏、文本写入、快捷键绑定和 Settings 持久化。

## Goals / Non-Goals

**Goals:**
- 提供统一大模型调用抽象（非流式、超时/错误处理、状态栏+通知、单请求互斥、后台任务）。
- 完成 Settings 全局配置页：大模型连接、超时/长度限制、翻译/注释/命名模板与映射词库、截断与强制目标语言开关。
- 实现翻译右键动作与“翻译并替换”，含自动/强制目标语言、映射注入、截断提示、Undo 支持。
- 实现 Ctrl+\ 动作：类/方法 JavaDoc 生成（本地格式化器）、命名生成（多格式弹窗、修正规则、截断）。
- 输入清洗与长度校验统一化，文本清洗白名单与压缩策略落地。

**Non-Goals:**
- 不做多轮对话与上下文累积；不做模型列表自动发现；不做流式输出或 ToolWindow；不实现图片/多模态处理。

## Decisions

- **调用封装**：实现 `LlModelClient`（OpenAI ChatCompletions 兼容）+ `LlModelExecutor` 门面，使用 HttpConfigurable 继承 IDE 代理与证书；每次请求新 messages；超时取设置值（1~60s）；无重试。
- **并发控制**：通过 `AtomicBoolean inFlight` 或单线程任务队列保证同类动作同时仅一个请求；新请求直接忽略并状态栏提示。
- **后台任务与 UI 反馈**：使用 `ProgressManager.run()` 启动后台任务，展示可取消进度；统一 `StatusBarHandler` + `NotificationHelper` 输出模型名和摘要文案；通知无按钮自动消失。
- **Settings 架构**：单全局 `State` + 按配置块拆分 UI（大模型/翻译/注释/命名）；API Key 使用 Password Safe；其他字段 PersistentStateComponent。数值字段校验：超时 1~60，输入长度 1024~20000，翻译截断 512~16384。所有新增配置均在既有配置结构上追加，不破坏默认值与原有配置读取。
- **语言选型**：配置管理统一采用 Kotlin（与现有 Kotlin UI/模块一致，开发效率优先；性能差异可忽略），避免 Java/Kotlin 混用增加维护成本。
- **多配置与测速**：大模型连接改为 JSON 数组（含 name/apiUrl/apiKey/model），允许通过 enabled 控制是否参与测速与调用；启动自动测速一次，设置页提供手动测速按钮；以最近 3 次平均耗时选择最快配置，失败按速度排序回退。
- **UI 细节**：配置页文本域仅在获得焦点时响应滚轮滚动；未聚焦时滚轮应滚动整个设置页。
- **文本清洗与长度校验**：公共工具 `TextSanitizer`：保留字母数字空格和 @ . / : - + # ? =，其余置空并压缩空格，去零宽；调用前检查长度上限，不截断直接拒绝；结果按场景截断（翻译用配置，命名 2048，注释 4000）。
- **语言判定**：简单字符占比：CJK>20% 视为中文，ASCII>50% 视为英文，否则“不确定”；若设置“强制目标语言”则跳过判定。
- **Prompt 组装**：模板字符串 + 占位符注入（DOMAIN/TARGET_LANG/MAPPING/TEXT 等）；映射词库格式化为有序列表，空映射输出固定短语；注释/命名 prompt 复用默认模板，内部占位由系统注入。
- **翻译动作**：在 EditorPopupMenu anchor first 注册两个 Action；只在 selection 非空显示；翻译动作只显示结果通知，翻译并替换写入 selection（Write Command 包裹，支持 Undo）。
- **命名生成交互**：模型仅出“基础词组”；本地生成 camelCase/snake_case/SNAKE_CASE/space lower/SPACE UPPER；JBPopup 让用户选择，超时/关闭默认 camelCase；非法字符/关键字修正、首字母非字母前缀 gen。
- **JavaDoc 生成**：光标 PSI 严格在类/方法名才触发；已有 JavaDoc 先删后插；模型输出结构行经 `JavadocBuilder` 统一格式化（行宽 100-120），缺失字段或格式异常回退本地模板并提示；作者字段按 USER→system user→设置。
- **快捷键覆盖**：启动时移除原 Ctrl+\ 绑定并注册动作；失败弹标准通知提示手动绑定。
- **默认值与校验**：Settings 预置 API URL=https://api-inference.modelscope.cn/v1、Model=moonshotai/Kimi-K2.5、超时=10s、输入长度上限=4000、翻译截断=4096、领域=PKI、目标语言=中文，强制目标语言默认关；API URL 校验 http/https，Model/Key 缺失阻止调用；配置页提供“获取模型连接”链接跳转 ModelScope。
- **方法列表与写入安全**：类注释上下文的 public 方法签名最多 50 条，超出截断提示；所有编辑器写入（替换、注释）包裹 Write Command。
- **错误文案映射**：401/403 提示检查 Key/权限；429 提示限流；超时提示检查代理/网络；解析异常提示响应异常，均不重试。

## Risks / Trade-offs

- [外部接口稳定性] ModelScope/OpenAI 兼容接口变化 → 通过配置可切换 URL/Model，错误提示明确；无重试可能导致偶发失败，需要文案说明。
- [性能与配额] 无流式且单请求互斥，频繁触发可能等待 → 明确状态栏提示、拒绝并发。
- [文本清洗偏保守] 去除部分符号可能影响语义 → 白名单覆盖常见符号并在 Prompt 提示保留关键串。
- [快捷键覆盖风险] 某些 Keymap 只读无法覆盖 → 已有失败通知与手动指引。
- [长度截断后可读性] 截断提示但未分块，长文本需用户自行缩短 → 文案提示清晰并允许配置上限。
