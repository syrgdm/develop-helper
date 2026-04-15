## Purpose
定义 Ctrl+\ 注释与命名动作的触发规则、格式化与写入安全。

## Requirements

### Requirement: Ctrl+\ binding and fallback notification
插件启动时 SHALL 移除原 Ctrl+\ 绑定并绑定到本插件动作；若覆盖失败（如 Keymap 只读），系统 MUST 弹出标准通知“Ctrl+\ 自动绑定失败，请前往 Settings → Keymap 手动绑定插件动作”。

#### Scenario: Binding fails
- **WHEN** 当前 Keymap 不可写导致绑定失败
- **THEN** 弹出提示通知且不影响 IDE 其他快捷键。

### Requirement: Action routing priority
Ctrl+\ 行为 SHALL 遵循优先级：
1) 有 selection → 命名生成（若选中文本是类名→生成类名并替换；方法名→生成方法名；否则变量名）；
2) 无 selection 且光标在 PsiClass nameIdentifier → 生成类 JavaDoc；
3) 无 selection 且光标在 PsiMethod nameIdentifier → 生成方法 JavaDoc；
4) 其他情况提示“未识别到可处理位置 / 请选择文本或将光标放在类 / 方法名上”。

#### Scenario: Caret on method name
- **WHEN** 光标位于 PsiMethod.getNameIdentifier()
- **THEN** 生成方法 JavaDoc 并覆盖插入；若已有注释先删除再插入。

### Requirement: Naming generation output and formatting options
命名生成时模型 ONLY 返回基础词组文本；本地 MUST 生成 camelCase（默认）、snake_case、SNAKE_CASE、space lower、SPACE UPPER 五种候选，使用 JBPopup 供用户选择；关闭/超时未选择时自动应用默认 camelCase。替换仅作用于 selection，不进行 Rename Refactor。

#### Scenario: Popup default apply
- **WHEN** 用户关闭候选弹窗未选择
- **THEN** 系统自动采用 camelCase 结果写入选区。

### Requirement: Naming sanitization and keyword handling
命名结果 MUST 过滤非 [A-Za-z0-9] 字符；首字符非字母或命中 Java 关键字时自动前缀“gen”；空结果视为失败并提示；命名超过 2048 字符截断并提示“(已截断)”且状态栏说明。

#### Scenario: Keyword corrected
- **WHEN** 模型返回关键字“class”
- **THEN** 插入文本为“genClass”，并在状态栏轻提示已自动规范化命名。

### Requirement: JavaDoc generation structure and formatting
类/方法注释生成 MUST 仅接受模型输出的结构化行（SUMMARY/PARAM/RETURN/THROWS，无 /** */）；通过本地 JavadocBuilder 生成标准 JavaDoc（行宽 100~120，带前缀）；已有注释先删除再插入。若模型输出缺失或格式异常，则回退本地模板并提示“注释格式异常，已使用本地格式化”。

#### Scenario: Malformed model output
- **WHEN** 模型返回缺少 SUMMARY 的内容
- **THEN** 系统放弃该输出，改用本地模板生成 JavaDoc 并弹出提示文案。

### Requirement: Annotation prompt context
类注释调用 MUST 注入类名与 public 方法签名列表（仅包含返回类型/方法名/参数/throws，遵循 50 条上限规则）；方法注释调用 MUST 注入完整方法签名（含返回值、参数、throws）。所有注释 prompt MUST 带有“如遇邮箱、URL、路径、版本号等带符号串请完整保留其符号”提示语。

#### Scenario: Method context completeness
- **WHEN** 在方法名上触发注释生成
- **THEN** 传给模型的上下文包含该方法的返回类型、名称、参数及 throws 信息，并附带保留符号的提示语。

### Requirement: PSI precision and write safety
动作触发 MUST 仅在 PSI nameIdentifier 命中类/方法名或选区对应类/方法名时生效；光标落在修饰符、括号等非标识符位置 SHALL 不触发注释生成。所有对编辑器的修改（翻译替换、命名替换、注释插入） MUST 包裹在 Write Command 中以保证可撤销。

#### Scenario: Non-identifier caret ignored
- **WHEN** 光标位于方法声明的修饰符上而非 nameIdentifier
- **THEN** Ctrl+\\ 不触发注释生成并提示无法处理当前位置。

### Requirement: Class methods context capped
为类注释收集的 public 方法签名列表 SHALL 仅包含“返回类型 方法名(参数类型 名称) throws ...”且至多 50 条，超过部分截断并通过状态栏提示“方法列表过长，已截断为前 50 项”。

#### Scenario: Long method list truncated
- **WHEN** 目标类包含 120 个 public 方法
- **THEN** 注入到模型的列表仅含前 50 项并提示已截断。

### Requirement: Shared configuration source
注释/命名动作 MUST 使用 Kotlin 配置管理的既有配置结构读取模板与限制参数（如截断长度、作者来源等）；新增配置在原有结构上追加，保持向后兼容。

#### Scenario: Template update reflected
- **WHEN** 用户在设置页更新注释/命名模板并保存
- **THEN** 下次触发动作使用新模板且旧配置字段不被重置。
