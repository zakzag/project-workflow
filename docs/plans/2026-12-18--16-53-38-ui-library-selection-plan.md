# Plan: UI library selection for `packages/web`

## Context

- `packages/web`: React 19 + Vite 8 + TypeScript, currently an empty foundation.
- The build lands in `dist/` and is **embedded into IDE webviews** (VS Code webview, JetBrains JCEF) → must be lightweight, relative asset paths, no Node dependencies.
- `react.instructions.md` §6 requires a **shared design system** (tokens + primitives), no color literals inside components, WCAG AA contrast.
- Monorepo: pnpm + Turborepo.

## Decision criteria

1. Webview fit: small bundle, no runtime styling that needs a CDN or a specific theme, works with relative paths.
2. Themable: token-based design (instructions §6), dark/light mode that can follow the IDE theme.
3. Accessibility (WCAG AA) out of the box.
4. React 19 compatibility.
5. Maintainability, test experience (Vitest + Testing Library).

## Candidate libraries

| # | Library | Verdict |
|---|---------|---------|
| 1 | **shadcn/ui + Tailwind CSS 4 + Radix primitives** | ✅ Chosen — code lives in the repo, small bundle, token-based theming, Radix a11y |
| 2 | Mantine | Strong ready-made component set, but larger bundle and its own theming model |
| 3 | Headless UI | Smallest headless primitives, fewer components, no scaffold |
| 4 | Chakra UI v3 | Strong theming, heavier, less aligned with the "own tokens + primitives" model |
| 5 | MUI | Heavy, emotion runtime, Material look → rejected |
| 6 | Ant Design | Heavy, aesthetics mismatch → rejected |

## Decision

**shadcn/ui (Radix primitives + Tailwind CSS 4).**

- Matches the existing instructions (tokens + shared primitives, no color literals).
- Small webview-friendly build, no runtime styling engine.
- Components live in the repo → natural home in `packages/web/src/components/`.

## Implementation steps

1. Install Tailwind CSS 4 (`@tailwindcss/vite`) in `packages/web`, wire the Vite plugin and path alias `@/`.
2. Design token layer: `src/styles/tokens.css` (CSS variables: color, radius; dark/light themes), mapped in `styles.css` via `@theme inline`.
3. `shadcn` init (`radix` base, `nova` preset) + base primitives in `src/components/ui/` (button, input, badge, tabs, dialog…).
4. Example primitive + Vitest / Testing Library test validating the design system.
5. Update README / instructions with the design system rules.
