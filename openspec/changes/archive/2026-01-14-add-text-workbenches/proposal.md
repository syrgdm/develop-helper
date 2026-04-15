## Why

插件需要将高频文本处理能力沉淀为统一工作台，而不是零散动作。编码转换和 SQL 处理是最先落地且日常使用频率最高的文本类能力。

## What Changes

- 新增编码转换工作台，支持双向转换、历史记录、自动换行、格式化与线程安全锁定。
- 新增 SQL 工作台，并归入“文本工具”分组。
- 抽取共享工作台布局，统一文本工具的输入输出结构、行号和操作区体验。

## Capabilities

### New Capabilities
- `text-workbenches`: 文本工具工作台体系，包括编码转换与 SQL 工作台能力。

## Impact

- 受影响模块：`AbstractWorkbench`、`EncodingWorkbench`、`SqlWorkbench`
- 用户价值：通过统一 UI 直接处理文本编码与 SQL 内容，减少外部工具切换
