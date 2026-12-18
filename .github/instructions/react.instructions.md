---
applyTo: "packages/web/**"
---

# React UI Coding Standards

**Applies to:** `packages/web` (shared client used by the standalone server and both IDE webviews).
**Authority:** this file wins over generic advice, habit or personal preference.

---

## 0. Non-negotiables

1. **Components render.** They do not fetch, validate business rules, map domain data or own page-wide state.
2. **All backend access** goes through a service layer, consumed through data-fetching hooks; domain contracts and types come from `packages/core`, never re-declared in the client.
3. **State has a fixed decision order:** list/navigation state → the **URL**; server data → the server-state cache; transient page UI state → a page-scoped store only if the first two cannot own it; form state → the form library. Never mix them, and never copy one bucket into another (§5).
4. **One page = one folder.** If the page has a store, it lives inside the folder and is never imported by another page.
5. **Imports flow downwards only:** `app → pages → features → entities → services → lib`. No page→page, no feature→feature imports.
6. **SOLID / KISS / DRY:** one function = one responsibility; pure functions preferred; keep a balance between simplicity and structure — do not over-engineer.
7. **Every async UI path** implements loading / empty / error / success.
8. **New code ships with tests.** Tests never hit the network.
9. `packages/web` stays free of Node/server-specific APIs (browser + IDE webview compatibility); `packages/core` stays headless.

---

## 1. Folder layout

```text
packages/web/src/
  app/                    providers, router, layout shell, error boundary
  pages/<page>/
    <Page>.tsx            route entry — composition only
    <page>.interface.ts   page-local types
    <page>.const.ts       defaults, labels
    ui/                   page-only presentational parts
  features/<use-case>/
    use-<use-case>.ts     data-fetching hooks
    <use-case>.logic.ts   pure business rules
    <use-case>.interface.ts
  entities/<entity>/
    <entity>.interface.ts view models (re-mapped from core types)
    <entity>.mapper.ts    dto → view model (pure)
  services/               API client wiring
  components/             shared presentational shells (layout, error, empty)
  lib/                    pure helpers and formatters
  test/mocks/             ALL mocks/stubs live here
```

---

## 2. Layer contracts

| Layer        | May contain                               | Must never contain                                |
| ------------ | ----------------------------------------- | ------------------------------------------------- |
| `app`        | Providers, router, layout, error boundary | Business rules, domain types, fetch calls         |
| `pages`      | Route composition, page-only UI parts     | `fetch`, business rules, imports from other pages |
| `features`   | Query/data hooks, pure logic, use-case types | JSX trees, direct DOM/storage access, other features |
| `entities`   | View models, mappers, display components  | Effects, fetching, page state                     |
| `services`   | API client wiring                         | React imports (`react`, hooks, components)        |
| `components` | Generic presentational shells             | Data access, domain knowledge                     |
| `lib`        | Pure helpers/formatters                   | React state, side effects                         |

Shared code between pages/features goes to `entities` or `lib` — never imported sideways.

---

## 3. Naming and file conventions

| Kind           | Convention                      | Example                        |
| -------------- | ------------------------------- | ------------------------------ |
| Component file | `PascalCase.tsx`, named export  | `CallbackForm.tsx`             |
| Hook           | `use-kebab-case.ts`             | `use-submit-callback.ts`       |
| Pure logic     | `<name>.logic.ts`               | `callback-form.logic.ts`       |
| Types          | `<name>.interface.ts`           | `dashboard.interface.ts`       |
| Constants      | `<name>.const.ts`               | `dashboard.const.ts`           |
| Service        | `<domain>.service.ts`           | `callback-requests.service.ts` |

Also: named exports only (no `export default`), no `export *` barrels, `async/await` over `.then`, camelCase values, PascalCase types, no `any` (use `unknown` + narrowing), no inline object types — declare a named type.

---

## 4. Business logic layer

- Rules live in pure `*.logic.ts` functions: filter, sort, map status → label, compute totals. No JSX, no hooks, no I/O.
- Orchestration lives in `features/*/use-*.ts` (fetching, cache invalidation, optimistic updates).
- One function = one responsibility; split before it exceeds ~30 lines or needs a comment to explain its parts.
- Extend behaviour by adding variants/strategies, not by editing existing branches where practical.

---

## 5. State: URL first, then server cache, then — maybe — a store

Four buckets. The **order is the rule**: always try the earlier bucket first, and move down only when the previous one provably cannot hold the state.

| #   | Bucket              | Owner                 | Examples                                     | Never inside                        |
| --- | ------------------- | --------------------- | -------------------------------------------- | ----------------------------------- |
| 1   | List / navigation   | the **URL**           | filter, sort, page, active tab, selected id  | secrets, server payloads, form data |
| 2   | Server state        | server-state cache    | request lists, details, mutation results     | a copy in a store or `useState`     |
| 3   | Transient page UI   | page-scoped store     | open drawer, selected row, bulk selection    | server data, derived server data    |
| 4   | Local component     | `useState`            | open menu of one dropdown, search field text | state a sibling or the page needs   |

**Form state is a separate bucket**: the form component owns it, never a store and never the URL.

### 5.1 The decision test

Ask in this order and stop at the first **yes**:

1. Must the state survive a reload, a copied link, or the back button? → **the URL**.
2. Does the value originate on the server? → **server-state cache** (never copy it out).
3. Do two or more parts of the page share it, and may it be lost on navigation? → **page-scoped store**.

If all three are **no**, the state is local `useState`. Most pages end up with **no store at all** — "no store" is a decision, not an omission.

### 5.2 Store rules (when a store is needed)

- One instance per mounted page, so navigation resets it; no store export leaves its page folder, and no page imports another page's store.
- Components subscribe with selectors — never the whole store.
- A store that mirrors URL state or server-state data is a defect, not a convenience.

### 5.3 Server-state rules

- Keys/identifiers are declared in `*.const.ts` and reused — never inline in components.
- Server data is read from the cache; it is never copied into `useState` or into a store.

---

## 6. Styling

- No color literals and no arbitrary color values in components; styles come from the shared design system once it exists (tokens + primitives in `packages/web`).
- New visual concepts are built **once** as a shared primitive/variant — never inline in a page.
- Never branch on theme/appearance in components; appearance belongs to the token layer.
- Text must keep WCAG AA contrast on its surface.

---

## 7. Components and accessibility

- Props-driven, no hidden dependencies; `readonly` props interfaces; callbacks named `onX`.
- One component per file; split when a component renders more than two visual regions or exceeds ~120 lines.
- Every input has a `<label htmlFor>`; icons get `aria-hidden`; interactive elements are `<button>`/`<a>`.
- Always render explicit loading/empty/error states (see §8); never a bare `null`.
- Page composition order: header → filters/actions → content → footer extras.

---

## 8. Error handling and UX states

- Services throw typed errors; hooks surface them to the UI.
- UI maps errors to user messages through a pure `toErrorMessage(error): string` helper.
- Never swallow errors in an empty `catch`. If a failure is intentionally ignored, log it and comment why.
- Mutations disable their trigger and show progress; retries are user-triggered.

---

## 9. Testing

- Vitest + Testing Library; mocks/stubs/fixtures live in `src/test/mocks/**` — never defined inside test files.
- Mandatory coverage: `*.logic.ts` (all branches), stores (all actions), hooks (success + error + loading).
- Mock the service layer, never network internals; no real timers, no real network.
- Test names describe behaviour: `it('maps failed status to danger badge')`.

---

## 10. Anti-patterns

| Do not                                       | Do instead                                 |
| -------------------------------------------- | ------------------------------------------- |
| `useEffect` + `fetch` in a component         | data hook in `features/`                    |
| Server data copied into a store              | read from the server-state cache            |
| Status → class mapping inside a page         | mapper + variant in `entities`/`lib`        |
| Hard-coded colors in component classes       | shared primitives / tokens                  |
| Importing another page's store               | page-local store, share via `entities`/`lib`|
| Fetch inside a shared component              | props + hook in the page/feature            |
| Inline `{ id: string; name: string }` props  | named interface in `.interface.ts`          |
| `any`, `as unknown as`, non-null `!`         | narrow with guards/Zod                      |
| Re-declaring `core` types in the client      | import from `packages/core`                 |
