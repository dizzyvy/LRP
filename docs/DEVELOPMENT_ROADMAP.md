# LRP Development Roadmap

Status: execution baseline aligned with Master Game Design Specification v0.5.0 (64 confirmed decisions) and Technical Architecture Specification v1.0, approved on 2026-11-29. M0 is complete; the project owner explicitly authorized autonomous development through production release on 2026-11-29. M1 is in progress.

## Current implementation checkpoint

- Latest implementation source HEAD: `523d8e6b4bceff27d00748cbeef670b9c025ddd3`.
- Latest NES/persistence source HEAD: `28cd6224c17a22fdebbdb6dff3a530f40ee8a601`.
- Latest documentation implementation checkpoint: `b97da34e025598c764ba63829a89615a48cc4382`.
- Current branch: `main`.
- Latest documentation quick validation: [46518874245](https://github.com/dizzyvy/LRP/actions/runs/46518874245).
- Latest full validation: [46491848079](https://github.com/dizzyvy/LRP/actions/runs/46491848079), passing build/lint/JVM and API 23/API 36 instrumentation.
- M0: complete.
- M1: partial; domain/simulation foundations and canonical persistence integration remain incomplete.
- M2-M7: source/prototype foundations exist, but full first-release depth and integration remain incomplete.
- M8: not started.

This checkpoint supplements, rather than replaces, milestone history below.

## Execution principles

- Build only from confirmed requirements or explicitly approved implementation choices.
- Establish architecture and test foundations before gameplay content.
- Integrate systems before expanding content volume.
- The first playable release must include every major system in Decision 050; no listed system may be deferred beyond that release.
- Technical milestones may stage implementation and system depth may vary, but each system must be functional and integrated before the first playable release.
- The project owner has explicitly authorized full autonomous implementation through production release; proceed through the roadmap without seeking separate milestone approval.
- All APK builds are GitHub Actions-only.

## Approved technical architecture baseline

The governing technical baseline is [LRP Technical Architecture Specification v1.0](./architecture/LRP_Technical_Architecture_Specification.md), formally approved by the project owner on 2026-11-29. The governing gameplay requirements remain [LRP Master Game Design Specification v0.5.0](./design/LRP_Master_Game_Design_Specification.md), including all 64 confirmed decisions. This roadmap follows both documents and does not revise gameplay requirements. The project owner's separate full-development authorization is recorded above.

The approved architecture is a local-first native Android modular monolith using Kotlin, Jetpack Compose, pure Kotlin domain/simulation modules, one simulation coordinator and typed contracts. Its Gradle module boundaries are:

- `:app`: Android entry point, dependency composition, lifecycle and Compose navigation/screens.
- `:core:domain`: pure Kotlin entities, identifiers, value objects and invariants.
- `:core:contracts`: commands, queries/repository ports, system-handler contracts and domain facts.
- `:core:simulation`: authoritative clock, scheduler, deterministic RNG and simulation coordinator.
- `:game:systems`: pure Kotlin gameplay-system implementations, organized as packages rather than separate Gradle modules.
- `:data:local`: Room/SQLite persistence, repositories, transactions and migrations.
- `:data:content`: validated, versioned content catalogs and lookup adapters.
- `:platform:backup`: Android Storage Access Framework adapters for user-controlled backup/restore.

Packages inside `:game:systems` own character, family, life stages, attributes, education, careers, relationships, economy, business, crime, justice, world, travel, survival, health, contextual events and succession. Economy owns financial accounts, balances, ledger entries and monetary postings; business owns its operations and reports financial facts to the economy. Crime owns criminal activity and organizations, while justice separately owns investigations, cases, arrests, courts, trials, sentences, legal outcomes and prison. Systems integrate through the coordinator and contracts; they do not directly mutate each other's storage.

Compose screens initially belong in `:app`. The architecture retains per-life state isolation, deterministic simulation, durable life history and command recovery, and a Room/SQLite persistence boundary. No cloud backend, microservices, game engine or other architectural expansion is implied.

Supported SDK/device targets and concrete dependency/toolchain versions were selected under separate project-owner approval and verified in hosted CI. APK builds, including APK-producing test workflows, must run exclusively on GitHub Actions hosted runners.

## Milestones

### M0: Project and delivery foundation

Goal: establish the approved Android/tooling and automation foundation. M0 was project preparation, not gameplay implementation.

Includes:

- Use the owner-approved SDK and application identity: minSdk 23, compileSdk/targetSdk 36, namespace and application ID `com.dizzyvy.lrp`.
- Pin JDK 17, Android Gradle Plugin 8.13.2, Gradle 8.13, Kotlin/Compose compiler plugin 2.3.20, Compose BOM 2026.06.01, Room 2.8.5 and stable KSP 2.3.14 in the centralized version catalog. Hosted CI run [46301749331](https://github.com/dizzyvy/LRP/actions/runs/46301749331) verified the combined Kotlin/KSP/Room toolchain.
- Create only the approved Gradle module skeleton: `:app`, `:core:domain`, `:core:contracts`, `:core:simulation`, `:game:systems`, `:data:local`, `:data:content` and `:platform:backup`. Keep gameplay packages inside `:game:systems` and preserve the approved dependency direction.
- Configure the neutral Compose application shell, pure Kotlin modules, and Room/KSP infrastructure in `:data:local`. Export future schema files to its `schemas` directory, but defer the production database, entities, save model and migrations until M1.
- Establish JUnit 4.13.2 JVM test dependencies, AndroidX Test 1.3.0/1.7.0, and a Compose startup instrumentation test. The test only verifies that the neutral application root launches.
- Create GitHub Actions validation and manually triggered debug-APK artifact workflows. Run all Android builds and APK-producing tests on GitHub-hosted runners; production publication must meet the approved release criteria.

Verified M0 outcome: the project skeleton, pinned toolchain, module dependency edges, neutral Compose shell, Room/KSP configuration, startup instrumentation test, and both workflows are present. Hosted validation run [46301749331](https://github.com/dizzyvy/LRP/actions/runs/46301749331) passed build/lint/JVM checks and Compose instrumentation on API 23 and API 36. Manual hosted debug-APK run [46305241943](https://github.com/dizzyvy/LRP/actions/runs/46305241943) built and uploaded `lrp-debug-apk` with 14-day retention. All M0 exit criteria are met; no local Android build or APK setup was used.

Exit criteria: **complete** as verified by the hosted runs above. The debug artifact is a development APK, not a production release.

### M1: Domain, time and persistence foundation

Goal: establish shared state and simulation contracts required by all release systems.

Current status: partial. Pure-domain age-to-life-stage classification, attributes, RNG, clock, journal, scheduler, coordinator and Room snapshot/history foundations exist, but canonical save integration, RNG/schedule/journal serialization and recovery integration remain unfinished. The seven visible attribute identifiers, bounded 0–100 value type and `CharacterAttributes` aggregate passed hosted validation in [runs 46307338015](https://github.com/dizzyvy/LRP/actions/runs/46307338015), [46308693247](https://github.com/dizzyvy/LRP/actions/runs/46308693247) and [46309145256](https://github.com/dizzyvy/LRP/actions/runs/46309145256), including `:core:domain:test`. Versioned SplitMix64 streams and the consumer-facing `RandomSource` contract passed hosted validation in [run 46311432704](https://github.com/dizzyvy/LRP/actions/runs/46311432704). Opaque typed `LifeId` and its use in RNG scoping passed the domain/simulation JVM and API 23/36 instrumentation jobs in [run 46312133835](https://github.com/dizzyvy/LRP/actions/runs/46312133835). The `RandomSource` contract now exposes versioned snapshots and a supported-version resume factory; focused replay tests passed quick hosted validation in [run 46329227288](https://github.com/dizzyvy/LRP/actions/runs/46329227288), while durable RNG persistence remains outstanding. The versioned calendar-policy contract, Gregorian date arithmetic, date-derived age/birthday rules and life-scoped monotonic simulation clock passed build/lint/JVM validation and both API 23/36 instrumentation jobs in [full hosted run 46323732972](https://github.com/dizzyvy/LRP/actions/runs/46323732972) for commit `ee73887e671d2ff4add1cfceea6f2de6f0fe3c30`. Typed command IDs/revisions and payload-bound journal state transitions passed build/lint/JVM validation and both emulator jobs in [full hosted run 46325998786](https://github.com/dizzyvy/LRP/actions/runs/46325998786) for commit `15826a3b90d21ca7b694d956bad98d56971b32c4`. A generic scheduler for stable due-event ordering, cancellation/invalidation, replacement and queue snapshots passed quick build/lint/JVM validation in [run 46327774274](https://github.com/dizzyvy/LRP/actions/runs/46327774274) for commit `2551e49db99ab01e51ecab1cb12ee827f081f8b3`; gameplay priority/phase mappings, event handlers and durable schedule persistence are not implemented. An in-memory per-life transaction coordinator now composes typed handlers, revision checks, retry deduplication and journal receipts; its focused tests passed quick hosted validation in [run 46333373557](https://github.com/dizzyvy/LRP/actions/runs/46333373557). A versioned per-life opaque snapshot contract and Room repository passed quick hosted validation in [run 46334325085](https://github.com/dizzyvy/LRP/actions/runs/46334325085). Append-only chronological life-history facts and Room storage passed in [run 46334915803](https://github.com/dizzyvy/LRP/actions/runs/46334915803). Life-scoped durable command journal entries and bounded recovery checkpoints compile through Room/KSP and passed focused contract tests in [run 46335885684](https://github.com/dizzyvy/LRP/actions/runs/46335885684). The fixed confirmed character identity fields and life-scoped playable-character aggregate, including the seven attributes, passed domain tests in [run 46338149925](https://github.com/dizzyvy/LRP/actions/runs/46338149925); procedural generation and unresolved identity/citizenship rules remain outstanding. Canonical gameplay snapshots, RNG/schedule/journal serialization and coordinator persistence integration remain outstanding. The Gregorian behavior remains a provisional technical candidate, not owner-approved gameplay behavior. Approved calendar behavior, scheduled birthday events and the remaining M1 requirements are still outstanding.

Includes:

- Complete character identity fields and the seven 0–100 visible attributes.
- Confirmed life stages and annual aging.
- A provisional, versioned Gregorian calendar-policy candidate uses civil dates, advances age at the start of the birthday date, and observes February 29 birthdays on March 1 in non-leap years. This candidate is not an amendment to the master specification and must not govern playable-life behavior until the project owner confirms it.
- Typed command/revision identities and journal state transitions enforce payload-bound retry identity, explicit non-committed terminal outcomes and receipts on advancing committed revisions; durable storage and recovery remain to be integrated.
- Multiple activities with time/opportunity costs and specialized time scales.
- Independence and age-restricted action rules.
- Context-sensitive event engine contracts, event history and anti-repetition support.
- Life history records.
- Deterministic randomization hooks using versioned SplitMix64 streams scoped by life ID, ruleset version, command/event ID and system key; persist the algorithm version and stream state.
- Versioned save model supporting automatic/manual save and user-controlled backup/export.

Exit criteria:

- Canonical life state includes clock, RNG, pending schedules and recovery metadata.
- The coordinator persists committed state, history, journal and schedule changes atomically.
- Retry, rollback and lost-response behavior survive Room recovery.
- Multiple saved lives remain isolated.
- Calendar behavior and birthday rules are explicitly verified without inventing unresolved owner decisions.

This milestone is complete only after persistence integration passes hosted unit/integration validation and the relevant full hosted suite.

### M2: Character creation and family generation

Goal: implement identity, socioeconomic background, family, childhood and initial world context.

Current status: partial. Confirmed identity fields, the life-state aggregate, family graph, typed socioeconomic choices and deterministic one/two-parent plus sibling composition exist. Seed-life creation and Room save/load are instrumented. Family members now derive displayed ages from the authoritative life date after annual advancement. Realistic identity, names, birth circumstances, socioeconomic distributions, childhood, independent family simulation and world catalogs remain outstanding.

Includes:

- All seven confirmed socioeconomic background choices and realistic generation dimensions.
- Real-world birth location, culturally consistent identity and birth circumstances.
- Procedural parents and household.
- Complex family structures.
- Siblings and extended family.
- Childhood activities and family interactions.
- Childhood consequences.
- Initial coverage of major countries across every continent using curated real cities.

Exit criteria: seeded characters and families are coherent, appropriately varied and saved without loss.

### M3: Education, careers, finance and businesses

Goal: deliver functional basic opportunity and economic systems.

Current foundation status: qualification, job, account, ledger and business types exist. Education and employment updates now use typed game-system handlers, and basic ledger/business operations exist. Catalogs, income/expense behavior, banking, taxation, inflation and regional economy remain outstanding.

Includes:

- Simplified education, realistic qualifications and academic progression.
- Employment, job requirements, income and career progression.
- Universal currency with regional prices, wages, purchasing power, costs and taxation.
- Confirmed dollar-denominated display; underlying currency identity and any symbol/formatting details beyond that convention remain unresolved.
- Detailed interconnected personal/household income and expenses, savings/banking, credit/debt, loans/interest, taxes, inflation, real estate, investments/assets and regional purchasing power.
- Functional business ownership/management, employees, operating costs, revenue, profit/loss, growth/failure, competition, differentiated industries and complex operations.
- Shared economic consequences and relevant life-history events.

Exit criteria: education affects employment, work and business activity affect finances, and regional conditions influence outcomes.

### M4: Family, friendship and romance

Goal: establish lasting, multi-dimensional social systems.

Current foundation status: all five relationship dimensions, directional state and a typed relationship handler are present. Compatibility, formulas, interactions, friendship/romance transitions and relationship history remain unresolved or incomplete.

Includes:

- Family relationships, support and conflict.
- Friendships and romantic relationships.
- Independently tracked relationship dimensions.
- Compatibility, relationship events and consequences.
- Children, parenting and family continuity integrated with succession.

Exit criteria: relationships evolve across time and affect events, choices and other systems.

### M5: Criminal and underground systems

Goal: deliver functional first-release criminal gameplay integrated with the world and economy.

Current foundation status: criminal organization and justice case identifiers are present. Criminal activities, operation planning, heat/evidence state, justice case creation and criminal-proceeds ledger posting are source/integration tested and snapshot-persisted. Gangs, territories, suppliers/customers, investigations and prison outcomes remain incomplete.

Includes:

- Criminal activities and underground economy.
- Interconnected suppliers/networks, customers/relationships, transactions, inventory/resources, criminal businesses/operations and organizational structures owned by the crime system.
- Functional gangs, territory, rivalries and organized crime at first-release depth.
- Separate justice-system ownership of law-enforcement cases, investigations, arrests, courts/trials, sentences, legal outcomes and prison, integrated with crime through explicit contracts.
- Integration with the wider economy, finances/assets, relationships, reputation, geography and long-term progression.

Exit criteria: criminal systems support meaningful choices, consequences and cross-system outcomes; they are not disconnected menu placeholders.

### M6: Geography, travel and survival

Goal: make initial real-world location coverage and optional expeditions playable.

Includes:

- Curated major-country coverage across every continent and real cities.
- Location-aware costs, opportunities, employment, education, laws and culture.
- Domestic/international travel and relocation.
- Nationality, citizenship and language foundations.
- Optional short, contained expeditions and longer journeys with preparation, route planning, supplies, resource management, weather, illness, injuries, encounters and cumulative consequences.

Exit criteria: geography, mobility and optional expeditions integrate with finances, time, events and character circumstances.

### M7: Health, mortality, succession and complete life loop

Goal: complete the life cycle and connect every Decision 050 system.

Current foundation status: life-owned health/mortality state, travel plans, survival expeditions and selected successor candidates are integrated and snapshot-persisted. Gameplay formulas, eligibility, inheritance and the unresolved default succession rule remain outstanding.

Includes:

- Health, lifestyle, medical care, serious health events and believable mortality.
- Long-term contextual events, chains and repetition controls.
- Player-selected eligible-child succession; document the unresolved default-selection rule rather than assuming eldest-child succession.
- Realistic inheritance rules and generational continuity.
- Configurable independent save slots, constrained by practical device storage; do not invent slot limits.
- Automatic/manual saving, save/load validation, continuity and user-controlled backup/export; do not invent formats.
- Full cross-system progression from birth through death and successor life.

Exit criteria:

- Complete life/death/succession scenarios pass deterministic tests.
- Eligible successors and approved inheritance behavior are verified.
- Independent saves, interrupted writes and migration behavior are verified.
- Backup/export/restore behavior is tested if the approved format exists.
- No major Decision 050 system is deferred beyond this milestone.

### M8: Integration, content, quality and release readiness

Goal: verify the complete first playable release against the approved design.

Includes:

- Cross-system consequence testing.
- Repetitive-event and balance review.
- Performance and save-migration testing.
- Accessibility and mobile usability.
- GitHub Actions build validation.
- Hosted APK generation only through GitHub Actions.
- Functional acceptance checks for every Decision 050 system.

Exit criteria: every major Decision 050 system is playable and integrated, the complete life/succession loop and multiple saves pass regression coverage, and full hosted validation succeeds for the intended release-tag commit before manual production publication.

#### Validation tiers and manual release sequence

The hosted validation workflow runs quick build, lint and JVM validation for every push, including development branches and direct pushes to `main`. Full validation adds both hosted Compose instrumentation tests (API 23 and API 36) for pull requests targeting `main`, manual workflow dispatches and tag pushes. No production-release workflow, existing version tags or tag-naming convention were found during the workflow audit; all tags therefore trigger full validation until a convention is established.

Production publication remains manual. The required sequence is:

1. Create and push the intended version tag.
2. Wait for the full validation run associated with the exact tagged commit to pass quick validation and both API instrumentation jobs.
3. Manually publish the production release for that same commit only after validation succeeds.

This sequence is a documented release procedure, not a technical block on GitHub release publication. A manual validation run for a different commit does not verify the tagged release commit.

Workflow verification: direct push to `main` at [run 46315720367](https://github.com/dizzyvy/LRP/actions/runs/46315720367) passed quick validation and skipped the emulator matrix. Manual full validation at [run 46315895663](https://github.com/dizzyvy/LRP/actions/runs/46315895663) passed quick validation and executed the API 23 and API 36 instrumentation jobs. No open pull request or repository tags were present during this audit, so those event triggers are configured and source-reviewed but have not been exercised by an actual PR or tag event.

## Authorization and design-detail gate

The project owner explicitly authorized full autonomous development through production release on 2026-11-29; M0 is complete and M1 is in progress. Follow Technical Architecture Specification v1.0 as the approved technical baseline. Resolve material gameplay details only through approved design decisions, and distinguish that baseline from proposed future changes. The underlying currency identity, formulas/rates/thresholds, business industries, detailed criminal and expedition mechanics, successor eligibility/default order, configurable slot limits and backup formats remain unresolved; do not invent them. Unresolved balance values need not block architecture work when they can safely remain configurable without changing confirmed behavior.
