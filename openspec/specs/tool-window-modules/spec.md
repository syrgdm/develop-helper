## ADDED Requirements

### Requirement: Configurable tool window module grouping
插件 MUST 在工具窗口中按分组展示已启用模块，至少区分“文本工具”和“密码学实验室”两个顶层内容页。

#### Scenario: Show grouped content tabs
- **WHEN** 用户打开工具窗口且启用了文本类与密码类功能
- **THEN** 工具窗口展示“文本工具”和“密码学实验室”两个内容页
- **AND** 每个内容页内部只包含对应分组下的已启用工作台标签

### Requirement: Feature enablement and ordering persistence
插件 MUST 持久化功能启用状态与显示顺序，并在重新打开设置页或 IDE 后保持一致。

#### Scenario: Preserve feature order and enabled state
- **WHEN** 用户在设置页调整功能顺序并取消部分功能勾选后点击应用
- **THEN** 配置被持久化
- **AND** 重新打开设置页或重启 IDE 后仍看到相同顺序与启用状态

### Requirement: Settings page feature tree editing
插件 MUST 在设置页提供功能树，允许用户对功能执行勾选、全选、取消全选和同层级上下移动。

#### Scenario: Reorder and toggle features in settings
- **WHEN** 用户在设置页选择某个功能节点并点击上移、下移或切换复选框
- **THEN** UI 立即反映新的顺序或启用状态
- **AND** 应用后工具窗口内容按新配置重建

### Requirement: Tool window rebuild after settings apply
设置页应用配置后 MUST 重建已打开项目中的工具窗口内容，使模块增减和顺序调整即时生效。

#### Scenario: Refresh tool window after apply
- **WHEN** 用户修改功能配置并点击应用
- **THEN** 已打开项目中的工具窗口旧内容被移除并按新配置重新创建

### Requirement: Text tool runtime limits and preferences
插件 MUST 提供文本工具相关全局偏好，包括最大字符数、换行长度、历史记录上限、空白字符清理规则、日志配置和命名风格顺序。

#### Scenario: Persist text tool preferences
- **WHEN** 用户修改文本工具偏好并点击应用
- **THEN** 配置管理器保存这些值
- **AND** 工作台后续行为读取更新后的偏好
