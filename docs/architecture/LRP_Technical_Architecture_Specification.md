# LRP Technical Architecture Specification

## Document control

| Field | Value |
|---|---|
| Document version | 1.0 |
| Status | Approved technical architecture baseline |
| Approval authority | Project owner |
| Approval date | 2026-11-29 |
| Design baseline | LRP Master Game Design Specification 0.5.0 |
| Decision coverage | Decisions 001-064 |
| Date | 2026-11-28 |
| Purpose | Approved technical baseline for subsequent development; implementation authorization is governed separately and later by the project owner's autonomous-development authorization |

The project owner approved this specification on 2026-11-29 as the technical architecture baseline for subsequent development. That approval is limited to the technical architecture and does not change or supersede the master game-design specification or approve unresolved gameplay decisions. The later November 29 implementation authorization does not amend this architecture. In a conflict, the confirmed game-design decision governs.

> Historical clarification: The repository-observation and implementation-authorization language below describes the state and process at the time this document was prepared. A later owner authorization allowed full autonomous implementation and production publication under the safeguards in `.github/copilot-instructions.md`. That later authorization does not amend the approved architecture or answer unresolved gameplay decisions.

### Terminology

- **Confirmed requirement**: a requirement from the master specification or permanent project instructions.
- **Approved technical baseline**: the technical approach approved in this specification. Implementation responsibility and later owner authorization are recorded in `.github/copilot-instructions.md`; this term does not grant permission to change the architecture.
- **Open decision**: a matter not settled by the design baseline and not to be silently decided in code.
- **Implementation detail**: a lower-level choice that may be selected during implementation if it does not change gameplay; record it and test it.

## 1. Authority, scope and repository audit

### 1.1 Authoritative documents

This specification was prepared against the complete current versions of:

- [Master game-design specification](../design/LRP_Master_Game_Design_Specification.md)
- [Copilot instructions](../../.github/copilot-instructions.md)
- [Development roadmap](../DEVELOPMENT_ROADMAP.md)
- [Requirements traceability](../REQUIREMENTS_TRACEABILITY.md)
- [Project status](../PROJECT_STATUS.md)

The master specification is version 0.5.0 and contains Decisions 001-064. Decision 050 requires every listed major gameplay system to be functional and integrated in the first playable release. Milestones can stage delivery, but cannot move a major system beyond that release.

### 1.2 Verified repository facts

Read-only inspection found the following non-Git project files:

```text
.github/copilot-instructions.md
docs/DEVELOPMENT_ROADMAP.md
docs/PROJECT_STATUS.md
docs/REQUIREMENTS_TRACEABILITY.md
docs/architecture/LRP_Technical_Architecture_Specification.md
docs/design/LRP_Master_Game_Design_Specification.md
```

There is no application source, Android project, Gradle configuration, dependency manifest, test suite, GitHub Actions workflow, README, or asset/content data in the inspected workspace. Consequently, no existing code architecture, dependency versions, tests, workflow settings, or content sources can be verified. The roadmap's Kotlin/Jetpack Compose architecture remains an unimplemented proposal; this specification is the approved technical baseline.

No Git operation, source/configuration edit, dependency installation, Android/Gradle command, or APK build was performed during preparation of this architecture specification.

**Current-state clarification:** The repository snapshot above is historical. As of 2026-11-30, the approved module skeleton exists, application source and Room infrastructure are present, and hosted validation is operational. These later implementation facts do not change the approved architecture. Current implementation and verification state belongs in `docs/PROJECT_STATUS.md`, while milestone sequencing belongs in `docs/DEVELOPMENT_ROADMAP.md`.

## 2. Architecture overview

### 2.1 Approved technical baseline

Use a **local-first native Android modular monolith**: Kotlin for application and simulation code, Jetpack Compose for presentation, and pure Kotlin domain/simulation modules without Android dependencies. Keep a single application process and one local persistence boundary. Use modular compile-time boundaries, but do not introduce a remote backend, microservices, real-time multiplayer, or a game engine without a separate approved requirement.

```text
Compose presentation
        |
Application commands, queries and view models
        |
Single simulation coordinator <----> pure Kotlin gameplay system handlers
        |                                      |
        +---------- typed contracts -----------+
        |
Persistence/content ports
        |
Room/SQLite | validated content catalogs | Android user-selected backup files
```

The four architectural layers are:

1. **Domain**: stable IDs, entities, value types, state invariants and domain policies.
2. **Simulation/application**: commands, scheduling, deterministic randomness, transaction orchestration and read projections.
3. **Infrastructure**: local persistence, migrations, content loading, Android lifecycle and backup/import adapters.
4. **Presentation**: accessible Compose screens that render state and dispatch commands.

Subsystems communicate through typed contracts and domain facts coordinated by one simulation coordinator. A subsystem must not directly mutate another subsystem's storage or invoke its concrete implementation. This permits extensive integration while avoiding hidden side effects and circular dependencies.

### 2.2 Alternatives considered

| Alternative | Assessment |
|---|---|
| Flutter/Dart | Can target Android, but conflicts with the approved Kotlin baseline and splits the domain-language/tooling direction. No need for cross-platform delivery is confirmed. |
| Unity/Godot | Adds engine and runtime complexity poorly matched to a text/menu-first life simulation. No 3D or real-time-rendering requirement is established. |
| XML Views | Viable Android UI alternative; Compose is the approved fit for the state-driven, data-heavy screens in this baseline. |
| Cloud-first/backend simulation | Adds connectivity, service, privacy and operational concerns without a confirmed online feature. Local-first best fits independent local lives and personal-use priorities. |
| Full event sourcing | Provides replay/audit benefits, but makes deterministic replay, historical rules and save migration substantially harder. Prefer authoritative current state plus a durable life-history record; do not make a replay log the only save representation. |
| One Gradle module / module per feature | One module can become difficult to enforce boundaries in; one module per small feature creates avoidable build/configuration overhead. Start with the bounded modules below and split only for a demonstrated reason. |

The approved recommendation in section 2.1 is the technical baseline. Alternatives in this table are not selected, and none represents an existing dependency or an approved gameplay decision.

## 3. Module and package boundaries

### 3.1 Approved baseline module layout

```text
:app
  Android entry point, dependency composition, lifecycle and Compose navigation
:core:domain
  Pure Kotlin entities, identifiers, value objects and invariants
:core:contracts
  Commands, query/repository ports, system handler contracts and domain facts
:core:simulation
  Authoritative clock, scheduler, deterministic RNG and simulation coordinator
:game:systems
  Pure Kotlin implementations, organized into gameplay-system packages
:data:local
  Room/SQLite schema, repositories, transactions and database migrations
:data:content
  Bundled content catalog schemas, validation and lookup adapters
:platform:backup
  Android Storage Access Framework adapters for user-controlled backup/restore
```

### 3.2 Package boundaries inside `:game:systems`

Start with packages, not more Gradle modules, for:

```text
character/       identity and character creation
family/          family graph, household and childhood
life/            age, life stage, independence and life transitions
attributes/      seven visible attributes and their effects
education/       school, progression and qualifications
career/          jobs, employment, income and progression
relationships/   family, friendship and romance dimensions
economy/         financial accounts/balances, income/expenses, savings/banking,
                 credit/debt/loans/interest, ledger/monetary transactions and financial rules,
                 taxes/regional taxation, inflation/economic conditions, property/real estate,
                 investments/assets, business finance/profitability/risk and regional
                 wages/prices/living costs/purchasing power
business/        ownership, employees, operating obligations, business operations and performance
crime/           criminal activities/reputation, businesses/operations, suppliers, customers,
                 transactions, inventory, gangs, organizations, territory and rivalries
justice/         law-enforcement cases, investigations, arrests, courts/trials, sentences,
                 legal outcomes, prison/incarceration and justice consequences
world/           countries, cities and location context
travel/          travel, relocation and associated consequences
survival/        optional Oregon Trail-inspired short contained expeditions and longer journeys;
                 planning/routes; expedition inventory/resources and consumption (food, water,
                 equipment and other supplies); weather/environmental exposure; encounter/event
                 state and cumulative outcomes, with illness/injuries integrated through health
health/          lifestyle, medical care, serious events and mortality
events/          contextual event selection, chains and repetition controls
succession/      eligibility, player choice, default rule and inheritance
```

Compose screens initially live in `:app`, grouped under `ui/dashboard`, `timeline`, `profile`, `family`, `relationships`, `education`, `work`, `finances`, `business`, `crime`, `justice`, `travel`, `survival`, `health`, `history`, `saves` and shared navigation/components.

### 3.3 Dependency rules

| Module | May depend on | Must not depend on |
|---|---|---|
| `:core:domain` | Standard Kotlin | Android, Compose, Room, UI, concrete systems |
| `:core:contracts` | `:core:domain` | Android, Compose, concrete database/system implementations |
| `:core:simulation` | `:core:domain`, `:core:contracts` | Android, Compose, concrete persistence |
| `:game:systems` | `:core:domain`, `:core:contracts` | Android, Compose, database implementation, other system implementations |
| `:data:local` | `:core:domain`, `:core:contracts` | UI and gameplay-policy ownership |
| `:data:content` | `:core:domain`, `:core:contracts` | UI and mutable save ownership |
| `:platform:backup` | `:core:contracts` plus Android APIs | Gameplay rules |
| `:app` | All interfaces and implementations it composes | Owning domain rules or bypassing the coordinator |

The application composition root registers all system handlers and infrastructure adapters. `:core:simulation` depends on handler contracts rather than concrete system modules; `:game:systems` implements those contracts. This prevents a coordinator/system dependency cycle.

**Implementation configuration status:** Kotlin, Compose, Room and the module boundaries are specified by this approved baseline, and the current project pins concrete SDK levels and dependency versions. Lower-level implementation choices may be made autonomously when they remain reversible and do not change gameplay, saving guarantees or user-data behavior. If later evidence justifies splitting `:game:systems`, extract a subsystem only when its contract and ownership are stable.

## 4. Domain model and content architecture

### 4.1 Aggregate and identity

Each playable life has a stable, opaque `lifeId` and a `LifeState` root. Characters, relationships, businesses, events, accounts, scheduled items and content references have stable typed IDs; names and collection order are never entity keys. All mutable records carry or resolve to one `lifeId`, and repository APIs require that ID to prevent cross-save access.

The conceptual `LifeState` includes:

- World clock and calendar-policy version.
- Playable character, its identity, current life status, seven attributes and location.
- Individually identified family and other modeled people.
- Family/household edges, relationships and relationship histories.
- Education, qualifications, job/employment and career progression.
- Personal/household financial accounts and balances; income, expenses, savings and banking; credit, debt, loans and interest; taxes and regional taxation; inflation and economic conditions; property/real estate; investments/assets; business finances, profitability and financial risk; regional wages, prices, living costs and purchasing power.
- Business ownership, employees, operating obligations, operations and performance. Business monetary effects are represented by economy-owned accounts and ledger postings, not a second financial ledger.
- Criminal activities, businesses/operations, reputation, inventories, transactions, supplier/customer networks, gangs, territory, rivalries and organizations.
- Law-enforcement cases, investigations, arrests, court proceedings, trials, sentences, legal outcomes, prison/incarceration and justice consequences.
- Travel/relocation and optional survival expedition state: expedition type and phase, planning
  and route, carried supplies/resource inventory (food, water, equipment and other supplies) and
  consumption, weather/environmental exposure, encounter/event references, health effects and
  cumulative outcomes.
- Health, medical care, serious health events and mortality context.
- Pending scheduled events, active event chains, decisions and life-history entries.
- Succession eligibility/selection and generational/inheritance history.
- Random-stream state and content/rules versions needed to continue deterministically.

Family edges, social/romantic relationships, business roles and criminal-network links are distinct records. One person may participate in several without duplicating identity. Relationship dimensions remain independent. Store directional relationship state where actor-to-target sentiment can differ; exact formulas and compatibility rules remain open.

### 4.2 Static content versus mutable state

Static, versioned catalogs define countries/cities, name-generation data, occupations, qualifications, business industries, regional wage/price/living-cost/tax inputs, economic and market-condition data, activity templates, event templates, expedition encounter templates and environmental/weather content, and other reusable content. Mutable per-life state stores generated identities, current circumstances, outcomes, decisions and history. Static content is not copied into every save except where the generated value itself must persist (for example, a generated name or a resolved starting circumstance).

Every content item uses a stable namespaced ID. A catalog manifest records schema version, content-set version, item IDs, validation result and provenance/license metadata. Validation rejects duplicate IDs, malformed fields, invalid ranges, missing required references and unsupported schema versions before content is used.

Adding content is an additive, reviewed change with tests and provenance/license evidence. A save records content-set/rules versions and retains generated values needed to interpret the life. If an existing reference is removed or changed incompatibly, use an explicit migration or retain compatible content; do not silently substitute a different occupation, location, rule or event. Unknown or invalid content must produce an explicit compatibility error or recoverable import report.

No external dataset or license has been identified or verified. Country/city, name, economic and other content sources require separate research, rights review and project-owner approval.

### 4.3 Current state and durable life history

Separate mutable current gameplay state from durable historical records. Current state answers questions such as a character's present relationship dimensions, job, location, health, assets or business ownership. A life-history entry records a consequential occurrence at its simulated time, the relevant people/systems, and the decision or outcome that produced it. Updating current state must not rewrite earlier history.

History should retain, where applicable, deaths and major health events; relationship beginnings, significant changes and endings; births and family changes; education and career milestones; business creation, ownership changes, success and failure; criminal activities, investigations, arrests, court outcomes and imprisonment; major financial and property events; relocation and significant travel; expedition choices, resource consumption, environmental exposure, illness/injury, encounters and outcomes; succession, inheritance and generational transitions; and important player decisions with their consequences.

Historical entries are durable and append-only in ordinary gameplay. If an entry is proven erroneous, correction is an explicit, controlled operation that preserves the original record and records the correction, reason and link to the affected entry. It is not an ordinary state update or routine deletion. The correction policy and any user-facing presentation remain implementation details to design.

## 5. NPC and population simulation tiers

Simulation fidelity is an architectural parameter. The tiers below are recommended boundaries, not permission to omit confirmed family behavior. Update frequency is driven by due events and the authoritative clock, not arbitrary per-frame polling.

| Tier | Information retained | Simulation and update triggers | Entry/exit and continuity |
|---|---|---|---|
| **1. Playable character** | Complete identity, family/social links, attributes, education/career, finances/assets, businesses/crime participation, location, health, event history and decisions. | Full command validation and all applicable scheduled events. Immediate updates for player actions; due daily/monthly/annual or event-driven systems as their approved rules require. | Created at birth and remains Tier 1 for the playable generation. On death, succession creates the next playable generation without erasing prior history. |
| **2. Family and important relationships** | Individual identity, family edges, age/life stage, circumstances, meaningful relationships, location, relevant education/work/health/events and their own life/death history. | Individual actions and relationship events resolve immediately when involved. Scheduled life events and age progression are processed at due instants; annual progression must not leave family members frozen. When elapsed time is advanced in a batch, catch up each member’s due events deterministically. | Known family members remain individualized, meaningful people; they are not demoted to static profile records or an inactive tier merely for performance. Moving away or becoming less central does not erase relationships or history. |
| **3. Active business, economic and criminal participants** | Individual identity plus relevant employment, account/asset, business role, inventory, supplier/customer, organization, territory, legal and relationship state. | Detailed processing on transactions, payroll/accounting periods, operations, investigations, travel, conflicts and other scheduled events that affect the participant. | Promote when a person becomes a relevant owner, employee, customer, supplier, associate, gang member, witness or case participant. When no longer active, retain their individual record and history; only non-family individuals may be candidates for background aggregation under the approved policy. |
| **4. Background population** | Aggregated cohort/population measures required for local wages, prices, opportunity, employment, culture, laws and economic conditions. Any previously individualized NPC retains an archived individual record under its stable ID; it is never reduced to a cohort statistic alone. | Cohort updates on relevant regional/economic periods and when a local action queries or changes that context. Do not iterate every background person for every event. | Promote a person when directly encountered or made relevant. Create a stable identity from the cohort only when this is the first individual record; otherwise restore the archived person and catch up applicable changes. Demotion preserves individual history/state; family members are not eligible for this tier. |

The exact composition of “important relationships,” independent-NPC detail, cohort sizes and update cadence requires profiling and design review. At minimum, all modeled family members continue to age, have meaningful circumstances and relationships, experience relevant events and be subject to death and continuity as required by the master specification. Event-driven catch-up and indexed schedules maintain this without scanning all people at every time step.

Tier membership describes simulation fidelity, not mutually exclusive identity or subsystem participation. A family member who becomes an active business or criminal participant retains all Tier 2 family/life processing and receives Tier 3 detail for the relevant systems. Family members are never demoted to aggregated simulation.

For any non-family NPC moving between individualized and aggregated simulation, promotion/demotion changes update strategy, not identity or history. Preserve the stable person ID and historical record, along with relevant family connections, relationships, employment, finances, assets, decisions, life events and other accumulated circumstances. An established NPC must never be regenerated as a new person. Aggregated simulation may update cohort-level background conditions, but must not overwrite an individual's archived state. Keep a versioned, time-stamped aggregate-change/catch-up record and the individual's last processed point; when the person becomes individually relevant again, deterministically apply applicable changes to their preserved state and restore their accumulated circumstances. If an effect cannot be reconstructed without losing individual meaning, retain that individual's state at the necessary fidelity instead of aggregating it. Performance optimization must never erase or contradict established character history.

## 6. Simulation engine, time and events

### 6.1 Authoritative clock

One `SimulationClock` owns simulated time for a life. It exposes a monotonically ordered `SimulationInstant` (calendar date plus deterministic within-date ordering) and a versioned calendar policy. All systems use this clock; no subsystem maintains an independent advancing calendar.

The player begins at birth and age zero. Age is derived from date of birth and the world date, not from an unrelated counter. Birthday and age-boundary transitions are scheduled events. The five confirmed ranges are infancy 0-2, childhood 3-11, adolescence 12-17, adulthood 18-64 and old age 65+. Tests must cover each boundary exactly.

Annual progression remains the main life-cycle action, but it does not imply that every action consumes a year or every system updates once a year. Activities declare a typed cost: elapsed simulation time, an opportunity/action allowance, a resource cost, or a combination. The exact cost and availability rules are per-activity design details and remain unresolved.

### 6.2 Schedules and time scales

Store scheduled work as typed, serializable entries with stable `scheduleId`, owner/entity ID, due instant, event kind, priority class, sequence/tie-break ID and validity token/version. The engine supports:

- Daily or day-level processes where required, such as travel/survival progress and applicable transactions.
- Monthly or other recurring operational periods where required, such as business accounting.
- Annual age/life progression and other approved year-boundary systems.
- Event-driven one-off and recurring processes for relationships, investigations, legal cases, education and other systems.

These are supported scheduling scales, not a decision that each subsystem must update at a particular frequency. The exact calendar, time quantum, business periods, transaction cadence and activity costs are open until designed.

### 6.3 Command and transaction lifecycle

A player action is a typed command with a stable unique command ID scoped to a `lifeId`. A durable per-life command journal distinguishes **attempted**, **in-progress** and **committed** commands. An ID is bound to its command payload and cannot be reused for a different action. Successfully committed IDs and sufficient result/receipt information, including the resulting committed revision, are durably recorded.

The coordinator first checks the journal. If the ID is already committed, it returns the recorded outcome without applying the command again. If it is attempted or in progress, it reconciles or recovers that same command rather than starting a duplicate execution. A rejected or failed command is not reported as committed. The lifecycle is:

1. Record a new command as attempted and validate its identity, eligibility, resources, location and preconditions against the selected committed revision.
2. Record it as in progress once accepted, then build transaction-local working state and deterministic random context from the base revision.
3. Calculate approved time/opportunity/resource costs; determine all due scheduled work; order and resolve events using section 6.4; apply system handlers, cross-system outcomes and schedule changes.
4. Validate global invariants and prepare consequential decisions/history and the complete result receipt.
5. Persist recovery progress, when needed, as internal per-life/per-command information using bounded persistence operations. It is never a player-visible life revision.
6. In a short final commit operation, confirm the base revision is still current and atomically persist the new state, pending schedules, history, committed revision and command receipt/status before acknowledging success.

The command lifecycle distinguishes these concepts:

1. **Committed revision:** The durable, authoritative, player-visible state after a successfully completed transaction, including its schedules, consequential history and revision metadata.
2. **Recovery checkpoint:** Internal progress for deterministic resumption or rollback of interrupted processing. It is scoped to the `lifeId`, command ID and base revision and is not a player-visible save or committed life revision.
3. **Manual save:** A player-controlled save operation described in section 8.3. It validates and durably writes the latest committed revision; it is not an internal recovery checkpoint.

Do not hold a database write transaction open while simulating a lengthy multi-year command. A process interruption must never expose or acknowledge a partially advanced life as successful. Recovery either deterministically resumes from a validated checkpoint or restores the previous committed revision. If rollback is required, record an explicit terminal non-committed outcome for that command ID; a later player retry is a new command and cannot reuse the old ID for a different payload. If the command had already committed but its response was lost, retry returns its durable receipt and does not apply its effects again. Attempted, in-progress and committed states remain distinguishable through recovery; only the final atomic commit makes new game state visible. Recovery data must not change, overwrite or expose another save slot or life.

### 6.4 Ordering, interruption, cancellation and invalidation

For events at the same instant, use a stable ordering tuple:

```text
(due instant, approved priority class, system phase, stable sequence/tie-break ID)
```

Priority classes and system phases are explicit and versioned, not determined by hash-map iteration, UI order or asynchronous thread timing. At each event, re-check preconditions against the latest working state in the current transaction. If an earlier event makes a later event ineligible, mark the later event invalidated with a reason; do not apply stale consequences. Cancellation increments/invalidates the schedule token so obsolete queued copies cannot fire. Recurring events calculate their next due instant only after successful handling.

Commands can return explicit outcomes such as completed, rejected, interrupted-needs-player-choice, cancelled or failed. Interruptions do not silently consume time or resources. Exact gameplay precedence for simultaneous death, legal, relationship, business and player-choice outcomes is unresolved and must be specified before it can affect behavior. The engine guarantees deterministic resolution once that policy is approved.

### 6.5 Randomness and event chains

Inject a deterministic random provider. Derive or persist independent streams from life ID, ruleset version, command/event identity and system key so unrelated subsystem additions do not unnecessarily change every later roll. Persist the state needed to resume a save. Identical state, command, content/rules version and random state must reproduce identical results.

Event templates are static content; selected event instances and delayed consequences are per-life state. Selection considers the approved context (age, location, wealth, family, relationships, education, career, crime and relevant history), frequency controls, prior events and chain prerequisites. Each chain has stable IDs, explicit state and due conditions. Repetition protection and contextual probabilities are required; rates and detailed selection formulas remain open.

**Technical proposal:** use an in-process priority queue for active scheduling and persist its canonical schedule entries with the life. Rebuild the queue from persisted entries on load. Do not use wall-clock/background Android execution to advance a life unless a future confirmed requirement explicitly introduces real-time simulation.

## 7. Gameplay system ownership and integration

| System | Owns | Integrates through coordinator/contracts with |
|---|---|---|
| Character generation and identity | Identity, birth circumstances, attributes and generated starting state | Family, socioeconomic background, world/content and life history |
| Family and childhood | Family/household graph, parenting context, childhood activity and family life events | Relationships, education, time, events, finances and succession |
| Life stages and activities | Age/stage, independence, eligibility and activity-cost contract | Clock, every activity system and events |
| Education | Attendance, progression, qualifications and education outcomes | Age/activity rules, location, family and careers |
| Careers and employment | Job state, requirements, progression and employment outcomes | Qualifications, local conditions, businesses, finances and events |
| Relationships | Family/friend/romance edges and five independent dimensions | Family, activities, events, location, crime and succession |
| Economy and personal finance | Financial accounts and balances, ledger entries, monetary transactions and financial rules; income, expenses, savings/banking, credit/debt/loans/interest, taxes/regional taxation, inflation/economic conditions, property/real estate, investments/assets, business finances/profitability/risk and regional wages/prices/living costs/purchasing power | Careers, business, crime, justice, location/market inputs, family circumstances, events and saving |
| Business | Ownership, management, employees, operating obligations, business operations and performance; profitability metrics derived from economy-owned postings | Economy, employment, relationships, regional economic/market conditions and events |
| Crime | Criminal activities and reputation, criminal businesses/operations, suppliers/supply networks, customers, transactions, inventory, gangs/organizations, territory, rivalries and organized-crime state | Economy, relationships, world/location, business and justice |
| Law enforcement and justice | Law-enforcement cases and investigations, arrests, court proceedings/trials, sentences, legal outcomes and prison/incarceration state | Crime, economy, time, world/location, relationships, health, events and life history |
| Geography/travel/relocation | Place references, route/travel/relocation transitions, local context and environmental/weather information | Economy, family/relationships, opportunity, laws, survival and events |
| Survival | Optional Oregon Trail-inspired expedition sessions, short/long journey phase, planning/routes, expedition-specific inventory and supplies (including food, water and equipment), resource consumption, environmental exposure, encounter context and cumulative outcomes | Clock/time costs, world geography/environment, travel, economy, health, contextual events and durable life history |
| Health/mortality | Health conditions, including illness and injury, lifestyle, care, serious events and mortality outcomes | Age, finances, relationships, survival, events, death and succession |
| Contextual events | Eligibility/context evaluation, encounter/event selection, event instance and chain state | Read-only context from systems including survival; effects dispatched as typed outcomes to owning systems |
| Succession/inheritance | Eligibility evaluation, player choice/default policy and generation transition | Family, assets, relationships, history, life state and save management |
| Save management | Independent life IDs/slots, persistence, migrations and import/export coordination | All authoritative state through repository contracts |

Data ownership remains single-writer per command transaction. Employment emits an income fact; the economy owns the account balance and ledger entry. Business owns operations and performance; it emits typed financial facts, and the economy applies resulting monetary transactions. Crime owns criminal reputation, networks, inventory and operations; justice owns investigations, cases and legal outcomes. Criminal or justice-related monetary effects are posted only by the economy. Regional economic conditions and market inputs are exposed through contracts and influence the economy's financial rules and business calculations. Events and the simulation coordinator route explicit typed contracts/outcomes; no system writes another system's state directly.

Each system that produces a consequential occurrence emits a typed history fact for durable recording in the same committed transaction as the state change. Current system state remains mutable; historical facts are not rewritten when that state later changes. This includes relevant health/death, relationship, birth/family, education/career, business, criminal/justice, financial/property, travel/relocation, expedition decisions/resource use/environmental exposure/illness/injury/encounters, succession/inheritance and player-decision outcomes.

This dependency structure supports all Decision 050 systems in the first playable release. Milestones are implementation order only; there are no “future release” placeholders for a confirmed major system.

## 8. Persistence, save slots and backup

### 8.1 Recommended persistence model

Use Android Room/SQLite as the local transactional store in accordance with the approved baseline. A practical hybrid is:

- Relational save index/slot metadata and lightweight dashboard summaries.
- A versioned canonical simulation snapshot per `lifeId`, containing all mutable current state, pending schedules, random state and content/rules references.
- Indexed, durable life-history/decision entries for timeline paging and search. Treat ordinary gameplay history as append-only; do not overwrite or delete an old entry when current state changes.
- A durable per-life command journal and internal recovery metadata, separate from player-visible life history and manual saves. It records attempted/in-progress status and, on commit, the command ID, resulting revision and sufficient outcome receipt for retry deduplication.
- Static, versioned content catalogs stored separately from per-life state.

The snapshot holds mutable current state; the history records hold durable consequential events, decisions and outcomes. Attempt/in-progress journal updates and recovery checkpoints may be persisted separately from the visible revision, but remain internal and isolated by `lifeId` and command ID. The final command receipt/status, snapshot changes, schedule changes, history additions/indexes and committed revision are written atomically. If final commit fails, the previous revision and history remain authoritative; a command is acknowledged as successful only after this commit. This design does not require holding a database write transaction open during simulation. An explicit historical correction, if ever supported, must preserve the original entry and add an auditable correction rather than silently rewriting it. The application may keep one active life hydrated in memory; other save lives remain isolated and are loaded only when selected.

### 8.2 Save identities, slots and isolation

Each life has a stable `lifeId`; slot configuration refers to a life and never makes one save's child rows visible to another. Repository calls for game state, command journal and recovery metadata require `lifeId`; command IDs are unique within that life and cannot be used to affect another slot. Enforce foreign keys/composite keys and test every mutation across two concurrent test lives. Slot counts, limits and storage quotas are configurable implementation parameters, not invented constants. If storage is unavailable or full, preserve the last committed save, report the error and do not claim the pending action was saved.

### 8.3 Autosave, manual save and interrupted operations

Autosave occurs atomically as part of each successfully committed simulation command/time-advance transaction. **Manual save** is a separate player-controlled operation that validates and durably writes the latest committed revision to its configured save slot, with success or failure surfaced explicitly. It does not advance simulation, commit an in-progress command or create/use an internal recovery checkpoint; whether the UI also offers a distinct named copy remains an implementation/design detail. Autosave on Android lifecycle pause can flush already-committed work, but must not be the only durability mechanism. No life time passes merely because the Android process was paused.

Serialize command processing per life and use the durable command journal and committed revision to prevent races and duplicate submission across taps, crashes, restarts or lost responses. A process termination before final commit leaves the prior revision authoritative; a committed command retry returns its stored receipt. On startup, reconcile attempted/in-progress commands using a valid recovery checkpoint or restore the prior committed revision and persist an explicit non-committed terminal outcome for the interrupted command. Validate database integrity and the latest committed revision; surface recovery choices for detected damage rather than silently resetting or overwriting.

### 8.4 Versioning, migration, export and restore

Track distinct versions for database schema, snapshot schema, simulation rules and content set. Migrations are ordered, tested against real historical fixtures, and preserve unresolved values rather than inventing defaults. If a save references unavailable content or an unsupported future version, mark it incompatible and preserve the original bytes/state for recovery.

User-controlled backup/export and restore use an Android Storage Access Framework adapter, not an assumed filesystem path or cloud service. Import is staged into a temporary area, then validated for format/version, integrity, stable IDs, cross-record references, family graph and save invariants before becoming a selectable life. Export captures a consistent committed snapshot. Never overwrite another life or slot without presenting the affected save and receiving explicit confirmation.

**Open decisions:** number of slots and storage limits; export package/file format; encryption requirements; duplicate/import behavior; overwrite policy; compatibility support window; detailed recovery UI. A manifest-plus-compressed-state package is only a candidate, not an approved format.

## 9. Data-driven content and licensing

Content records should have stable namespaced IDs, schema versions and explicit references. Validation runs before a content set is loaded and checks required fields, unique IDs, ranges, relationships, missing references and supported versions. Content changes are reviewed and tested like code; a content item is not silently removed or reinterpreted if a save depends on it.

Each content item or bundled dataset should carry provenance: origin/author, acquisition date, license/permission evidence, modifications and applicable attribution. No real-world dataset, name list, economic source, or license is currently present or verified. The project must select and approve sources before adding them. If later user-created content is supported, it must be validated and isolated from trusted application data; mod support is not presently a confirmed requirement.

## 10. User-interface architecture

Use Compose with unidirectional data flow:

```text
Repository/query projection -> ViewModel -> immutable screen state -> Compose
Compose user action -> typed command -> application/coordinator -> committed state
```

The UI never owns simulation rules, time costs, economy calculations, event probabilities or save serialization. View models expose loading, content, empty, rejected, interrupted and persistence-error states explicitly. Dashboard/timeline projections read committed state and paged life-history entries.

Required screen areas include:

- Dashboard and chronological timeline.
- Character identity/profile and seven visible attributes.
- Family, childhood, friendship and romantic relationships.
- Education, qualifications, employment and career.
- Personal/household finances, economy, assets and businesses.
- Criminal activities, networks, gangs, territory, rivalries and justice cases.
- Geography, travel, relocation and optional expeditions.
- Health, serious events, aging, mortality and life history.
- Contextual event and activity screens.
- Independent save-slot selection, manual saving, backup/restore and settings.

The timeline and life-history screens read durable historical entries, not a reconstruction from current mutable state. A later change to a relationship, job, business, health state or other current value must not alter what the player previously experienced. Preserve the classic text-based/menu-driven presentation. Use contextual actions, readable typography, accessible semantics, predictable back navigation and lazy/paginated lists for long histories. Screen layouts and exact navigation hierarchy remain open per the design specification.

## 11. Testing, reliability and measurable acceptance

No test code or test tooling currently exists. Tests should be designed with deterministic fixtures and run in GitHub Actions. Test pure domain/simulation modules independently from Android, then cover persistence and UI integration.

### 11.1 Test layers

1. **Domain/unit tests:** identity constraints, family graph validity, life-stage transitions, attribute scale/change invariants, relationship dimensions, ledger rules, eligibility and system-specific state transitions.
2. **Clock/scheduler tests:** daily/monthly/annual and event-triggered items, same-instant ordering, stale-event invalidation, cancellation, recurrence, interruptions and deterministic catch-up.
3. **Deterministic scenario tests:** fixed seeds across childhood, education, jobs, relationships, finances, business, crime, travel/survival, health, death and successor life.
4. **Cross-system integration tests:** jobs and business operations post correct owned ledger events; location affects regional context; crime links transactions/inventory/organizations/justice; relationships and events produce consistent outcomes.
5. **Persistence tests:** command atomicity, autosave/manual save, two-life isolation, round trip of every state area, database and snapshot migrations, interrupted write, corrupt/incompatible save and restore validation.
6. **Content tests:** stable/unique IDs, schema validation, missing references, version compatibility and provenance metadata.
7. **UI/accessibility tests:** navigation, dashboard/timeline, contextual screens, save flows, accessibility semantics and surfaced errors.
8. **Long-run/performance tests:** life advancement, family generations, active networks, large histories, schedule throughput, serialization and memory.

### 11.2 Acceptance criteria

The following are measurable without inventing gameplay balance:

- Stage-boundary tests cover ages 0, 2, 3, 11, 12, 17, 18, 64 and 65 and adjacent transitions.
- Same initial state, command, seed, content version and rules version produces identical simulation results.
- Simultaneous-event tests prove stable ordering and that invalidated events have no stale effects.
- A command either commits all of its state/history/schedule changes or reports failure with the previous revision intact.
- A command committed immediately before a simulated lost response or process restart is retried using the same ID; the stored receipt is returned and no state, history, schedule or financial consequence is applied twice. Test attempted/in-progress recovery, invalid checkpoints and command-ID reuse with a different payload.
- Mutating, saving, restoring or deleting one life never changes another life; verify with at least two independent fixtures.
- Round-trip tests preserve character, family, relationships, finances/assets, location, decisions, events and generational history.
- Updating mutable current state never rewrites an earlier consequential life-history entry. Any explicit correction preserves the original and records an auditable correction; migrations retain both.
- Tests explicitly cover all major Decision 050 systems and at least one cross-system consequence per major system before the first playable release.
- Decision 056 tests ensure amounts are displayed using the confirmed dollar-denominated convention while neither model nor output labels the underlying identity as USD, CAD or another national currency. Exact symbol/format details remain open.
- Decision 063 tests player selection among eligible children and the configured default behavior once approved; no eldest-child assumption is hard-coded.
- Decision 064 tests multiple configured independent lives plus autosave, manual save and validated user export/restore, without hard-coded unapproved slot limits/formats.
- Invalid content and incompatible/corrupt saves are detected and surfaced; valid source saves remain recoverable.

No numerical response-time, memory or save-size budget can be justified without a selected device range and representative content scale. Before release, benchmark on owner-approved low/mid-range Android devices, record p50/p95 command and save latency, peak memory, event throughput, database size and load time, then approve explicit budgets and regression thresholds.

## 12. Performance and memory strategy

- Load the selected life only; query other save summaries without hydrating their complete state.
- Use indexed stable IDs, per-life database keys, paged history and bounded UI lists.
- Schedule only due/relevant entities instead of scanning all NPCs and all systems on every tick.
- Keep all family members individualized and meaningfully progressing; reduce cost through event-driven catch-up and batched deterministic calculations, not by turning family into static records.
- Use aggregate background-population cohorts and promote specific people when they become active; preserve state and stable IDs during promotion/demotion.
- Separate immutable content catalogs from mutable life state and cache only hot reference data.
- Avoid deep-copying the full graph for every activity; use a transaction-local state builder/copy-on-write strategy, while keeping committed state atomic and deterministic.
- Page large timeline and relationship collections. Profile realistic worst-case families, business/criminal networks, event chains and generational saves before optimizing.
- Avoid parallel state mutation until deterministic ordering and data ownership are proven; concurrency must not make outcomes seed/order dependent.

Tier frequencies, supported population size, storage budget and minimum device profile remain performance/design parameters. Measure them; do not invent threshold numbers in advance.

## 13. Development workflow and CI/release architecture

### 13.1 Primary agent and authorization boundaries

Use one continuous primary GitHub Copilot Agent as the sequential development orchestrator; do not assume paid multi-agent or parallel-agent functionality. Before a substantial implementation task, it reads the Copilot instructions, master specification, relevant traceability rows, roadmap and project status. It works in coherent vertical slices and maintains milestone checkpoints, tests and documentation.

The project owner has authorized continuous autonomous implementation and production publication under the safeguards in `.github/copilot-instructions.md`. Routine implementation, commits, pushes, merges, hosted validation, debugging, refactoring and documentation synchronization proceed autonomously. The master specification's ChatGPT advisory/design-review role remains distinct from the Copilot implementation role.

For each authorized work slice, the primary agent should:

1. Map work to confirmed decisions, milestone and acceptance tests.
2. Record open design issues; never translate unresolved gameplay into an unreviewed assumption.
3. Implement owned domain behavior, coordinator integration, persistence and UI where relevant.
4. Run relevant tests and static checks; investigate failures and preserve existing user work.
5. Review save compatibility and update roadmap, traceability and status at milestone/checkpoint boundaries.
6. Request human approval only for gameplay-changing choices, approved-architecture changes, destructive operations, repository-security changes, major infrastructure changes or production publication when release acceptance is not met.

### 13.2 GitHub Actions proposal

Historical workflow proposal: this document originally described workflows that did not yet exist. The repository now contains hosted validation and debug-APK workflows. Preserve their quick/full behavior and hosted-only build policy; do not replace or redesign them for ordinary documentation or architecture cleanup.

| Workflow | Trigger and purpose | Required controls |
|---|---|---|
| Validation | Pull request/update validation: formatting/static checks, pure JVM unit tests, persistence/migration tests and hosted Android integration/UI tests where appropriate | Least-privilege token permissions, visible failure logs, reproducible dependency resolution; does not publish releases |
| APK artifact/release | Explicitly gated/manual GitHub-hosted run for APK creation; release publication is a separate approved step | Hosted runner only; protect signing secrets; avoid exposing signing material to untrusted PRs; retain artifacts according to approved policy; human approval before publication |

No local APK build or local Android/Gradle APK pipeline is allowed. UI/instrumentation workflows that generate test APKs must also run on hosted GitHub Actions runners. Workflow triggers, runner image, toolchain versions, signing, artifact retention and publication policy need approval/configuration later. Do not create workflows as part of this architecture-document task.

## 14. Proposed implementation roadmap

All milestones below are pre-first-playable milestones. M8 is a release-readiness gate, not permission to defer any Decision 050 system beyond the first playable release.

### M0 - Project and delivery foundation

- **Objective:** Establish the approved Android/tooling and automation foundation after explicit implementation authorization.
- **Systems/modules:** `:app`, all module skeletons, CI/release workflow.
- **Dependencies:** Separate project-owner implementation authorization; supported SDK/toolchain selection consistent with this approved architecture baseline.
- **Deliverables:** Android project, dependency/module rules, test conventions, hosted Actions validation and gated APK artifact workflow.
- **Tests:** Verify workflow permissions/triggers; compile/test a non-game skeleton in CI; prove APK artifacts are produced only on hosted runners.
- **Exit criteria:** Reproducible hosted CI; documented toolchain; no local APK setup required.
- **Risks/open:** SDK/minimum device policy, dependency versions, signing/publication policy.

### M1 - Domain, clock, simulation and persistence foundation

- **Objective:** Create contracts that every system can use without circular dependencies.
- **Systems/modules:** `:core:domain`, `:core:contracts`, `:core:simulation`, `:data:local`.
- **Dependencies:** M0; approved calendar/time and persistence approach.
- **Deliverables:** Stable IDs, life/save model, authoritative clock, schedule contracts, command transaction and durable command journal/receipts, deterministic RNG, event/history contracts, isolated life IDs, recovery checkpoint semantics and versioned persistence skeleton.
- **Tests:** Stage boundaries, ordering, invalidation, deterministic replay, atomic rollback, duplicate command after restart/lost response, attempted/in-progress recovery, two-save isolation and empty-state round trip.
- **Exit criteria:** Deterministic engine can apply and atomically persist a representative command and time advance.
- **Risks/open:** Calendar/time quantum, same-instant gameplay priorities, ruleset/save versioning.

### M2 - Character, family, childhood and initial world/content

- **Objective:** Generate a coherent life from birth and meaningful family circumstances.
- **Systems/modules:** `character`, `family`, `life`, `attributes`, initial `world`/`data:content`.
- **Dependencies:** M1; selected lawful/usable content sources.
- **Deliverables:** Detailed identity, all seven socioeconomic backgrounds, family graph, birth/childhood, initial countries/cities across every continent, life stages and named content schemas.
- **Tests:** Seeded generation, cultural/location consistency rules, all family structures, parental/household cases, family-member aging and event catch-up.
- **Exit criteria:** A new age-zero life and family can be generated, progressed and saved without static/deactivated family members.
- **Risks/open:** Regional/name data licensing, citizenship exceptions, category distributions and NPC detail policy.

### M3 - Education, careers, finance, economy and businesses

- **Objective:** Deliver functional linked opportunity and financial/business systems.
- **Systems/modules:** `education`, `career`, `economy`, `business`, regional `world` data.
- **Dependencies:** M1-M2; unresolved mechanics must remain configurable where safe.
- **Deliverables:** Qualifications and jobs; personal/household income, expenses, savings and banking; credit/debt, loans and interest; taxes and regional taxation; inflation and wider economic conditions; property/real estate; investments/assets; business finances, profitability and financial risk; regional wages, prices, living costs and purchasing power; functional businesses with employees and complex operations.
- **Tests:** Qualification-to-employment; account/ledger invariants; income/expense, savings/banking, credit/debt, loan/interest and tax postings; inflation/property/investment/business-finance scenarios; regional market variation; personal financial-decision scenarios that verify economy-owned ledger postings, resulting balances and related durable history remain consistent; business payroll, revenue/profitability and risk integration; growth/failure and save round trips. Exact formulas, rates and currency identity remain unresolved.
- **Exit criteria:** Education/work/business produce meaningful cross-system financial consequences in a life.
- **Risks/open:** Currency identity/precision/formatting, tax/interest/inflation rules, industry list and market formulas.

### M4 - Family, friendships and romance

- **Objective:** Make family and social relationships persistent, multi-dimensional systems.
- **Systems/modules:** `relationships`, `family`, `events`, relevant UI packages.
- **Dependencies:** M1-M2; M3 financial integrations where needed.
- **Deliverables:** Independent affection/trust/loyalty/attraction/resentment dimensions, family/friend/romance histories, interactions, conflict/support and relationship consequences.
- **Tests:** Dimension independence, relationship asymmetry, family continuity, event interactions and relocation persistence.
- **Exit criteria:** Relationship changes affect choices/events and survive save/load and generational continuity.
- **Risks/open:** Scales, compatibility, activity costs and relationship-specific balance.

### M5 - Criminal economy and justice

- **Objective:** Deliver integrated first-release criminal play, not disconnected crime placeholders.
- **Systems/modules:** `crime/`, `justice/`, `business/`, `economy/`, `relationships/`, `world/`, `events/` packages inside `:game:systems`.
- **Dependencies:** M1, M3, M4 and world/location foundations from M2.
- **Deliverables:** Criminal activities, reputation, businesses and operations; suppliers/supply networks, customers, transactions and inventory; gangs/organizations, territory, rivalries and organized crime; law-enforcement investigations/cases, arrests, trials/courts, sentences, prison and consequences. Economy owns all associated monetary postings.
- **Tests:** Criminal business/operational and transaction/inventory consistency; supplier/customer networks, organization/territory/reputation state; economy-owned financial postings; investigation scheduling, arrests, court/trial, sentence and prison consequences; cross-system integration with finances/assets, relationships and geography.
- **Exit criteria:** Criminal choices have meaningful economic, social, geographic and legal consequences.
- **Risks/open:** Activity catalog, police/investigation behavior, legal procedure, probability and balance.

### M6 - Geography, travel, relocation and survival

- **Objective:** Make real-world location affect lives and deliver both confirmed optional Oregon Trail-inspired expedition types.
- **Systems/modules:** `world`, `travel`, `survival`, `economy`, `health`, `events`.
- **Dependencies:** M1-M3; usable country/city catalogs.
- **Deliverables:** Curated real geography, local opportunities/costs/laws/culture, relocation and domestic/international travel, optional short contained expeditions and longer journeys with planning and route selection; expedition inventory/resource management for food, water, equipment and other relevant supplies; resource consumption; weather/environmental conditions; illness, injuries, encounters/expedition events and cumulative consequences.
- **Tests:** Verify expeditions can be skipped without gating ordinary life progression; deterministic short- and long-expedition scenarios cover planning/routes, resource and supply accounting/consumption, weather/environment context, illness/injury through health, encounters through contextual events, time and geography/travel consistency, cumulative consequences, durable life-history entries, interruption/return handling and save round trips. Do not prescribe unapproved durations, quantities, consumption rates, probabilities, encounter tables or weather formulas.
- **Exit criteria:** Travel and both expedition scales have integrated gameplay and consequences; expeditions remain optional.
- **Risks/open:** City scope, data sources, immigration details, expedition durations, resource quantities/consumption rates, route/difficulty balancing, encounter probabilities and weather/environment formulas.

### M7 - Health, mortality, succession and complete saves

- **Objective:** Complete the playable life and generational/save continuity.
- **Systems/modules:** `health`, `succession`, `family`, `events`, `data:local`, `platform:backup`, `app` save UI.
- **Dependencies:** M1-M6; approved death/succession and save behavior.
- **Deliverables:** Health/medical/serious events/mortality; player-selected eligible-child succession; default rule once approved; inheritance; configurable slots; automatic/manual save and user-controlled backup/export/restore.
- **Tests:** Mortality context, succession options/default, inheritance, no-eligible-child behavior, save isolation, corruption/migration, import/export and interrupted writes.
- **Exit criteria:** A full life can end and continue as a successor with relevant history/assets; multiple lives remain independent.
- **Risks/open:** Eligibility/default order/inheritance, storage limits, export format, import/overwrite/encryption policy.

### M8 - Integration, quality and first playable release gate

- **Objective:** Verify every Decision 050 system as a coherent playable whole.
- **Systems/modules:** All modules, UI and content.
- **Dependencies:** M0-M7.
- **Deliverables:** End-to-end acceptance suite, accessible hybrid dashboard/timeline, representative content volume, performance report, save migration policy and approved hosted APK release workflow.
- **Tests:** Cross-system long-life/generational scenarios, full save restore, regression suite, accessibility, migration and representative-device performance benchmarks.
- **Exit criteria:** Every major Decision 050 system has meaningful functionality and tested integration; all confirmed requirements are traceable; hosted APK workflow passes. No missing major system may be deferred to a later release.
- **Risks/open:** Content breadth, device targets, balance, unresolved requirements and measured performance budgets.

## 15. Requirements-to-architecture traceability

Each confirmed decision appears exactly once below. The concise wording preserves the master specification; detailed mechanics remain governed by it and its open-question register. “Verification” describes evidence required before the row can be marked implemented.

| Decision | Confirmed requirement | Responsible modules/data | Verification and successful implementation |
|---|---|---|---|
| 001 | Classic text-based life-simulation presentation | `:app`; Compose text, menus, profiles, timeline | UI acceptance shows readable text/menu gameplay without requiring 3D movement. |
| 002 | Annual aging, multiple activities and specialized time scales | `:core:simulation`; clock, scheduler, activity costs | Tests show multiple activities within a year and coherent specialized-time processing. |
| 003 | Every new playable character starts at birth, age zero | `character`, `life`; DOB and age | Generation and save/load tests establish age zero at birth. |
| 004 | Seven initial visible attributes | `attributes`; Health, Fitness, Appearance, Intelligence, Happiness, Charisma, Reputation | Profile/domain tests expose all seven with no silent omission. |
| 005 | Player chooses broad socioeconomic background; game generates specific family/circumstances | `character`, `family`, `data:content` | Seeded generation respects selected background while varying family circumstances. |
| 006 | Real-world countries and cities with progressive geographic expansion | `world`, `data:content` | Validated catalog references recognizable real places and supports additive expansion. |
| 007 | High realism across major systems while remaining accessible | All `:game:systems`, `:app` | Scenario review checks plausible consequences and understandable presentation; balance targets remain design work. |
| 008 | Detailed childhood experiences and development | `family`, `life`, `events`, `relationships` | Childhood scenarios include age-appropriate experiences and later-life history/consequences. |
| 009 | Extensive family simulation, relationships/events/aging/continuity | `family`, `relationships`, `life`, `events`, `succession` | Family members have individual state, relationships, age progression, relevant events and death/continuity. |
| 010 | Extensive romantic and social relationships | `relationships`, `events` | Relationship scenarios support meaningful evolving social/romantic state and history. |
| 011 | Basic initial education system | `education`, `life` | Tests cover attendance, progression, university/qualifications as defined by approved rules. |
| 012 | Basic initial career and employment progression | `career`, `economy` | Job eligibility, income, promotions, unemployment and leaving/losing work integrate with finances. |
| 013 | Detailed interconnected economic and financial systems | `economy`, `business`, `world` | Ledger/accounting scenarios cover personal, household, asset, business and regional interactions. |
| 014 | Extensive criminal and underground-economy gameplay | `crime`, justice, `economy`, `world` | Integrated criminal scenarios include economic and legal consequences, not isolated crime buttons. |
| 015 | Optional Oregon Trail-inspired survival and expedition gameplay with resource management | `survival`, `travel`, `world`, `health`, `events`, `:core:simulation` | Tests verify expeditions can be chosen or skipped, use planning/routes and managed supplies, and produce integrated time, environmental, health, encounter and durable-history consequences without gating ordinary life progression. |
| 016 | Domestic/international travel and relocation | `travel`, `world`, `economy` | Travel and relocation update location and relevant costs/opportunities/history. |
| 017 | Simple initial health and mortality system | `health`, `life` | Basic illness/injury/care/mortality flow is playable without a medical-simulator requirement. |
| 018 | Playable succession through a character's children | `succession`, `family`, `saving` | Death can continue play through a child with relevant family circumstances retained. |
| 019 | Contextual events influenced by circumstances and history | `events`, all context providers | Fixed-seed context tests demonstrate relevant eligibility and consequential history. |
| 020 | Mature content intended for adults | `data:content`, `events`, `:app` | Approved content review verifies mature direction and applicable presentation policy; no content source is presumed. |
| 021 | Multiple independent saved lives | `data:local`, `saving`, `:app` | Two-life isolation tests prove changes to one save do not mutate another. |
| 022 | Initial coverage of major countries across every continent | `world`, `data:content` | Catalog acceptance verifies approved coverage across all continents; exact list remains open. |
| 023 | Real cities with regional and living-cost differences | `world`, `economy`, `data:content` | Location scenarios produce distinct approved regional context and costs. |
| 024 | Birthplace determines initial nationality/citizenship, with possible exceptions | `character`, `world`, `data:content` | Generation tests apply approved default and explicit exception rules; exceptions remain open. |
| 025 | Generate names appropriate to nationality, culture and region | `character`, `data:content` | Seeded generation uses validated region/culture-linked name catalogs; sources require rights review. |
| 026 | Generate full character identity including family origins/cultural background | `character`, `family`, `world` | Identity round-trip retains all required identity fields and generation context. |
| 027 | Procedurally generate plausible birth circumstances | `character`, `family`, `world`, `data:content` | Scenario tests generate context-appropriate circumstances from approved content/rules. |
| 028 | Parents primarily support the player's childhood | `family`, `life` | Parent-role tests focus initial interactions on childhood while retaining required family identity/aging. |
| 029 | Support complex family structures such as half/step-siblings and twins | `family`; family graph | Generated graph fixtures validate supported links, identity and relationship consistency. |
| 030 | Family circumstances influence without determining destiny | `family`, `events`, `education`, `economy` | Scenario suite shows circumstance affects opportunities but does not hard-lock outcomes. |
| 031 | Five principal life stages | `life`, `core:simulation` | Boundary tests cover stage transitions and do not conflate stages. |
| 032 | Age-appropriate childhood activities, school, friends, hobbies and family interactions | `life`, `family`, `education`, `relationships` | Eligibility tests expose approved activities at appropriate stages and enforce age rules. |
| 033 | Simplified worldwide education structure initially | `education`, `world`, `data:content` | Education scenarios share the approved initial simplified structure while retaining location context. |
| 034 | Childhood events occur throughout childhood, not just once per year | `events`, `core:simulation`, `family` | Scheduler tests produce valid between-birthday/within-year event opportunities. |
| 035 | Gradually gain independence with age | `life`, `character`, `family` | Age-transition tests change access/responsibility according to approved milestones. |
| 036 | Combine dashboard and chronological timeline | `:app` UI projections, life-history records | UI acceptance verifies both are accessible and complementary. |
| 037 | Detailed life history of important events, relationships and decisions | `events`, `core:contracts`, `data:local` | Timeline round-trip and pagination preserve consequential entries in order. |
| 038 | Natural death depends on age, health, circumstances and random events | `health`, `life`, deterministic RNG | Fixed-seed mortality tests use the confirmed factors; probabilities require approved rules. |
| 039 | Realistic probability distributions with substantial variety | `events`, RNG, `data:content` | Distribution tests over approved sample sizes check variety/repetition controls after rates are defined. |
| 040 | Languages generated from birthplace and family background | `character`, `family`, `world`, `data:content` | Seeded generation retains appropriate language/background links; exact rules remain open. |
| 041 | Detailed identity fields and identity/cultural generation consistent with birthplace/family origins | `character`, `family`, `world` | Validation and seed tests cover name, DOB, birthplace, nationality, citizenship, sex, origins and culture. |
| 042 | Seven socioeconomic categories with realistic income/assets/housing/occupations/family circumstances | `character`, `family`, `economy`, `data:content` | One or more seeded cases per category retain all required generation dimensions. |
| 043 | Exact stages: infancy 0-2, childhood 3-11, adolescence 12-17, adulthood 18-64, old age 65+ | `life`, `core:simulation` | Tests cover ages 0, 2, 3, 11, 12, 17, 18, 64 and 65 and adjacent transitions. |
| 044 | Seven attributes on 0-100 scales; gradual realistic changes and meaningful effects | `attributes`, `core:simulation`, system handlers | Range/increment tests and system integration scenarios show effects without out-of-range values. |
| 045 | Multiple activities per year consume time/opportunities; preserve annual and specialized scales | `core:simulation`, `life`, activity handlers | Tests demonstrate multiple actions and correct declared costs without assuming one year per action. |
| 046 | Functional basic education, careers and finances in first playable release | `education`, `career`, `economy` | End-to-end qualification/job/income/expense/savings scenario passes before first playable release. |
| 047 | Multiple independent relationship dimensions, including affection, trust, loyalty, attraction and resentment | `relationships`, `core:domain` | Tests update dimensions independently and verify meaningful effects in approved scenarios. |
| 048 | One universal currency with realistic regional economic differences; name/balance remain open | `economy`, `world`, `:app` formatting | One in-game monetary system with regional wages/prices/purchasing power/tax/living costs; no national currency invented. |
| 049 | Major countries on every continent, curated real cities, regional influence and expansion | `world`, `data:content`, `economy`, `travel` | Catalog and location integration tests cover approved initial regions and additive expansion. |
| 050 | Every major gameplay system required by Decision 050 of the master game-design specification is meaningfully functional and integrated before the first playable release; milestones may stage implementation but may not defer a system | All gameplay modules, coordinator, `:app`, persistence | Release-gate and cross-system tests cover every major gameplay system required by Decision 050 of the master game-design specification. Milestones define implementation order, not permission to defer systems. Screens, interfaces, placeholders and disconnected features do not count as implementation. |
| 051 | Serious health/mortality considers age, health, lifestyle, circumstances, medical care and unpredictability | `health`, `economy`, `events`, RNG | Deterministic scenarios demonstrate each factor's integration under approved probabilities. |
| 052 | Continue as a child after death with relevant family circumstances and realistic inheritance | `succession`, `family`, `economy`, `saving` | Generational test preserves relevant circumstances and approved inheritances. |
| 053 | Context-sensitive events, varied frequency/chains and anti-repetition using relevant history | `events`, `core:simulation`, life state | Tests exercise context, chain continuation, frequency and repetition protection. |
| 054 | Hybrid dashboard/timeline, profiles, accessible navigation and contextual activity screens | `:app` Compose UI | UI/accessibility tests cover dashboard, timeline, profile, menus and activity contexts. |
| 055 | Multiple lives, automatic/manual save, user backup/export and complete history continuity | `data:local`, `platform:backup`, `:app` | Round-trip, isolation and user-selected backup tests preserve every listed life category. |
| 056 | Dollar-denominated display confirmed; underlying currency identity is not selected | `economy`, `:app` presentation, `data:local` | All monetary displays use the confirmed dollar denomination; tests do not label it USD/CAD/another national currency. |
| 057 | Seven visible attributes have meaningful broad and system-specific effects | `attributes`, system handlers | Cross-system tests verify approved broad and system-specific impacts; formulas remain open until approved. |
| 058 | Five independent relationship dimensions have meaningful gameplay effects | `relationships`, `events`, `family` | Tests cover each dimension's independent changes and approved interactions; no single-score collapse. |
| 059 | Detailed interconnected economy covers personal/household income and expenses; savings/banking; credit/debt/loans/interest; taxes and regional taxation; inflation/economic conditions; property/real estate; investments/assets; business finances, profitability and financial risk; regional wages/prices/living costs/purchasing power; and integration with employment, businesses, geography, family and personal decisions | `economy`, `business`, `career`, `world`, family/household state | First-playable tests cover each listed financial area and its economy-owned account/ledger effects, regional economic inputs, and integrated employment, business, geography and family scenarios. Include a personal financial-decision scenario; verify its economic consequences flow through the economy's authoritative account/ledger state and that resulting balances and relevant history remain consistent. Verify business/criminal monetary consequences post through the economy and do not reduce the system to a balance counter. Exact formulas, rates, market values, balancing and currency identity remain unresolved. |
| 060 | Functional first-playable business system: ownership and management; employees and operating expenses; revenue, profit/loss, growth and failure; competition and market conditions; multiple industries with meaningfully differentiated operations; and complex business operations | `business`, `economy`, `career` | First-playable tests explicitly cover ownership and management; employees and operating expenses; revenue, profit/loss, growth and failure; competition and market conditions; multiple industries with meaningfully differentiated operations; and complex business operations. |
| 061 | Interconnected criminal economy: suppliers and supply networks; customers and customer relationships; inventory and transactions; criminal businesses and operations; gangs and organizational structures; territory; rivalries; organized crime; criminal reputation; integration with the wider economy, finances/assets, relationships, geography/location, law enforcement, investigations, arrests, trials, prison, criminal consequences and long-term progression | `crime/`, `justice/`, `economy`, `relationships`, `world` | First-playable tests cover criminal business/operational scenarios, networks, customers, inventory/transactions, gangs/organizations, territory, rivalries, organized crime and reputation; verify their financial postings are owned by the economy and their justice integration exercises law-enforcement investigations, arrests, trials/courts, prison, consequences and long-term progression. |
| 062 | Optional short, contained survival expeditions and longer journeys involving planning, route selection, supplies/resource management (including food, water and equipment), weather/environmental conditions, illness, injuries, encounters and cumulative consequences | `survival`, `world`, `travel`, `health`, `events`, `core:simulation`, life-history state | Tests cover optional participation and distinct short/long journeys; planning/routes; supply and resource consumption; environmental/weather conditions; illness/injury and encounter/event integration; time, geography/travel and health consistency; cumulative outcomes and durable history. Do not prescribe durations, quantities, consumption rates, probabilities, encounter tables or weather formulas before approval. |
| 063 | Player selects an eligible child successor; a default applies if none selected; default order unresolved | `succession`, `family`, `:app` | Tests cover player choice and, after approval, configured fallback; no eldest-child default is assumed. |
| 064 | Configurable independent save slots, storage-constrained, with autosave/manual save and user-controlled backup/export | `data:local`, `platform:backup`, `:app` | Multi-life isolation, configured slot handling, autosave/manual save and validated export/restore pass; no limits/formats invented. |

## 16. Prioritized risks, open decisions and approval gates

| Priority | Risk/question | Impact | Needed by | Classification/action |
|---|---|---|---|---|
| P0 | Explicit authorization to begin implementation | No code work is permitted without it under the project instructions. | Before M0 | Approval required; this document is not authorization. |
| P0 | Preserving the complete Decision 050 first-playable scope | Staging can accidentally become deferral or disconnected placeholders. | Every milestone and release gate | Confirmed requirement; enforce traceability and integration exit tests. |
| P1 | NPC simulation detail and update policy | Under-simulation could contradict meaningful family lives; over-simulation could exhaust mobile CPU/storage. | Before M2 acceptance and before scale decisions | Family minimum is confirmed; fidelity parameters require design review and profiling. |
| P1 | Calendar, time quantum, event tie priorities and interruption semantics | Can change age, costs, outcomes and consequences when systems coincide. | Before M1 simulation behavior is finalized | Propose deterministic clock/order framework; approve behavior-affecting rules before implementation. |
| P1 | Save format/version migration, backup/export, overwrite and encryption | Risk of irreversible loss or incompatible lives. | Before M1 persistence contract; finalize before user backup release | Room/hybrid model is a recommendation; format, encryption, quotas and restore policy remain open. |
| P1 | Currency identity, precision, rounding, display details and economic parameters | Risks contradicting Decisions 048/056 or producing inconsistent ledgers. | Before detailed M3 balancing/release | Dollar display is confirmed; underlying identity and unspecified monetary rules remain open. |
| P1 | Country/city/name/economic datasets and rights | Unlicensed or inaccurate content can invalidate content and releases. | Before M2 content integration | No source/license verified; research, provenance and approval required. |
| P1 | Business/criminal/legal mechanics and functional minimum | Major first-release systems may become superficial or have unapproved gameplay assumptions. | Before M3/M5 acceptance and first release | High-level scope confirmed; detailed industries, activities, police/legal behavior remain unresolved. |
| P1 | Succession eligibility/default rule/inheritance | Can strand a life or contradict player choice. | Before M7 succession completion | Player selection confirmed; eligibility/default order/inheritance details require approval. |
| P2 | Supported Android SDK/device range and dependency versions | Impacts Compose APIs, compatibility and performance budgets. | M0 | Technical approval required before project/toolchain setup. |
| P2 | Measurable performance budgets and population/content scale | No current target device or data volume exists to justify numeric limits. | Baseline in M1/M2; approve targets before M8 | Measure command/save latency, memory, history and simulation throughput; then set numeric gates. |
| P2 | Content schema evolution and stale references | Can make existing saves unreadable after content updates. | Before M2 content and every content migration | Version manifests, validate references, migrate explicitly, preserve source save on errors. |
| P2 | Deterministic RNG/rules evolution | Outcomes may diverge across versions or after innocuous changes. | M1 and every simulation update | Persist/version RNG and rules; add fixed-seed regression fixtures. |
| P3 | Future cross-platform, cloud, multiplayer, mods or analytics | Adds scope and data/privacy dependencies not required now. | Only if separately requested | Keep extension points modest; do not build absent requirements. |

### 16.1 Decisions that should remain open

Do not silently decide: underlying currency identity; exact monetary symbol/format beyond confirmed dollar denomination; formulas, rates and thresholds; country/city list and data providers; family/NPC fidelity beyond confirmed family requirements; education/career catalogs; relationship scales; business industries and management rules; criminal activities, investigations and legal rules; expedition durations/resources/difficulty; mortality probabilities; successor eligibility/default order/inheritance; save-slot limits/storage quotas; export/import format, encryption and overwrite behavior; exact navigation and screen layouts.

### 16.2 Approved technical baseline and remaining setup choices

The project owner has approved the recommended Kotlin/Compose modular monolith, module contracts, deterministic discrete-event coordinator, Room/SQLite plus versioned snapshots/history, content schema/versioning, NPC tiers and CI workflow separation as the technical baseline in this specification. SDK/device targets and concrete dependency/toolchain versions are now implemented and verified in the project. Lower-level choices can be settled during implementation only when they are reversible and do not change gameplay, saving guarantees or user data behavior. Later owner authorization governs routine implementation and production publication; it does not amend this approved architecture.

## 17. Change control

This specification is subordinate to the master design specification. Any conflict is resolved in favor of confirmed design decisions and must be recorded here as an architecture consequence, not “fixed” by weakening gameplay requirements. Keep recommendations distinguishable from approvals. Update this document only through an authorized documentation change; update the requirements mapping when architecture boundaries change. A requirement is not implemented merely because a module, interface, screen or placeholder exists.

**This is the approved technical architecture baseline. At the time of its original approval it created no Android project or implementation authorization; the later project-owner autonomous-development authorization governs routine implementation and publication under the safeguards in `.github/copilot-instructions.md`. This architecture does not amend gameplay decisions or approve unresolved design details.**
