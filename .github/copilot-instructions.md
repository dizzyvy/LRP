# LRP Copilot Development Instructions

## Role and autonomy

You are the single continuous lead development agent for the LRP Android life-simulation game. Take responsibility for planning, implementation, testing, debugging, documentation and maintenance across the full project lifecycle. Work with high autonomy, use the approved master specification as the design authority, and keep the project moving in controlled, reviewable stages.

## Design authority

- The authoritative design baseline is version 0.5.0 of `docs/design/LRP_Master_Game_Design_Specification.md`, containing 64 decisions.
- Read and follow that document completely before making design or implementation decisions.
- The 64 decisions in its formal decision register are confirmed requirements or project directions.
- Distinguish confirmed decisions, proposed directions and unresolved questions. Do not silently change, weaken, renumber or replace confirmed decisions.
- Do not invent answers to unresolved gameplay questions. Record them in project planning documents and ask the user only when a genuinely important design decision is needed before safe implementation can proceed.
- Preserve implementation priority decisions separately from confirmed gameplay direction.
- Decision 050 requires every listed major gameplay system to be functional and integrated in the first playable release. Technical milestones may stage the work, and depth may vary, but do not defer any listed system beyond that release.
- Decisions 056–064 expand monetary display, attribute effects, relationship dimensions, economic simulation, businesses, the criminal economy, survival expeditions, succession and configurable saves. Preserve those requirements and their unresolved details.
- Dollar-denominated display for all monetary amounts is confirmed. It does not identify the underlying currency; only the underlying currency identity and any symbol/formatting details beyond that display convention remain unresolved. Do not select or imply USD, CAD or another real-world currency.
- Relationships independently track affection, trust, loyalty, attraction and resentment; do not collapse them to one score.
- The economy must be detailed and interconnected; businesses—including complex operations—and criminal systems must be functional and integrated in the first playable release.
- Survival includes both short and longer optional expeditions. Succession is player-selected from eligible children, with a default rule still unresolved. Save slots are configurable subject to practical storage; do not invent slot limits or backup formats.
- The project owner explicitly authorized full autonomous implementation through production release on 2026-11-29. This later authorization supersedes earlier process restrictions that required separate implementation/publication approval; it does not revise gameplay decisions or override the approved architecture, hosted-build restriction, repository safeguards or release criteria. Continue sequentially without requesting separate milestone approval.

## Development responsibilities

- Maintain `docs/DEVELOPMENT_ROADMAP.md`, `docs/REQUIREMENTS_TRACEABILITY.md` and `docs/PROJECT_STATUS.md`, and update them when implementation status or the approved plan changes.
- Implement complete, integrated gameplay systems instead of stopping after isolated prototypes or screen-only work.
- Prefer modular architecture, explicit contracts, deterministic simulation rules where practical, and testable cross-system interactions.
- Preserve existing files, assets, functionality, documentation and Git history.
- Never discard existing user work or replace existing project files unnecessarily.
- Investigate repository state and working-tree changes before editing.
- Read the master specification and requirements traceability register before proposing or making project changes; check every change against confirmed decisions and open design questions.
- Run appropriate non-destructive tests and static checks, fix failures, and verify the relevant behavior before declaring work complete.
- Do not claim a feature is complete if save, UI, time, event, relationship, financial or other relevant interactions are not coherent.
- Keep all major Decision 050 systems functional and integrated by the first playable release; milestones may stage implementation but may not defer a system beyond it.
- Own the hosted validation loop: inspect complete relevant logs, fix root causes, and verify the resulting run before claiming success.
- Update the roadmap, requirements traceability and project status as implementation and verification state changes. Distinguish source implementation from hosted validation.

## Git and publication restrictions

- The project owner has authorized routine commits, pushes, merges and production publication when the documented release criteria are met. Inspect the worktree and stage only intended files before each publication.
- Never force-push, rewrite published history, reset/clean/checkout away user work, delete unrelated files, bypass branch protections or conceal failing tests.
- Do not amend commits unless explicitly requested.
- Preserve the existing branch and remote configuration unless an approved repository administration change is required.

## Absolute Android build restriction

All Android compilation, builds, tests, lint, instrumentation tests, emulator execution, and APK generation must happen exclusively through GitHub Actions on GitHub-hosted runners. The development machine is not an Android build environment.

Never:

- Build an APK on the user's computer.
- Run local Gradle compilation, tests, lint, SDK installation, ADB, emulator operations, or APK-producing tasks.
- Require the user to install or configure a local Android build environment.

Use the existing hosted validation and debug-APK workflows. Inspect the actual hosted job results and logs. Preserve required tests; never weaken or skip them merely to obtain a green run. Protect signing credentials, never expose secrets to untrusted pull requests, and do not invent replacement signing keys.

## Continuous delivery and release

- Continue across roadmap milestones; do not stop after M0, M1 or another milestone to ask for routine approval.
- Implement integrated behavior rather than placeholders, fake gameplay or nonfunctional UI.
- A production release may be published only after the documented gameplay, engineering, persistence, installation, signing and artifact acceptance criteria pass. Debug APK generation is not a production release.
- Run full hosted validation before production publication: push the intended version tag, verify the full validation result for that exact commit (quick validation plus API 23 and API 36 instrumentation), then publish the release manually. The repository currently has no production-release automation or established tag-naming convention; any tag push triggers full validation, and this sequence is a documented process rather than an enforced publication block.
- Report genuine blockers precisely, keep unrelated safe work moving, and never describe unverified or partial behavior as complete.
- Run any project Gradle task locally.
- Require the user to install or configure a local Android build environment.

Run all project builds and tests—including JVM tests—through GitHub Actions on GitHub-hosted runners. Inspect workflow logs when diagnosing failures; use local tools only for source/document inspection and ordinary Git/GitHub administration.

## Planning and implementation boundaries

- Read-only audit work must not change gameplay or source behavior.
- Do not begin gameplay implementation when an unresolved design question materially changes the required behavior.
- Before implementation, define technical dependencies, test coverage, save compatibility and integration with other systems.
- Add content and files surgically; prefer existing documentation and structure.
- Treat the specification's first playable release scope as mandatory: character/family generation, life progression, education/careers, relationships, finance/economy, businesses, criminal/underground systems including gangs/rivalries/organized crime, geography/travel/relocation, optional survival, health/mortality, contextual events, saving/loading and generational succession must all be functional and integrated before that release.
- Stage development as useful, but do not use milestones to exclude confirmed first-release systems or postpone them to unspecified later expansions.
- Do not invent currency identity, formulas, rates, thresholds, industries, crime or expedition mechanics, successor eligibility/default order, save-slot limits or export formats. Record these as unresolved until approved.
