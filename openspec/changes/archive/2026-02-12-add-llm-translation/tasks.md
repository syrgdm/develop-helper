## 1. 设置与基础设施

- [x] 1.1 创建/更新持久化 State 与 Settings UI：大模型配置、翻译配置、注释配置、命名配置，含校验（超时 1~60、输入长度 1024~20000、截断 512~16384）、API Key Password Safe 存取。
- [x] 1.2 实现 TextSanitizer 与长度校验工具：白名单清洗、零宽去除、长度拒绝提示，统一供翻译/注释/命名使用。
- [x] 1.3 构建 LLM 调用封装：HttpConfigurable 代理/证书复用、OpenAI ChatCompletions 请求体、超时设置、错误分类与文案映射。
- [x] 1.4 实现状态栏与通知辅助类：调用中/成功/失败文案（含模型名），气泡通知样式，统一入口。
- [x] 1.5 并发守卫与后台任务模板：ProgressManager.run() 包裹，AtomicBoolean in-flight 控制单请求，忽略并提示重复触发。
- [x] 1.6 设置默认值与链接：API URL 默认 https://api-inference.modelscope.cn/v1、Model 默认 moonshotai/Kimi-K2.5、超时默认 10s、输入长度默认 4000、翻译截断默认 4096、领域默认 PKI、目标语言默认中文；标题右侧“获取模型连接”跳转 ModelScope；API URL http/https 校验、Model/Key 缺失阻止调用。
- [x] 1.7 配置管理一致性：新增配置在既有配置结构上追加；配置管理统一采用 Kotlin，避免 Java/Kotlin 混用。

## 2. 翻译功能

- [x] 2.1 语言判定与目标语言决策：CJK/ASCII 占比算法，强制目标语言开关分支。
- [x] 2.2 映射词库格式化：key=value 列表转序号文本，空映射输出默认短语。
- [x] 2.3 Prompt 组装：填充 DOMAIN/TARGET_LANG/MAPPING/TEXT，占位符注入与模板读取。
- [x] 2.4 EditorPopupMenu 动作注册：absolute-first 插入“翻译/翻译并替换”，仅 selection 非空可见。
- [x] 2.5 翻译动作实现：调用前清洗与长度校验；结果截断；状态栏+通知；纯查看模式。
- [x] 2.6 翻译并替换实现：Write Command 替换 selection，支持 Undo，截断提示。

## 3. Ctrl+\ 注释与命名

- [x] 3.1 快捷键覆盖与失败提示：移除原 Ctrl+\\ 绑定，失败时弹通知。
- [x] 3.2 PSI 位置判定：selection 分支、类名/方法名 nameIdentifier 判定、兜底提示。
- [x] 3.3 命名生成调用：模型返回基础词组；长度截断 2048；非法字符过滤、关键字/首字符修正；状态栏提示。
- [x] 3.4 命名格式派生与弹窗：camelCase 默认，snake_case/SNAKE_CASE/space lower/SPACE UPPER 选项，JBPopup，关闭/超时自动套用默认。
- [x] 3.5 类/方法注释生成调用：收集类 public 方法签名（最长 50），方法签名含 throws；调用模型获得结构化行；缺失则回退本地模板。
- [x] 3.6 JavadocBuilder：将结构化行转标准 JavaDoc，行宽 100~120，覆盖旧注释；异常回退并提示。
- [x] 3.7 编辑器写入安全：翻译替换、命名替换、注释插入均在 Write Command 中执行；光标非 nameIdentifier 或选区为空时给出无法处理提示。

## 4. 错误处理与可观测性

- [x] 4.1 统一错误分类与文案：401/403、429、超时、解析错误、配置缺失，按规范输出状态栏+通知摘要。
- [x] 4.2 长度/并发/截断提示：选区超长拒绝；命名/翻译/注释截断提示；已有调用忽略提示。

## 5. 测试与验收

- [x] 5.1 手动/自动测试用例覆盖：Settings 校验与持久化、代理生效、菜单可见性、Undo、快捷键覆盖、命名弹窗默认、截断与错误提示。
- [x] 5.2 文档/演示：更新 README/使用说明（若有），说明新设置项、快捷键行为与限制。
