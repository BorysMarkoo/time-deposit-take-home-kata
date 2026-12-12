# AI usage

## Agent setup

Two agents, used one after the other:

1. **Orchestrator – Claude Code desktop session.** Read the repository and the README with the candidate,
   agreed on the decisions (stack, keeping the double-interest behaviour, scalability approach) and wrote a
   detailed implementation brief.
2. **Implementer – one Claude Code cloud session.** Followed that brief end to end:
   - **Spec-Driven Development with [OpenSpec](https://github.com/Fission-AI/OpenSpec):** wrote the change
     `add-time-deposit-api` (proposal, design, spec deltas, tasks) before any code, ticked off `tasks.md` while
     implementing, and archived the change at the end (`openspec/specs/` now holds the resulting specs).
   - **TDD:** characterization tests first (literal values taken from running the original code), then
     red → green → refactor for each layer, with small Conventional Commits.
   - Ran Docker inside the cloud container so all Testcontainers tests ran against real PostgreSQL.

The candidate reviews every change and owns the result.

## Model

Claude Opus 5.5 (both agents).

## Cost

Claude Pro subscription, €21.96/month (flat fee, no separate API spend). Exact token count not tracked; the orchestrating desktop session used roughly 170k context tokens, and the cloud session is covered by the same subscription.
