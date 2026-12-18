---
applyTo: "**/*.{ts,tsx,js,jsx,mjs}"
---

# TypeScript Coding Standards

## Structuring code

- Depend on abstractions (interfaces), not concrete implementations
- Use folders to organize code by feature
- Constants go in a separate file, ending with .const.ts, and never create constants in the class file, always use the constants from the constant file
- Interfaces go in a separate file, ending with .interface.ts, and never create interfaces in the class file, always use the interfaces from the interface file
- Helper functions go in a separate file, and never create helper functions in the class file, always use the helper functions from the helper file

## General

- Always keep SOLID principles and clean coding in mind
  - One function must have one responsibility
  - Classes must be open for extension, but closed for modification
  - Classes must depend on abstractions, not concretions
- Use design patterns where appropriate
- Write pure functions, and avoid side effects if possible
- Switch on strict mode in tsconfig.json
- Always handle errors, and never ignore them
- Always write unit tests for new code, and cover all test cases, including error cases and edge cases
- Always write documentation for new code, and update documentation if existing code is changed
- Do NOT over-engineer: along SOLID lines, keep a balance between simplicity and structure. Don't add layers, abstractions, or indirections the current requirements don't need; extract only when it removes real duplication or complexity.

## Styles

- Use camelCase for variables and function names
- Use PascalCase for classes
- Always use inline export, instead of a one-export-all type of export
- Always use async/await for async code

## Testing

- Mock and stub folder is src/test/mocks/* — never create mocks in the test files, keep the folder up-to-date and use it for all tests
- Mock external dependencies, don't use real ones in tests
- Cover all test cases, and code branches
- Cover all error cases, edge cases, and boundary cases
- You can be less strict in types when it comes to testing, but in production code, you must be strict with types
- Don't use "any" as a type, only if really necessary
- Use "unknown" as a type if you don't know the type, and syntactically correct
- Never make complex inline types like: const upserted = (result as { upsertedId?: unknown }).upsertedId != null;
- Create new type instead of inline types

## Error handling

- Use custom error classes
- Create new error classes if the error type does not fit any of the existing ones

## Documentation

- Add documentation for classes, functions, and types using JSDoc style comments, and use markdown files for higher-level documentation, such as architecture, design decisions, and usage guides
- Architecture decisions and design decisions must be documented in the docs/ folder, and the documentation file name must use the shared timestamp format from `.github/instructions/docs.instructions.md`: YYYY-MM-DD--HH-ii-ss-<description>.md
- If you add an example to the documentation, please add it to the same folder, same datetime, but the filename should end with "-EXAMPLE.md"

## Planning artifacts

- Store every implementation plan in the repository under `docs/plans/<YYYY-MM-DD--HH-ii-ss>-<short-plan-description>-plan.md`
- Change summaries (post-implementation narratives) stay in `docs/history/` — plans must never be written there
- Always use English language in the filenames; prefer lowercase, ASCII, kebab-case
- Do not store project plans only in transient VS Code Copilot memory paths
