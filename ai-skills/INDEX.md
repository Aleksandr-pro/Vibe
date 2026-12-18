# AI Coding Skills — индекс библиотеки

Обновлено: 2026-12-18. Всего Skills: **43**.
Перенесено из Google Drive (папка «AI Coding Skills») в GitHub-репозиторий без редактирования оригинальных `SKILL.md`.

> Порядок работы: сначала прочитайте [`00_CORE/CORE_INSTRUCTIONS.md`](00_CORE/CORE_INSTRUCTIONS.md), затем выберите один основной Skill по текущей задаче и только его обязательный `SKILL.md`. Дополнительные файлы (`references/`, `scripts/`, `assets/`) открывайте только по необходимости.

## Структура

| Категория | Назначение | Skills |
|---|---|---:|
| `01_CONTEXT/` | Контекст, архитектура и домен | 5 |
| `02_DEVELOPMENT/` | Проектирование и внесение изменений | 7 |
| `03_TESTING/` | Тестирование и диагностика | 3 |
| `04_REVIEW/` | Проверка изменений | 1 |
| `05_SPECIALIZED/` | Специализированные и инструментальные | 27 |

## Источники

| ZIP / репозиторий | Skills |
|---|---:|
| [mattpocock/skills](https://github.com/mattpocock/skills) | 39 |
| [Kaixinlaowu/code-context-skills](https://github.com/Kaixinlaowu/code-context-skills) | 2 |
| [oil-oil/codex-explore-skill](https://github.com/oil-oil/codex-explore-skill) | 1 |
| [Data-System-School/agent-skills](https://github.com/Data-System-School/agent-skills) | 1 |

Примечания:
- Оригинальные ZIP-архивы исходных сборок хранятся в Google Drive, папка `AI Coding Skills/99_ARCHIVES/` (без изменений, md5 зафиксированы там же).
- `05_SPECIALIZED/GAMEDEV_GODOT/` на Google Drive — отдельная Godot-библиотека (не входит в 43 Skill и в этот перенос): для Android-проекта не требуется, доступна на диске.
- Имена Skills уникальны; пересечения: `investigate-codebase` ↔ `explore` ↔ `project-map` (исследование кодовой базы — выбирайте один основной), `implement` ↔ `implement-spec`, `code-review` ↔ ревью-процессы в `pr` и `retro`.

## 01_CONTEXT — Контекст, архитектура и домен

| Skill | Описание | Источник |
|---|---|---|
| [`domain-modeling`](01_CONTEXT/domain-modeling/SKILL.md) | Build and sharpen a project's domain model. Use when discussing codebase terminology, writing or editing a GLOSSARY.md, or recording or editing an ADR. | mattpocock/skills |
| [`explore`](01_CONTEXT/explore/SKILL.md) | 通过只读子 Agent 探索陌生代码库、架构与调用关系，整理证据、关键文件和后续阅读建议。适用于跨模块排错、重构、迁移和评审前的大范围探索；不用于简单文件查找或局部小修改。 | oil-oil/codex-explore-skill |
| [`improve-codebase-architecture`](01_CONTEXT/improve-codebase-architecture/SKILL.md) | Scan a codebase for deepening opportunities, present them as a visual HTML report, then grill through whichever one you pick. | mattpocock/skills |
| [`investigate-codebase`](01_CONTEXT/investigate-codebase/SKILL.md) | Build an evidence-backed working model of an existing codebase: orient in a large or unfamiliar repository, explain architecture or a subsystem, trace request/runtime/control/data flows, analyze a branch/commit/diff/PR for impact, or assess AI-generated code against requirements and evidence. Default to read-only investigation. | Data-System-School/agent-skills |
| [`project-map`](01_CONTEXT/project-map/SKILL.md) | 分析代码仓库的模块、文件引用与接口、事件、配置、数据契约，建立带源码证据和覆盖范围的可更新关系索引，并生成以关系图为视觉主角、按稳定层级对齐的离线 HTML 关系地图。用于理解项目架构、查询模块上下游或刷新关系地图；本技能不实施业务代码修改。 | Kaixinlaowu/code-context-skills |

## 02_DEVELOPMENT — Проектирование и внесение изменений

| Skill | Описание | Источник |
|---|---|---|
| [`change-with-context`](02_DEVELOPMENT/change-with-context/SKILL.md) | 仅在代码修改可能跨越模块或改变共享契约时，基于 project-map 识别影响并完成必要适配，再用项目已有构建、类型检查及轻量文件范围校验收尾。适用于公共接口、事件、共享配置、数据格式或导出符号变化；普通单文件局部配置、文档、格式化和不改变契约的常量调整不触发本技能；只要求架构建图时使用 project-map。 | Kaixinlaowu/code-context-skills |
| [`codebase-design`](02_DEVELOPMENT/codebase-design/SKILL.md) | Shared vocabulary for designing deep modules. Use when the user wants to design or improve a module's interface, find deepening opportunities, decide where a seam goes, make code more testable or AI-navigable, or when another skill needs the deep-module vocabulary. | mattpocock/skills |
| [`implement`](02_DEVELOPMENT/implement/SKILL.md) | Implement a piece of work based on a spec or set of tickets. | mattpocock/skills |
| [`implement-spec`](02_DEVELOPMENT/implement-spec/SKILL.md) | Implement the result of /to-spec and /to-tickets in code. | mattpocock/skills |
| [`prototype`](02_DEVELOPMENT/prototype/SKILL.md) | Build a throwaway prototype to answer a design question. Use when the user wants to sanity-check whether a state model or logic feels right, or explore what a UI should look like. | mattpocock/skills |
| [`scaffold-exercises`](02_DEVELOPMENT/scaffold-exercises/SKILL.md) | Create exercise directory structures with sections, problems, solutions, and explainers that pass linting. Use when user wants to scaffold exercises, create exercise stubs, or set up a new course section. | mattpocock/skills |
| [`setup-ts-deep-modules`](02_DEVELOPMENT/setup-ts-deep-modules/SKILL.md) | Wire dependency-cruiser into a TypeScript repo so each package is a deep module, with implementation hidden in subfolders and reachable only through its entry-point files. User-invoked. | mattpocock/skills |

## 03_TESTING — Тестирование и диагностика

| Skill | Описание | Источник |
|---|---|---|
| [`diagnosing-bugs`](03_TESTING/diagnosing-bugs/SKILL.md) | Diagnosis loop for hard bugs and performance regressions. Use when the user says "diagnose"/"debug this", or reports something broken/throwing/failing/slow. | mattpocock/skills |
| [`migrate-to-shoehorn`](03_TESTING/migrate-to-shoehorn/SKILL.md) | Migrate test files from `as` type assertions to @total-typescript/shoehorn. Use when user mentions shoehorn, wants to replace `as` in tests, or needs partial test data. | mattpocock/skills |
| [`tdd`](03_TESTING/tdd/SKILL.md) | Test-driven development. Use when the user wants to build features or fix bugs test-first, mentions "red-green-refactor", or wants integration tests. | mattpocock/skills |

## 04_REVIEW — Проверка изменений

| Skill | Описание | Источник |
|---|---|---|
| [`code-review`](04_REVIEW/code-review/SKILL.md) | Review the changes since a fixed point (commit, branch, tag, or merge-base) along two axes: Standards (does the code follow this repo's documented coding standards?) and Spec (does the code match what the originating issue/spec asked for?). Runs both reviews in parallel sub-agents and reports them side by side. Use when the user wants to review a branch, a PR, work-in-progress changes, or asks to \"review since X\". | mattpocock/skills |

## 05_SPECIALIZED — Специализированные и инструментальные

| Skill | Описание | Источник |
|---|---|---|
| [`ask-matt`](05_SPECIALIZED/ask-matt/SKILL.md) | Ask which skill or flow fits your situation. A router over the skills in this repo. | mattpocock/skills |
| [`claude-handoff`](05_SPECIALIZED/claude-handoff/SKILL.md) | Hand the current conversation off to a fresh background agent that picks up the work immediately. | mattpocock/skills |
| [`ea`](05_SPECIALIZED/ea/SKILL.md) | Your executive assistant: hand it anything, it remembers what it learns, and you never manage its context. | mattpocock/skills |
| [`git-guardrails-claude-code`](05_SPECIALIZED/git-guardrails-claude-code/SKILL.md) | Set up Claude Code hooks to block dangerous git commands (push, reset --hard, clean, branch -D, etc.) before they execute. Use when user wants to prevent destructive git operations, add git safety hooks, or block git push/reset in Claude Code. | mattpocock/skills |
| [`grill-me`](05_SPECIALIZED/grill-me/SKILL.md) | A relentless interview to sharpen a plan or design. | mattpocock/skills |
| [`grill-with-docs`](05_SPECIALIZED/grill-with-docs/SKILL.md) | A relentless interview to sharpen a plan or design, which also creates docs (ADR's and glossary) as we go. | mattpocock/skills |
| [`grilling`](05_SPECIALIZED/grilling/SKILL.md) | Grill the user relentlessly about a plan, decision, or idea. Use when the user wants to stress-test their thinking, or uses any 'grill' trigger phrases. | mattpocock/skills |
| [`handoff`](05_SPECIALIZED/handoff/SKILL.md) | Compact the current conversation into a handoff document for another agent to pick up. | mattpocock/skills |
| [`loop-me`](05_SPECIALIZED/loop-me/SKILL.md) | Grill me about specs for the workflows I want to build, within this workspace. | mattpocock/skills |
| [`perfect-docs`](05_SPECIALIZED/perfect-docs/SKILL.md) | The target state for a library's documentation site: quick starts, Learn, Guides and Reference, one home per fact, concepts taught in learning-graph order, every code example checked against the source, every export covered, rigorous cross-links, redirects for every moved URL. Use when writing, restructuring or auditing a docs site, deciding where a piece of documentation belongs, or adding a check that keeps docs true to the code. | mattpocock/skills |
| [`pr`](05_SPECIALIZED/pr/SKILL.md) | Use when writing a PR body. | mattpocock/skills |
| [`research`](05_SPECIALIZED/research/SKILL.md) | Investigate a question against high-trust primary sources and capture the findings as a Markdown file in the repo. Use when the user wants a topic researched, docs or API facts gathered, or reading legwork delegated to a background agent. | mattpocock/skills |
| [`retro`](05_SPECIALIZED/retro/SKILL.md) | Conduct a retrospective on a coding session. | mattpocock/skills |
| [`setup-matt-pocock-skills`](05_SPECIALIZED/setup-matt-pocock-skills/SKILL.md) | Configure this repo for the engineering skills: set up its issue tracker, triage label vocabulary, and domain doc layout. Run once before first use of the other engineering skills. | mattpocock/skills |
| [`software-factory`](05_SPECIALIZED/software-factory/SKILL.md) | Shared language for designing a software factory: the tasks it runs and the services it plugs into. | mattpocock/skills |
| [`teach`](05_SPECIALIZED/teach/SKILL.md) | Teach the user a new skill or concept, within this workspace. | mattpocock/skills |
| [`to-questionnaire`](05_SPECIALIZED/to-questionnaire/SKILL.md) | Turn a decision you can't fully answer into a questionnaire for someone else to fill in. | mattpocock/skills |
| [`to-spec`](05_SPECIALIZED/to-spec/SKILL.md) | Turn the current conversation into a spec and publish it to the project issue tracker: no interview, just synthesis of what you've already discussed. | mattpocock/skills |
| [`to-tickets`](05_SPECIALIZED/to-tickets/SKILL.md) | Break a plan, spec, or the current conversation into a set of tracer-bullet tickets, each declaring its blocking edges, published to the configured tracker (edges as text in one file per ticket locally, or native blocking links on a real tracker). | mattpocock/skills |
| [`triage`](05_SPECIALIZED/triage/SKILL.md) | Move issues and external PRs through a state machine of triage roles, categorise, verify, grill if needed, and write agent-ready briefs. | mattpocock/skills |
| [`wait-what`](05_SPECIALIZED/wait-what/SKILL.md) | Stop. That last message did not land: re-pitch it. | mattpocock/skills |
| [`wayfinder`](05_SPECIALIZED/wayfinder/SKILL.md) | Plan a huge chunk of work (more than one agent session can hold) as a shared map of decision tickets on your issue tracker, and resolve them one at a time until the way to the destination is clear. | mattpocock/skills |
| [`wizard`](05_SPECIALIZED/wizard/SKILL.md) | Generate an interactive bash wizard that walks a human through steps only they can perform. Use when provisioning infrastructure, setting up credentials or CI secrets, walking an unfamiliar third-party dashboard, or running a one-off migration or cutover. Don't invoke this for steps the agent can perform itself. | mattpocock/skills |
| [`writing-beats`](05_SPECIALIZED/writing-beats/SKILL.md) | Writing, exploit; assemble raw material into a journey of beats, grounding each term before a beat leans on it. | mattpocock/skills |
| [`writing-for-agents`](05_SPECIALIZED/writing-for-agents/SKILL.md) | Writing documents for agents. Use when creating or editing skills, or modifying AGENTS.md or CLAUDE.md. | mattpocock/skills |
| [`writing-fragments`](05_SPECIALIZED/writing-fragments/SKILL.md) | Writing, explore: mine raw fragments, no structure yet. | mattpocock/skills |
| [`writing-shape`](05_SPECIALIZED/writing-shape/SKILL.md) | Writing, exploit: shape raw material into an article, paragraph by paragraph. | mattpocock/skills |

