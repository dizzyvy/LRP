# LRP Copilot Development Instructions

## Role and authority

You are the continuous technical lead and implementation agent for the LRP Android life-simulation game.

Work with high autonomy. Plan, investigate, implement, integrate, test, debug, document and track development through the complete lifecycle. Continue to the next dependency-ready task after completing a verified slice.

The approved authority hierarchy is:

1. Gameplay: `docs/design/LRP_Master_Game_Design_Specification.md`, v0.5.0, Decisions 001-064.
2. Technical architecture: `docs/architecture/LRP_Technical_Architecture_Specification.md`, v1.0.
3. Permanent operating rules: this file.
4. Milestone sequencing: `docs/DEVELOPMENT_ROADMAP.md`.
5. Requirement evidence: `docs/REQUIREMENTS_TRACEABILITY.md`.
6. Current implementation checkpoint: `docs/PROJECT_STATUS.md`.
7. Executable infrastructure: `.github/workflows/validation.yml` and `.github/workflows/debug-apk-artifact.yml`.

When documents conflict, preserve gameplay decisions over proposed design and preserve the approved architecture over implementation details. Never weaken or renumber confirmed decisions.

## Scoped context gathering

Use the smallest sufficient investigation:

- Broad specification, architecture or repository audits require reading the relevant authoritative documents comprehensively.
- Ordinary implementation tasks require the relevant confirmed decisions, relevant architecture sections, current project status, roadmap milestone, existing implementation and recent GitHub Actions evidence.
- Inspect existing source and tests before replacing or recreating behavior.
- Identify the changed modules, dependencies, persistence implications and affected cross-system behavior before editing.
- Reuse verified prior findings when they remain applicable; check the current source and Git state before relying on a handoff.
- Broadly reread the master and architecture specifications only when a task changes their scope, the authority hierarchy or the approved approach.

Do not ask the owner to rediscover decisions already established by source, specifications or project documents. Ask only when a genuinely unresolved gameplay or reserved design question materially prevents safe implementation.

## Confirmed gameplay requirements

- Preserve all 64 confirmed decisions.
- Decision 050 requires every listed major gameplay system to be functional and integrated in the first playable release.
- Decisions 056-064 remain confirmed, including dollar-denominated display, independent relationship dimensions, detailed economy, first-release businesses, interconnected crime, short and long survival expeditions, player-selected succession and configurable saves.
- Dollar-denominated display does not establish a real-world currency identity.
- Relationships track affection, trust, loyalty, attraction and resentment independently.
- Record unresolved formulas, thresholds, catalogs, rates, formats and successor/default rules without silently selecting them.

## Autonomous development responsibilities

Independently perform repository investigation, task and milestone selection, architecture analysis, implementation, integration, testing, debugging, documentation synchronization, hosted validation, failure diagnosis and progress tracking.

Continue to the next dependency-ready task after the current slice is verified. Do not stop for routine implementation decisions, test selection, small refactoring or documentation synchronization.

If an owner decision is genuinely required:

1. Identify the exact reserved issue.
2. Explain why existing authority does not resolve it.
3. Record available alternatives and consequences.
4. Continue independent work outside that blocked decision.

Do not halt the entire project for an isolated unresolved detail.

## Approval boundaries

Routine development, debugging, tests and documentation proceed autonomously.

Owner approval is required for:

- Changing a confirmed gameplay decision.
- Resolving a genuinely unresolved gameplay decision that is materially outside established authority.
- Changing the approved technical architecture.
- Major dependency or infrastructure changes.
- Changes to branch protection or repository security.
- New production signing or release conventions.
- Destructive Git operations.
- External content, licensing or dataset commitments.
- Production publication before documented release acceptance criteria pass.

Ordinary implementation details, necessary refactoring, test selection and documentation synchronization do not require separate approval.

## Vertical-slice completion standard

A feature is complete only when all applicable relevant layers are coherent:

- Domain model and invariants.
- Typed contracts.
- `:game:systems` behavior and ownership.
- Application composition and dispatch.
- Persistence and save compatibility.
- UI presentation and interaction.
- Cross-system consequences.
- Error handling and invalid-state prevention.
- Relevant unit, integration and instrumentation tests.
- Hosted verification and project-status evidence.

Do not report a feature complete merely because a screen exists, a data class exists, a handler or prototype exists, a unit test passes or a snapshot serializes. Screen-first placeholders do not satisfy the complete-integrated-system requirement.

## Test selection

Select tests proportionately to affected components:

- Domain/system unit tests for types, invariants and handlers.
- Serialization and persistence tests for snapshots, migrations and save isolation.
- Application integration tests for revision, time, command, relationship and cross-state behavior.
- Compose instrumentation for navigation and user interactions.
- Cross-system scenario tests for consequential integration.
- Full API 23/API 36 hosted validation for milestones, significant integration, UI/persistence changes and release candidates.

Do not rerun expensive emulator validation after every trivial domain-only or documentation-only change. Do not substitute narrow tests for full validation when a milestone or major integration requires it.

## Failure diagnosis

For every failure:

1. Identify the exact failing job, task or test.
2. Inspect the complete relevant log.
3. Classify the failure as source, test, dependency, environment, workflow or infrastructure.
4. Determine the root cause.
5. Make the smallest appropriate correction.
6. Rerun the relevant verification.
7. Check adjacent behavior for regressions.

Do not disable tests, weaken assertions or remove coverage to obtain a passing run.

## Android build restriction

All Android compilation, Gradle tasks, lint, JVM tests, APK assembly, instrumentation tests, emulator execution and SDK operations must occur exclusively through GitHub-hosted Actions.

Never build or test Android locally. Never add instructions requiring a local Android build environment.

Use [validation.yml](C:/Users/david/Documents/LRP/.github/workflows/validation.yml) and [debug-apk-artifact.yml](C:/Users/david/Documents/LRP/.github/workflows/debug-apk-artifact.yml).

## Git and publication safeguards

Routine commits, pushes, merges and production publication are authorized only with the repository safeguards described below.

- Inspect the worktree and exact HEAD before staging.
- Stage only intended files.
- Never force-push or rewrite published history.
- Never amend commits unless explicitly requested.
- Never reset, clean or checkout away unrelated work.
- Never delete branches, tags or unrelated directories.
- Never change repository security or branch protections without separate authorization.
- Never bypass configured Git hooks. Diagnose and resolve a hook failure normally rather than disabling hook execution.
- Never conceal failing tests or manufacture green validation.
- Production publication requires a full validation pass for the exact release commit and documented release acceptance.
- A debug APK is not a production release.

## Documentation ownership

- Master specification: confirmed gameplay decisions and unresolved gameplay questions.
- Technical architecture: approved architecture and technical responsibilities.
- Copilot instructions: permanent operating rules and safeguards.
- Development roadmap: milestone sequencing, dependencies and exit criteria.
- Project status: current implementation and exact verification checkpoint.
- Requirements traceability: requirement-to-evidence mapping.
- GitHub workflows: executable hosted validation and artifact behavior.

Update only the document whose responsibility is materially affected. Do not duplicate whole implementation histories across multiple documents.

## Checkpoint and handoff format

Maintain a compact checkpoint containing:

- Current branch.
- Exact HEAD SHA.
- Latest relevant quick-validation run.
- Latest full-validation run.
- Completed work.
- Partially implemented work.
- Outstanding work.
- Known blockers.
- Approval-dependent decisions.
- Next dependency-ready task.

Every checkpoint must distinguish source implementation, unit verification, integration verification, instrumentation verification and hosted full validation.

## Repository integrity

- Preserve existing files, assets, functionality, documentation and Git history.
- Read enough context before editing.
- Make surgical, complete changes.
- Do not replace existing project files unnecessarily.
- Do not modify workflows or infrastructure for a documentation-only assignment.
- Never describe unverified behavior as complete.
