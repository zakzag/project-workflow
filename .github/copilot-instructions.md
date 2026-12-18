# Copilot Instructions

Authoritative product scope & decisions: `docs/concepts/spec-driven-tool.md`. Repo = pnpm/Turborepo TypeScript monorepo scaffold; code is an intentionally empty foundation. Docs in English (README, .github, docs, comments, commits); translate non-English content you touch.

## Commit / PR titles (every branch, PR titles, squash-merge titles)

Format: `<KEY>: <type>(<scope>): <summary>` (work belongs to a Jira ticket) or `<type>(<scope>): <summary>` (no ticket). KEY = real ticket key `PROJECT-NUMBER` first, followed by `: `; never invented — if unverifiable, use type-only. `<type>` closed list: `feat fix refactor perf test docs chore build ci style revert`. Scope optional, lowercase, comma-separated; never the ticket key. Summary: imperative, English, no trailing period; title ≤72 chars. Breaking: `!` before colon. Key resolution, first match wins: 1) session Jira ticket (MCP/user); 2) branch name (`[A-Z][A-Z0-9]{1,9}-\d+`); 3) type-only.

## Documentation artifacts

After every chat that discusses a plan or implements code, write a change summary to `docs/history/<YYYY-MM-DD--HH-ii-ss>-<short-description>.md`. Implementation plans go to `docs/plans/<YYYY-MM-DD--HH-ii-ss>-<desc>-plan.md` — never to `docs/history/`. Filenames: English, lowercase ASCII kebab-case. Plan-mode session storage (`plan.md` in the session workspace) is only a working copy: as soon as a plan is approved, copy it into `docs/plans/` before implementation — never keep plans only in transient memory. Milestone and specs-maintenance rules: `.github/instructions/docs.instructions.md` (loaded for all files).

## Commands (repo root)

`pnpm install|build|dev|lint|test|typecheck`. Single test: `pnpm --filter @project-workflow/core exec vitest run src/index.test.ts`. Package script: `pnpm --filter <pkg> <script>`. TS pinned 6.x (typescript-eslint lacks TS7 support). esbuild build scripts allowed in pnpm-workspace.yaml (tsx). JetBrains plugin build (Gradle, outside Turbo): see README.

## Layout

- `packages/core`: headless TS, entry `src/index.ts` → `dist/index.js`; all domain/infrastructure APIs belong here.
- `packages/web`: shared React/Vite empty client; relative asset paths so `dist/` embeds in webviews; no Node/server APIs.
- `packages/server`: Node HTTP server serving `web/dist`, `/api/health`, imports core; future Docker entry.
- `ide/vscode`: extension shell; build compiles `src/extension.ts` + runs `scripts/sync-web.mjs` (copies `web/dist` → `media/web`); command `projectWorkflow.openPanel` opens a webview on those assets.
- `ide/jetbrains`: Gradle IntelliJ plugin, WebStorm 2024.3 (`sinceBuild=243`); copies `web/dist` → plugin resources `web/`; JCEF tool window served by `WebAssetServer` (ephemeral loopback HTTP, fallback `http://127.0.0.1:3000/`).
- IDE wrappers = embedding-only; domain logic lives in `core`; all surfaces consume the same core contracts/config, never diverge.
- Boundaries: issue-provider interface (Jira ≡ Markdown folder; backend-agnostic gates/audits); model layer = 2 wire adapters (OpenAI-compatible + Anthropic), named models assigned to roles interview/gate-check/generate/doc-conformance/codegen.

## Conventions

- Schemas, types, validation, config shape, constants, enums, error codes: single source in `core` (or future `contracts` pkg); import everywhere, never copy/duplicate.
- Machine-readable requirement model = sole source for derived outputs (spec.md, JSON, Gherkin, Jira issues, Markdown tickets).
- Global config (providers, secret refs, gate catalog, profiles, default model/prompt assignment) ≠ project config (backend, constitution, selected gates/profile, model/prompt overrides, render targets, repo settings, doc-conformance source).
- Project config at `.spec/project.json`; artifacts in `.spec/` (git-versioned); `.spec/tickets/` reserved for Markdown tickets.
- Checkpointed resumable steps: persist step id, inputHash, status, result after every step; retry skips done steps, reruns pending/failed only.
- Idempotent external effects: Jira via idempotency keys or persisted created-issue refs; Markdown filenames derive from issue IDs (re-render must not duplicate).
- Cache deterministic LLM calls by inputHash; never bypass the shared structured-output schema and fallback JSON extraction.
- Gates: 3 kinds — declarative, prompt-based, TypeScript code rules; stable id/name/description/scope/severity/suggested-action/enabled fields.
- No Jira-specific assumptions in domain code; all backend operations via the issue-provider interface.
- Secrets outside normal config (env vars / OS credential store), never committed. Run state/checkpoints: embedded SQLite or append-only format; event logs structured JSON. Never log secret values or raw sensitive prompt content.
