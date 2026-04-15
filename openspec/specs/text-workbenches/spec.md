## ADDED Requirements

### Requirement: Bidirectional encoding conversion workbench
插件 MUST 提供编码转换工作台，支持左右双向转换，并允许分别选择输入编码和输出编码。

#### Scenario: Convert from left to right
- **WHEN** 用户在左侧输入文本并选择输入编码与输出编码
- **THEN** 点击向右按钮后右侧显示转换结果

#### Scenario: Convert from right to left
- **WHEN** 用户在右侧输入文本并选择输入编码与输出编码
- **THEN** 点击向左按钮后左侧显示转换结果

### Requirement: Encoding workbench history and UI locking
编码转换工作台 MUST 在转换过程中锁定相关 UI，转换成功后记录历史，并支持从历史记录恢复输入输出状态。

#### Scenario: Lock UI during conversion
- **WHEN** 用户触发编码转换
- **THEN** 文本框、编码下拉框和转换按钮在转换期间被禁用
- **AND** 转换结束后恢复可用

#### Scenario: Restore from history
- **WHEN** 用户打开历史记录并选择一条记录
- **THEN** 工作台恢复该条记录对应的输入文本、输出文本和编码选择

### Requirement: Encoding workbench text utilities
编码转换工作台 MUST 为输入输出区域提供复制、清空、自动换行和内容格式化等文本辅助能力。

#### Scenario: Auto wrap text by configured length
- **WHEN** 用户在文本区域执行自动换行
- **THEN** 文本按配置的换行长度重新分行
- **AND** 不因重复执行而不断叠加空行

### Requirement: SQL text workbench availability
插件 MUST 提供 SQL 工作台，并在文本工具分组中作为独立标签展示。

#### Scenario: SQL workbench tab exists
- **WHEN** SQL 功能被启用且用户打开工具窗口
- **THEN** “SQL工具”标签出现在“文本工具”分组内

### Requirement: Shared workbench layout for text tools
文本相关工作台 SHOULD 复用统一工作台布局，包括功能区、输入输出区、分割面板、行号和右上角操作区，以保持交互一致性。

#### Scenario: Consistent text workbench layout
- **WHEN** 用户在文本工具模块之间切换
- **THEN** 各工作台在布局结构和常用操作区上保持一致
