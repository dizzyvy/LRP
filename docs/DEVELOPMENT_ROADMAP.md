# LRP Development Roadmap

Status: planning baseline

## Execution principles

- Build only from confirmed requirements or explicitly approved implementation choices.
- Establish architecture and test foundations before gameplay content.
- Integrate systems before expanding content volume.
- Keep first-release scope focused on a complete, replayable life from birth through death.
- Defer advanced criminal, survival, travel, business and dynasty mechanics when they are not needed to validate the foundational life simulation.
- All APK builds are GitHub Actions-only.

## Proposed technical architecture

Use a native Android application with Kotlin and Jetpack Compose. Organize code around feature modules and a simulation core that is independent of UI concerns.

Recommended top-level responsibilities:

- `app`: Android composition root, navigation, lifecycle and platform services.
- `core/model`: immutable domain entities, identifiers and enums.
- `core/simulation`: deterministic time progression, life stages, activities, events and cross-system consequences.
- `core/generation`: character, identity, family, household and world generation.
- `core/relationships`: family and social relationship state and interactions.
- `core/finance`: personal, household, asset and future business accounting.
- `core/education`: simplified academic progression and qualifications.
- `core/career`: employment, jobs, promotions and unemployment.
- `core/world`: geography, cities, cost of living and local context.
- `core/save`: versioned schemas, serialization, validation and independent save access.
- `feature/*`: dashboard, timeline, profile, family, relationships, education, work, finances, activities and settings.
- `test-fixtures`: deterministic seeds and shared scenario builders.

Simulation engines should expose phase-based operations against a single world state. Persistence should use versioned application and save schemas. UI state should observe domain state through ViewModels and remain replaceable.

This architecture is a technical proposal, not an approval to alter the master design.

## Milestones

### M0: Repository and delivery readiness

Goal: establish the project baseline before gameplay implementation.

Includes:

- Confirm the Android build toolchain and repository conventions.
- Create the initial Gradle/Android project only if the project owner approves starting implementation.
- Add GitHub Actions for static checks and, if later approved, hosted APK builds.
- Add test conventions and save-schema documentation.
- Resolve first-release scope questions that block foundational implementation.

Exit criteria: source project builds through hosted CI, tests execute, and no local APK setup is required.

### M1: Domain and deterministic simulation foundation

Goal: define and test core life state.

Includes:

- Character identity and the seven visible attributes.
- Life stages and annual aging.
- Independence and age-restricted action rules.
- Contextual event phase.
- Life history records.
- Deterministic randomization hooks.
- Versioned save model.

Exit criteria: a seeded character can age, perform actions, record events and save/restore consistently.

### M2: Character creation and family generation

Goal: implement birth and childhood foundations.

Includes:

- Socioeconomic background selection.
- Real-world birth location and identity foundations.
- Procedural parents and household.
- Complex family structures.
- Siblings and extended family.
- Childhood activities and family interactions.
- Childhood consequences.

Exit criteria: complete, plausible seeded families are generated with valid relationships and stable saves.

### M3: Annual life and cross-system dashboard

Goal: produce the first coherent playable life loop.

Includes:

- Dashboard and chronological timeline.
- Age progression and between-birthday childhood events.
- Activity selection and age restrictions.
- Profile and detailed life history.
- Multiple independent saved lives.
- Health, happiness and attribute effects.

Exit criteria: birth-to-adulthood can be played repeatedly with distinct outcomes and independent saves.

### M4: Foundations for education, work and finance

Goal: integrate adulthood economics and opportunities.

Includes:

- Simplified education progression.
- Basic qualifications and academic outcomes.
- Jobs, requirements, income and employment changes.
- Personal and household finance.
- Savings, debt, taxes and location-aware costs.
- School/career/life-history integration.

Exit criteria: education affects jobs, jobs affect finances, and both affect life events and progression.

### M5: Relationships and family continuity

Goal: complete the social and generational loop.

Includes:

- Friendships and romances.
- Marriage, breakups and divorce.
- Compatibility and conflict as approved.
- Children and parenting.
- Family aging and death.
- Generational successor selection and inheritance foundations.

Exit criteria: a complete life can produce descendants and continue coherently into a successor life.

### M6: World, travel and contextual expansion

Goal: activate regional variation and mobility.

Includes:

- Curated countries and cities.
- Location-based costs and opportunities.
- Domestic travel and relocation.
- Nationality, citizenship and language foundations.
- Regional event weighting.

Exit criteria: location materially affects opportunity and life outcomes without destabilizing the core loop.

### M7: Advanced confirmed systems

Goal: expand mature simulation areas in phases.

Likely independent expansions:

- Criminal operations, reputation and legal processes.
- Underground economy and supply chains.
- Optional survival expeditions.
- Property, vehicles and business operations.
- Health, illness and mortality expansion.
- Additional relationship and mature-content depth.

Each expansion requires its own scope decision, traceability updates and integration tests.

### M8: Integration, content, quality and release readiness

Goal: stabilize the complete experience.

Includes:

- Cross-system consequence testing.
- Repetitive-event and balance review.
- Performance and save-migration testing.
- Accessibility and mobile usability.
- GitHub Actions build validation.
- First-release content thresholds.

Exit criteria: a complete life, multiple saves, succession and the approved advanced scope pass regression coverage.

## First implementation gate

Before gameplay implementation begins, resolve enough of the unresolved design questions to define a minimum playable foundation. Safe technical placeholders may be recorded for future systems, but must not be treated as approved gameplay rules.
