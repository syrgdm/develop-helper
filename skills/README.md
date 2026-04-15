# Skills

项目根 `skills/` 目录是本仓库自定义 skill 的统一来源目录。

约定：

- 每个自定义 skill 使用 `skills/<skill-name>/` 目录结构。
- `SKILL.md` 是必需文件。
- 如需 agent 元数据，可放在 `agents/openai.yaml` 等子路径。
- 需要兼容不同 agent 时，优先维护这里的统一版本，再按目标 agent 的发现规则生成或同步镜像。

当前自定义 skill：

- `skills/code-commit/`：代码提交 skill，负责按功能拆分 commit、确认文件范围与提交信息、并在需要时从 `develop` 创建工作分支。
