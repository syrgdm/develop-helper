# git-line-history Specification

## Purpose
TBD - created by archiving change git-history-tracking. Update Purpose after archive.
## Requirements
### Requirement: Editor line history entry point
插件 MUST 在编辑器右键菜单提供“变更历史”入口，并只在具备可执行前提时允许用户触发。

#### Scenario: Action is available for a tracked file
- **WHEN** 用户在 Git 仓库内打开受版本控制的文件并在编辑器中触发右键菜单
- **THEN** 菜单中显示“变更历史”入口
- **AND** 入口以当前光标所在行为目标行

#### Scenario: Action is disabled when prerequisites are missing
- **WHEN** 当前文件不在 Git 仓库中，或插件检测到 Git 能力不满足要求
- **THEN** 用户不能成功打开行历史时间轴
- **AND** 插件以弹窗提示不可用原因

### Requirement: Timeline preload and paged line history
插件 MUST 先预加载首批行历史，再在独立 Editor Tab 中按倒序展示时间轴，并支持分页加载更多记录。

#### Scenario: Open timeline after first-page preload succeeds
- **WHEN** 用户触发行历史查询且首批 10 条历史记录加载成功
- **THEN** 插件打开新的 Editor Tab 展示目标行的提交时间轴
- **AND** 时间轴默认按提交时间倒序排列

#### Scenario: Load more history entries
- **WHEN** 用户在时间轴中继续请求更多历史记录
- **THEN** 插件在后台拉取下一页记录并追加到现有时间轴列表
- **AND** 已加载条目顺序和已选中状态保持不变

#### Scenario: No history exists for the target line
- **WHEN** 后台查询结果表明当前目标行没有可展示的历史记录
- **THEN** 插件直接提示“无历史记录”
- **AND** 不打开时间轴 Editor Tab

### Requirement: Timeline entry metadata and last-change highlighting
时间轴 MUST 展示足够的提交信息以支持定位和判断，并高亮目标行最后一次修改的提交。

#### Scenario: Highlight last modifying commit
- **WHEN** 时间轴首批数据渲染完成
- **THEN** 插件高亮标记目标行最后一次修改的提交条目

#### Scenario: Mark merge commits
- **WHEN** 时间轴中包含 merge 提交
- **THEN** 对应条目展示 merge 标记
- **AND** 后续 Diff 基准默认使用 `parent[0]`

### Requirement: Diff opening and missing-line handling
插件 MUST 支持从时间轴条目打开 Diff，并对历史版本中目标行不存在的情况给出明确反馈。

#### Scenario: Open diff for a history entry
- **WHEN** 用户点击某个时间轴条目查看差异
- **THEN** 插件打开对应提交与其父提交的 Diff Tab
- **AND** 默认以 `parent[0]` 作为对比基准
- **AND** 在可定位时跳转并高亮目标行位置

#### Scenario: Target line does not exist in a historical revision
- **WHEN** 某个历史提交仍应显示在时间轴中，但目标行在该历史版本内不存在
- **THEN** 时间轴保留该条目
- **AND** 用户打开 Diff 时看到“该行在此版本不存在”的明确提示

### Requirement: Git log navigation from timeline
插件 MUST 允许用户从时间轴跳转到 IDE Git Log 中对应的提交。

#### Scenario: Jump from timeline to Git log
- **WHEN** 用户在时间轴中执行“在 Git Log 中查看”
- **THEN** 插件打开或聚焦 IDE 的 Git Log
- **AND** 定位到目标提交

### Requirement: Background Git execution with retry and timeout
所有 Git 历史查询 MUST 在后台执行，并应用统一的超时与重试策略。

#### Scenario: Retry once after timeout or transient execution failure
- **WHEN** 单次 Git 命令执行超时或出现可重试失败
- **THEN** 插件在后台自动重试 1 次
- **AND** 每次执行的超时时间为 10 秒

#### Scenario: Surface background execution failure
- **WHEN** 后台 Git 查询在重试后仍失败
- **THEN** 插件以弹窗形式提示失败原因
- **AND** 不展示不完整的时间轴结果

### Requirement: Git capability detection cache
插件 MUST 在启动阶段检测 Git 能力并缓存结果，后续入口判断复用缓存结果而不是重复探测环境。

#### Scenario: Cache Git capability on startup
- **WHEN** 插件启动并初始化 Git 时光机功能依赖
- **THEN** 插件检测当前环境的 Git 能力
- **AND** 缓存后续行历史入口所需的检测结果

#### Scenario: Reuse cached capability for action guard
- **WHEN** 用户在编辑器中触发“变更历史”入口
- **THEN** 插件优先使用已缓存的 Git 能力结果判断是否可执行
- **AND** 不因每次打开右键菜单而重复执行完整 Git 版本探测

### Requirement: Follow-renames configuration
插件 MUST 在现有配置体系内提供 `followRenames` 开关，用于控制行历史查询是否跟随重命名。

#### Scenario: Query history without following renames by default
- **WHEN** 用户未修改配置直接使用行历史功能
- **THEN** 插件按默认关闭的 `followRenames` 配置执行查询

#### Scenario: Query history with follow-renames enabled
- **WHEN** 用户在设置页启用 `followRenames`
- **THEN** 后续行历史查询按开启状态跟随文件重命名历史

