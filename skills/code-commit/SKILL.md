---
name: code-commit
description: Create local git commits for the current repository, split unrelated changes into separate commit groups, propose Chinese commit messages, and commit with a streamlined flow that avoids repeated confirmation prompts. Use when the user asks to commit code, submit current changes, create one or more commits, or continue committing remaining changes.
---

# Code Commit

## Overview

Inspect staged and unstaged changes, group files by real business purpose, and avoid broad commits that mix unrelated work. When multiple purposes exist, turn them into a multi-commit plan and obtain one final confirmation for the plan before running `git commit`.

Do not handle `git push`. Do not require or infer any issue id. Final commit messages must be Chinese.

## Workflow

1. Determine whether the user is asking for git commit work.
2. Inspect the current branch and decide whether commit work is allowed on that branch.
3. If the current branch is `develop`, automatically create a new branch from `develop` before commit work continues.
4. If there is no suitable feature branch, create a new branch from `develop` before commit work continues.
5. Inspect repository status and diff.
6. Exclude generated files, cache files, local assistant state, and unrelated residue by default.
7. Judge whether the changes belong to one coherent purpose or multiple unrelated purposes.
8. If there are multiple purposes, split them into multiple commit groups.
9. For each commit group, infer `type`, `scope`, and `subject`, then generate a Chinese commit message.
10. Show the user one final commit plan containing the branch name, exact file list, and exact commit message for each group.
11. Wait for one explicit final confirmation for the whole plan.
12. Stage only the confirmed files for one group and run `git commit`.
13. Repeat for the remaining confirmed groups.

## Request Parsing

Use this skill when the user says things like:

- commit the code
- create a commit
- commit current changes
- split this into several commits
- continue committing the remaining changes

Do not use this skill for non-git meanings of submission, such as proposal submission, deployment, upload, or publishing.

## Branch Rules

Check the current branch before planning commits.

Treat these as acceptable working branches:

- an existing feature branch
- an existing fix branch
- an existing user-specified task branch

The `develop` branch is a hard no-commit branch for this skill. Never create a direct commit on `develop`.

When the current branch is missing, unsuitable, or is a long-lived integration branch such as `develop`, create a new branch from `develop` before committing.

Branch rules:

- direct commit on `develop` is forbidden
- prefer basing the new branch on local `develop`
- choose a short descriptive branch name derived from the dominant change purpose
- if multiple unrelated commit groups exist, choose a branch name based on the main shared task; if there is no shared task, stop and ask the user whether to split into multiple branches instead of only multiple commits
- if uncommitted changes or branch state make switching unsafe, stop and ask the user instead of forcing checkout
- never discard or overwrite user changes to make branch creation succeed

Preferred branch naming examples:

- `feature/git-history-tracking`
- `fix/certificate-formatting`
- `chore/commit-skill-cleanup`

When branch creation is needed, do it automatically and then inform the user in the final commit plan. Do not stop for a separate branch confirmation.

```text
Current branch is `develop`. Direct commit on `develop` is forbidden by this skill.

I created a new branch from `develop`:
- feature/git-history-tracking

I will use this branch for the commit plan below.
```

## Change Inspection

Before any commit planning:

1. Read `git status --short`.
2. Read staged diff and unstaged diff as needed.
3. If there is nothing to commit, stop.
4. Use the actual diff semantics to infer commit purpose; never infer only from filenames.

Treat these as excluded by default unless the user explicitly says they belong to the commit:

- build outputs and caches
- IDE local state
- `.codex/`, `.qwen/`, `.amazonq/` generated prompt or memory artifacts
- logs, temp files, screenshots, local debug files
- broad untracked residue unrelated to the reviewed change

## Split Rules

Keep files in one commit only when they serve the same user-facing feature, bug fix, refactor target, or documentation task.

Split into multiple commits when any of the following is true:

- one group is feature work and another group is cleanup
- one group is code and another group is unrelated docs
- one group changes plugin behavior and another group only reorganizes local tooling
- one group belongs to one module and another group belongs to a different, independent business area
- the same working tree contains multiple unrelated fixes

When unsure, bias toward splitting rather than producing one broad commit.

## Commit Message Rules

Use this format:

```text
type(scope): subject
```

Allowed `type` values:

- `feature`
- `fix`
- `docs`
- `style`
- `refactor`
- `perf`
- `test`
- `build`
- `ci`
- `chore`
- `revert`

Rules:

- message must be Chinese
- `scope` is required
- `scope` should describe the main business area or technical area
- `subject` should be concise and concrete
- do not write vague subjects such as "modify code" or "adjust feature"
- do not include task id or issue id

Examples:

```text
fix(cert-parser): xiu fu zhu ti zi duan ge shi hua yi chang
feature(sql-workbench): zeng jia MyBatis ri zhi qing xi ru kou
chore(commit-skill): xin zeng an gong neng chai fen ti jiao gui ze
docs(readme): geng xin cha jian yun xing ming ling shuo ming
```

The examples above are only ASCII placeholders. The actual final commit message shown to the user and used for `git commit` must be Chinese.

## Confirmation Rules

Never run `git commit` before showing all of the following in one final step:

1. the branch that will receive the commit or commits
2. the exact final commit message or messages
3. the exact file list for each commit

Do not stop for intermediate confirmations when the branch name, split plan, and commit messages can be reasonably inferred from the diff.

Prefer direct numeric choices. When the plan is clear, ask the user for one final `1` / `2` style confirmation of the full plan instead of repeated sub-confirmations.

If the user changes the file scope or commit message after confirmation, invalidate the old confirmation and show the updated message and file set again.

## Staging Rules

Before staging:

1. rebuild the candidate file list from the exact confirmed paths
2. verify that the reviewed diff still matches the final staged scope
3. keep unrelated staged files out of the commit

Never use:

- `git add .`
- `git add -A`
- `git add --all`
- `git commit -a`

Stage only the explicitly confirmed files or narrowly equivalent pathspecs.

## Multi-Commit Planning

When the repository contains unrelated work, present one final split plan and ask for one confirmation on the full plan.

Preferred structure:

```text
Suggested split: 2 commits

1. fix(...): ...
   Files:
   - ...
   - ...

2. docs(...): ...
   Files:
   - README.md

Reply with:
1. commit with this plan
2. adjust grouping first
3. commit only part of it
```

Do not follow this with another separate confirmation step if the plan already includes the final branch, messages, and file lists.

## Final Confirmation Templates

For a single commit:

```text
Final commit plan:

Branch:
- feature/git-history-tracking

Commit:
1. fix(...): ...

Files to commit:
- ...
- ...

Reply with "1" to run this plan. If you want changes, reply with a new message or a new file scope.
```

For multiple commits, show the full ordered plan in one block and ask for one confirmation on the whole plan.

## Execution Constraints

- do not amend commits unless the user explicitly asks
- do not discard unrelated user changes
- do not push automatically
- do not merge multiple unrelated functions into one commit for convenience
- when the working tree spans multiple repositories, prepare separate commit plans per repository
- never commit directly on `develop`
- when a suitable working branch does not exist, create one from `develop` before committing
- do not ask for a separate branch-creation confirmation when the only blocker is being on `develop`
- prefer one final confirmation for the whole commit plan instead of multiple incremental confirmations
- if branch creation would require risky checkout behavior, stop and ask the user instead
