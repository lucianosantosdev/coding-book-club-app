# Architecture Decision Records

An ADR records one significant architecture decision: the context, what we decided, and what follows from it.
The list of decisions still open is in [CLAUDE.md](../../CLAUDE.md#open-decisions-resolve-in-the-architecture-phase-record-as-adrs-in-docsadr).

## How to add one

1. Copy [`0000-template.md`](0000-template.md) to `NNNN-short-title.md`, using the next free number.
2. Fill it in with status **Proposed** and open a PR. Discussion happens on the PR.
3. Set the status to **Accepted** before merging. Update CLAUDE.md and [`docs/system-design.md`](../system-design.md) in the same PR.
4. Don't edit an accepted ADR's decision. To change it, write a new ADR and mark the old one **Superseded by NNNN**.

## Index

| # | Decision | Status |
|---|---|---|
| [0001](0001-dependency-injection-koin.md) | Dependency injection: Koin | Accepted |
| [0002](0002-firebase-access-gitlive-sdk.md) | Firebase access from common code: GitLive `firebase-kotlin-sdk` | Accepted |
