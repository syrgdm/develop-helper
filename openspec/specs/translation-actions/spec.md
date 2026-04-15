## Purpose
定义翻译与翻译并替换动作的行为与配置依赖。

## Requirements

### Requirement: Editor context menu placement and visibility
编辑器右键菜单 MUST 添加“翻译”“翻译并替换”两个项，anchor=first 以 absolute-first 显示在最上方；仅当存在非空 selection 时可见。

#### Scenario: Visible on selection
- **WHEN** 用户选中文本后打开右键菜单
- **THEN** “翻译/翻译并替换” 出现在菜单顶部；无选区时两项不显示。

### Requirement: Translate action behavior
“翻译”动作 SHALL 调用大模型后返回字符串结果，展示状态栏与通知，且不修改原文本。

#### Scenario: Translate no mutation
- **WHEN** 用户对选区触发“翻译”并调用成功
- **THEN** 编辑器文本保持不变，状态栏与通知提示完成。

### Requirement: Translate-and-replace behavior with undo
“翻译并替换” SHALL 将选区替换为翻译结果（Write Command 包裹以支持 Undo），并展示状态栏与通知。

#### Scenario: Replace and undo
- **WHEN** 用户执行“翻译并替换”
- **THEN** 选区被译文替换，用户立即执行 Undo 可恢复原文本。

### Requirement: Prompt assembly with domain, target language, mapping
翻译调用 MUST 使用模板注入 DOMAIN、TARGET_LANG、MAPPING、TEXT；MAPPING 为空时替换为固定文本“翻译时无优先映射关系”，非空时格式化为编号列表“翻译时请优先遵循以下映射关系：1. key = value …”。

#### Scenario: Mapping formatting
- **WHEN** 映射词库包含两条 key=value
- **THEN** 发起调用的 prompt 中 MAPPING 部分为带序号的结构化列表。

### Requirement: Language direction resolution
系统 SHALL 自动检测源语言：CJK>20% 判为中文、ASCII>50% 判为英文、其他为“不确定”；若不确定则使用设置目标语言；若“强制使用设置目标语言”开关开启则直接使用设置值。判定结果作为 TARGET_LANG 注入。

#### Scenario: Auto language detection
- **WHEN** 选中文本主要为英文且未开启强制目标语言
- **THEN** TARGET_LANG 设为中文；若开关开启则使用设置中的目标语言而非自动判定。

### Requirement: Length and truncation handling
翻译调用前 MUST 校验选区长度不超过配置上限；结果长度超过“翻译截断长度”时 SHALL 截断并通过状态栏或通知提示。

#### Scenario: Truncated translation
- **WHEN** 翻译结果超过当前截断长度
- **THEN** 结果被截断并提示用户已截断。

### Requirement: Over-limit selection rejection message
当选区长度超过设置的输入上限（默认 4000，1024~20000）时，动作 SHALL 直接拒绝调用，并在状态栏及通知摘要提示“选区过长，请缩小范围”，不做自动截断或分块。

#### Scenario: Selection too long
- **WHEN** 用户选区长度 8000 且当前上限 4000
- **THEN** 调用未发送，收到“选区过长，请缩小范围”提示。

### Requirement: Unified configuration source
翻译动作 MUST 统一使用 Kotlin 配置管理中的现有配置结构读取字段（目标语言、强制开关、截断长度、输入上限等）；新增配置在原有结构上追加，保证旧配置兼容。

#### Scenario: Config read consistency
- **WHEN** 用户在设置页调整翻译配置并保存
- **THEN** 翻译动作读取到更新值且未出现字段丢失或回退到默认值的异常。
