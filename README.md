# Project Workflow

Foundation for a spec-driven development tool: one headless core, one shared React/Vite client, and separate IDE shells for VS Code and WebStorm/JetBrains.

## Workspace

```text
packages/
  core/       Headless TypeScript package (single public entry: src/index.ts)
  web/        Shared, currently empty React/Vite client
  server/     Node HTTP server serving the client and /api/health
ide/
  vscode/     VS Code extension shell embedding the shared client
  jetbrains/  WebStorm/JetBrains plugin shell embedding the shared client
docs/         Product concept and decisions
```

## Requirements

- Node.js 22.12+
- pnpm 12
- JDK 17+ for the JetBrains plugin build

## Commands

```bash
pnpm install
pnpm build        # all pnpm workspace packages
pnpm dev          # web and server development tasks
pnpm lint
pnpm typecheck
pnpm test
```

Run a single core test:

```bash
pnpm --filter @project-workflow/core exec vitest run src/index.test.ts
```

Run the server after building:

```bash
pnpm --filter @project-workflow/server start
```

The server listens on `http://127.0.0.1:3000` by default. Override with `HOST`, `PORT`, or `WEB_DIST_DIR`.

## Web UI design system

`packages/web` uses **shadcn/ui on Tailwind CSS 4** (Radix primitives, `nova` preset).

- Design tokens (colors, radii, dark/light themes) live in `src/styles/tokens.css`; Tailwind maps them in `src/styles.css` via `@theme inline`.
- UI primitives live in `src/components/ui/` and are added with `pnpm --filter @project-workflow/web dlx shadcn@latest add <component>`.
- Components never use color literals or arbitrary color values; styles come from the token layer only (see `.github/instructions/react.instructions.md` §6).
- Tests use Vitest + Testing Library (`pnpm --filter @project-workflow/web test`); mocks live in `src/test/mocks/`.

## IDE integrations

The IDE wrappers contain embedding code only. Build the shared client before packaging either IDE:

```bash
pnpm --filter @project-workflow/web build
```

### VS Code

```bash
pnpm --filter project-workflow-vscode build
```

The extension's `Project Workflow: Open Panel` command opens the shared client in a webview. Launch it from the repository root with the `Run VS Code Extension` launch configuration.

### WebStorm / JetBrains

```bash
cd ide/jetbrains
./gradlew.bat buildPlugin
./gradlew.bat runIde
```

Use `./gradlew` on Unix-like systems. The Gradle build copies `packages/web/dist` into the plugin's `web/` resources and opens it in a JCEF tool window. The packaged plugin archive is written to `ide/jetbrains/build/distributions/`.

## Product concept

See [docs/concepts/spec-driven-tool.md](docs/concepts/spec-driven-tool.md) for the product scope, architecture, and fixed decisions. Agent guidance lives in [.github/copilot-instructions.md](.github/copilot-instructions.md).
