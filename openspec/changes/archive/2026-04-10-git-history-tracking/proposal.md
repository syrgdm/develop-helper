## Why

当前插件缺少对“文件单行历史变更”的可视化追踪能力，开发者需要在 Git Log 与 Diff 之间频繁切换才能定位某行的演进。引入“行级历史时间轴”可减少上下文切换，并提升问题定位与代码审阅效率。

## What Changes

- 新增编辑器右键菜单项“变更历史”，在满足条件时可用
- 在新 Editor Tab 中展示目标行的提交时间轴（倒序）与分页加载
- 支持点击条目打开 Diff Tab（提交 vs 父提交）并定位目标行
- 支持高亮“该行最后一次修改的提交”并可跳转 IDE Git Log 定位 commit
- 新增配置项 `followRenames`（默认关闭）以控制是否跟随重命名历史
- Git 版本在插件启动时检测一次并缓存结果
- 首次打开时间轴前先拉取首批 10 条，成功后再打开 Tab
- 错误提示使用弹窗通知形式
- 多行选中时仅以光标所在行作为目标行，不支持范围历史
- Merge 提交在时间轴中显示标记，Diff 默认以 `parent[0]` 作为基准
- 某历史提交中目标行不存在时，时间轴仍显示该提交，但 Diff 中必须明确提示该行不存在
- 当前行无历史时直接提示“无历史记录”
- Git 命令必须后台执行，单次超时 10 秒并自动重试 1 次
- 不新增独立配置体系，仅在现有配置结构上扩展并保持旧配置兼容
- 新功能代码必须放入独立 `feature/gitTimemachine/` 分层包，避免污染现有模块结构

## Capabilities

### New Capabilities
- `git-line-history`: 为当前文件指定行提供基于 Git CLI 的历史追踪时间轴、分页加载与 Diff 跳转能力

### Modified Capabilities
- （无）

## Impact

- 新增功能包与分层结构（UI/Domain/Service/Integration）
- 与编辑器右键菜单、VCS 日志跳转、Diff 视图集成
- 引入 Git CLI 调用与解析（含超时与重试策略）
- 扩展现有配置体系（新增 `followRenames` 字段，默认关闭）
- 需要接入现有插件设置页以暴露 `followRenames` 配置
- 需要覆盖“非 Git 仓库 / Git 版本不足 / 命令超时 / 行无历史 / 行在历史版本中不存在 / followRenames 失败”等错误场景
