# Project Context

Tool that speeds up and improves early software development: extracts requirements via conversation into a machine-readable model (the single source of truth for all outputs: spec.md, JSON, Gherkin, Jira, Markdown tickets) and audits existing tickets against quality gates until green. Runs are checkpointed/resumable; external effects idempotent. Two modes: greenfield interview, or join existing project (audit loop). Round 2 adds code generation from the green spec. Full concept: `docs/concepts/spec-driven-tool.md`.
