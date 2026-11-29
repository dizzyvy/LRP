# LRP Development Roadmap

Status: planning baseline aligned with master specification 0.5.0 (64 confirmed decisions)

## Execution principles

- Build only from confirmed requirements or explicitly approved implementation choices.
- Establish architecture and test foundations before gameplay content.
- Integrate systems before expanding content volume.
- The first playable release must include every major system in Decision 050; no listed system may be deferred beyond that release.
- Technical milestones may stage implementation and system depth may vary, but each system must be functional and integrated before the first playable release.
- Do not begin application or gameplay implementation until the project owner explicitly authorizes it.
- All APK builds are GitHub Actions-only.

## Proposed technical architecture

Use a native Android application with Kotlin and Jetpack Compose. Organize code around feature modules and a simulation core that is independent of UI concerns.

Recommended top-level responsibilities:

- `app`: Android composition root, navigation, lifecycle and platform services.
- `core/model`: immutable domain entities, identifiers and enums.
- `core/simulation`: deterministic time progression, life stages, activities, events and cross-system consequences.
- `core/generation`: character, identity, family, household and world generation.
- `core/relationships`: family and social relationship state and interactions.
- `core/finance`: detailed universal-currency personal, household, asset and business accounting, including banking, credit/debt, loans/interest, taxation, inflation and regional economic variation. Dollar-denominated display is confirmed; underlying currency identity and any symbol/formatting details beyond that convention remain unresolved.
- `core/business`: business ownership, management, employees, expenses, revenue, profit/loss, growth/failure, market competition, differentiated industries and complex operations integrated with personal and regional finance.
- `core/education`: simplified academic progression and qualifications.
- `core/career`: employment, jobs, promotions and unemployment.
- `core/world`: geography, cities, cost of living and local context.
- `core/travel`: travel, relocation and relevant world-state changes.
- `core/crime`: interconnected suppliers/networks, customers, transactions, inventory, criminal operations, gangs, territory, rivalries, organized crime and justice-system consequences.
- `core/survival`: optional short expeditions and longer journeys, preparation, route planning, resources, encounters and specialized time.
- `core/health`: health, lifestyle, medical care and mortality.
- `core/events`: contextual event selection, chains and repetition controls.
- `core/succession`: player-selected eligible child, unresolved default selection rule, inheritance and generational continuity.
- `core/save`: versioned schemas, automatic/manual saving, validation, configurable independent lives subject to practical storage, and user-controlled backup/export.
- `feature/*`: dashboard, timeline, profile, family, relationships, education, work, finances, activities and settings.
- `test-fixtures`: deterministic seeds and shared scenario builders.

Relationship state should preserve independent dimensions such as affection, trust, loyalty, attraction and resentment. Simulation engines should expose phase-based operations against a single world state. Persistence should use versioned application and save schemas. UI state should observe domain state through ViewModels and remain replaceable.

This architecture is a technical proposal, not an approval to alter the master design.

## Milestones

### M0: Repository and delivery readiness

Goal: establish the project and delivery baseline after explicit authorization to begin implementation.

Includes:

- Confirm the Android build toolchain and repository conventions.
- Create the initial Gradle/Android project only after explicit project-owner authorization.
- Add GitHub Actions for static checks, tests and hosted APK builds.
- Add test conventions and save-schema documentation.

Exit criteria: source project builds through hosted CI, tests execute, and no local APK setup is required.

### M1: Domain, time and persistence foundation

Goal: establish shared state and simulation contracts required by all release systems.

Includes:

- Complete character identity fields and the seven 0–100 visible attributes.
- Confirmed life stages and annual aging.
- Multiple activities with time/opportunity costs and specialized time scales.
- Independence and age-restricted action rules.
- Context-sensitive event engine contracts, event history and anti-repetition support.
- Life history records.
- Deterministic randomization hooks.
- Versioned save model supporting automatic/manual save and user-controlled backup/export.

Exit criteria: tested domain contracts support deterministic simulation, annual progression, specialized time and full-state persistence.

### M2: Character creation and family generation

Goal: implement identity, socioeconomic background, family, childhood and initial world context.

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

Includes:

- Family relationships, support and conflict.
- Friendships and romantic relationships.
- Independently tracked relationship dimensions.
- Compatibility, relationship events and consequences.
- Children, parenting and family continuity integrated with succession.

Exit criteria: relationships evolve across time and affect events, choices and other systems.

### M5: Criminal and underground systems

Goal: deliver functional first-release criminal gameplay integrated with the world and economy.

Includes:

- Criminal activities and underground economy.
- Interconnected suppliers/networks, customers/relationships, transactions, inventory/resources, criminal businesses/operations and organizational structures.
- Functional gangs, territory, rivalries and organized crime at first-release depth.
- Functional law enforcement, investigations, arrests, trials, prison and lasting consequences; preserve these justice systems.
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

Includes:

- Health, lifestyle, medical care, serious health events and believable mortality.
- Long-term contextual events, chains and repetition controls.
- Player-selected eligible-child succession; document the unresolved default-selection rule rather than assuming eldest-child succession.
- Realistic inheritance rules and generational continuity.
- Configurable independent save slots, constrained by practical device storage; do not invent slot limits.
- Automatic/manual saving, save/load validation, continuity and user-controlled backup/export; do not invent formats.
- Full cross-system progression from birth through death and successor life.

Exit criteria: all confirmed major systems are functional together, with succession and saved life continuity.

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

Exit criteria: every major Decision 050 system is playable and integrated, the complete life/succession loop and multiple saves pass regression coverage, and the hosted release workflow succeeds.

## Authorization and design-detail gate

Do not start application or gameplay implementation until the project owner explicitly authorizes it. After authorization, resolve material gameplay details as needed, document open questions, and distinguish technical proposals from approved design decisions. The underlying currency identity, formulas/rates/thresholds, business industries, detailed criminal and expedition mechanics, successor eligibility/default order, configurable slot limits and backup formats remain unresolved; do not invent them. Unresolved balance values need not block architecture work when they can safely remain configurable without changing confirmed behavior.
