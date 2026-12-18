---
applyTo: "**"
---

# Documentation artifacts & commit titles

## Documentation (mandatory, always)

After every chat that **discusses a plan or implements code**, write a change summary to `docs/history/<YYYY-MM-DD--HH-ii-ss>-<short-description>.md`.

**Plans** go to `docs/plans/<YYYY-MM-DD--HH-ii-ss>-<short-desc>-plan.md` — never to `docs/history/`. Filenames: English, lowercase ASCII kebab-case.

- When a plan is approved (exit plan mode), copy the final plan into `docs/plans/` **before** starting implementation.
- Plan-mode session storage (`plan.md` in the session workspace) is only a working copy — it is **never** the place where a plan is kept. Always mirror it into `docs/plans/`.
- Never keep plans only in transient VS Code Copilot memory.
- The same rule applies to every plan: feature, refactor, migration, design decision.

## Commit / PR titles (every branch, PR titles, squash-merge titles)

Format: `<KEY>: <type>(<scope>): <summary>` (work belongs to a Jira ticket) or `<type>(<scope>): <summary>` (no ticket).

- `<KEY>` = real ticket key `PROJECT-NUMBER` (e.g. `AIS-123`), first position, followed by `: `. Never invented or guessed — an unverifiable key is worse than no key.
- `<type>` closed list: `feat fix refactor perf test docs chore build ci style revert`.
- `(<scope>)` optional, lowercase, comma-separated allowed (`feat(api, infra)`); never the ticket key.
- `<summary>`: imperative, English, no trailing period; title ≤72 chars.
- Breaking change: `!` before colon (`AIS-42: feat(api)!: drop legacy endpoint`).
- Key resolution, first match wins: 1) Jira ticket handled in the session (MCP context or user-given key); 2) key in branch name (`[A-Z][A-Z0-9]{1,9}-\d+`); 3) otherwise type-only format.

## Milestones

Create `docs/milestones/<ts>-<kebab-desc>.milestone.md` when the chat produces: a non-trivial bugfix (root cause not obvious, needed investigation), a large/risky multi-file/service/deploy change, or a feature whose design decisions must be preserved. Body: English only, ≤1 page (~500–700 words), prefer tables/short bullets. Required structure: 1 Problem/feature · 2 Measured data/evidence (skip for pure features) · 3 Root cause or design rationale · 4 Solution (changed files + one-line description each) · 5 Outcome + exact verification steps · 6 Follow-ups (optional). Always in addition to the `docs/history/` entry, never replacing it.

## Specs maintenance

`docs/Specs/` files are living documents describing the current project state. When code/config they describe changes, update the spec doc in the same change and refresh its `**Last updated:**` header date. Proactively find affected spec docs and propose updates with every change. If a described component becomes fully obsolete, move the doc to `docs/Specs/outdated/` with reason + date in its header. Never skip spec updates — divergent docs mislead future readers (human or AI).
