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
- Do not begin application or gameplay implementation until the project owner explicitly authorizes it. A design-document update or technical roadmap is not implementation authorization.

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

## Git and publication restrictions

- Never perform destructive Git operations, including reset, force-push, destructive checkout or deleting branches, without explicit permission.
- Never commit, push, merge, rebase, create tags or publish releases without explicit permission.
- Do not amend commits unless explicitly requested.
- Preserve the existing branch and remote configuration unless an approved repository administration change is required.

## Absolute Android build restriction

All APK builds and APK-producing Gradle tasks must happen exclusively through GitHub Actions on GitHub-hosted runners.

Never:

- Build an APK on the user's computer.
- Run local Gradle tasks that produce an APK.
- Run `assemble`, `bundle`, or equivalent APK/AAB-producing tasks locally.
- Require the user to install or configure a local Android build environment solely to produce an APK.

Use GitHub Actions for APK generation and inspect workflow logs when diagnosing build failures. Local JVM tests, unit tests, static analysis and non-APK validation may be run only when safe and appropriate.

## Planning and implementation boundaries

- Read-only audit work must not change gameplay or source behavior.
- Do not begin gameplay implementation when an unresolved design question materially changes the required behavior.
- Before implementation, define technical dependencies, test coverage, save compatibility and integration with other systems.
- Add content and files surgically; prefer existing documentation and structure.
- Treat the specification's first playable release scope as mandatory: character/family generation, life progression, education/careers, relationships, finance/economy, businesses, criminal/underground systems including gangs/rivalries/organized crime, geography/travel/relocation, optional survival, health/mortality, contextual events, saving/loading and generational succession must all be functional and integrated before that release.
- Stage development as useful, but do not use milestones to exclude confirmed first-release systems or postpone them to unspecified later expansions.
- Do not invent currency identity, formulas, rates, thresholds, industries, crime or expedition mechanics, successor eligibility/default order, save-slot limits or export formats. Record these as unresolved until approved.
