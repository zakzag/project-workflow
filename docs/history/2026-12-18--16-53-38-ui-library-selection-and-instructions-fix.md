# 2026-12-18 — UI library selection, Tailwind/shadcn setup, instruction loading fix

## What happened

- Discussed UI library options for `packages/web` and selected **shadcn/ui + Tailwind CSS 4 + Radix primitives** (see `docs/plans/2026-12-18--16-53-38-ui-library-selection-plan.md`).
- Started implementation: Tailwind 4 + `@tailwindcss/vite`, Vite alias `@/`, shadcn init (`radix` base, `nova` preset), design tokens split into `packages/web/src/styles/tokens.css`.
- Fixed a Copilot instruction-loading gap: `.github/instructions.md` was not an auto-loaded file name. Its content moved to `.github/instructions/docs.instructions.md` with `applyTo: "**"`; the old file was removed, and references updated in `.github/copilot-instructions.md` and `.github/instructions/typescript.instructions.md`.
- Added explicit rule: after a plan is approved, copy the final plan from session storage into `docs/plans/` before implementation; session `plan.md` is only a working copy.

## Changed files

- `.github/instructions/docs.instructions.md` (new) — always-loaded documentation/commit-title/milestone/specs rules.
- `.github/instructions.md` (removed) — replaced by the file above.
- `.github/copilot-instructions.md` — documentation rule made explicit, reference updated.
- `.github/instructions/typescript.instructions.md` — reference updated.
- `docs/plans/2026-12-18--16-53-38-ui-library-selection-plan.md` (new).
- `docs/history/2026-12-18--16-53-38-ui-library-selection-and-instructions-fix.md` (new).
- `packages/web/package.json`, `pnpm-lock.yaml` — Tailwind, shadcn deps, Vitest/Testing Library; `test` script.
- `packages/web/vite.config.ts` — Tailwind plugin, `@` alias, Vitest config (jsdom, globals, setup file).
- `packages/web/tsconfig.json` — `types: ["node"]`, `@/*` path alias (no `baseUrl`; deprecated in TS 6).
- `packages/web/components.json` (new), `packages/web/src/lib/utils.ts` (new).
- `packages/web/src/styles/tokens.css` (new), `packages/web/src/styles.css` — tokens extracted, Tailwind imports.
- `packages/web/src/components/ui/button.tsx`, `input.tsx`, `badge.tsx` (new) + `button.test.tsx` (new).
- `packages/web/src/test/setup.ts` (new).
- `README.md` — new "Web UI design system" section.

## Verification

- `pnpm --filter @project-workflow/web typecheck` — passes.
- `pnpm --filter @project-workflow/web test` — 3/3 button tests pass.
- `pnpm --filter @project-workflow/web build` — succeeds (dist produced).
- `pnpm lint` — 4/4 packages pass.
