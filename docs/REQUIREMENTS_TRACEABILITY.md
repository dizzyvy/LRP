# LRP Requirements Traceability

This document maps all 64 confirmed decisions in master specification 0.5.0 to development milestones and current implementation state.

Status labels:

- `Not started`: no implementation exists.
- `Planned`: assigned to a roadmap milestone.
- `In progress`: some source behavior exists, but the requirement is not fully integrated; relevant hosted verification may be pending or passed.
- `Source implemented`: the implementation exists in source but the complete requirement is not yet integrated or fully verified.
- `Unit verified`: source implementation is covered by focused hosted JVM tests.
- `Integration verified`: application or cross-system integration is covered by hosted integration tests.
- `Instrumentation verified`: Compose/API emulator behavior is covered.
- `Fully verified`: all required behavior for the current requirement has source, integration and relevant hosted evidence.
- `Blocked`: implementation is blocked by an unresolved owner decision or genuine infrastructure blocker.

Only mark a decision `Fully verified` when the complete requirement is meaningful and integrated. Presence of a model, enum or screen alone is not sufficient.

M0 technical foundation source is present and its hosted validation and debug-APK artifact checks passed. M0 infrastructure does not count as gameplay implementation. M1-M7 foundations now include age/life-stage types, character and household state, relationships, education/employment, ledger/business/crime/health/travel/succession state, and hosted-verified MVP integration. The complete first-release gameplay loop is not implemented. Status labels below distinguish source implementation, unit verification, integration verification and unresolved full-system behavior.

Decision 050 requires the full listed system scope to be functional and integrated before the first playable release; milestone assignment stages delivery, not release exclusion. New Decisions 056–064 add depth and details without reducing that first-release scope.

## Current implementation status

- M0 technical foundation source: present.
- Neutral Compose startup shell: present.
- Technical startup instrumentation test: present.
- Hosted validation workflow: passed at [run 46301749331](https://github.com/dizzyvy/LRP/actions/runs/46301749331).
- Hosted debug-APK artifact workflow: passed at [run 46305241943](https://github.com/dizzyvy/LRP/actions/runs/46305241943); `lrp-debug-apk` was uploaded.
- Gameplay/domain implementation: in progress; age-to-life-stage classification passed hosted validation in [run 46306077306](https://github.com/dizzyvy/LRP/actions/runs/46306077306), and the seven visible attribute identifiers, bounded 0–100 value type and `CharacterAttributes` aggregate passed hosted validation in [runs 46307338015](https://github.com/dizzyvy/LRP/actions/runs/46307338015), [46308693247](https://github.com/dizzyvy/LRP/actions/runs/46308693247) and [46309145256](https://github.com/dizzyvy/LRP/actions/runs/46309145256), including `:core:domain:test`. A Gregorian date type, versioned birthday/age policy and life-scoped monotonic clock passed full hosted validation in [run 46323732972](https://github.com/dizzyvy/LRP/actions/runs/46323732972); the calendar candidate still requires owner confirmation before gameplay use. Typed command/revision identities and payload-bound journal state transitions passed full hosted validation in [run 46325998786](https://github.com/dizzyvy/LRP/actions/runs/46325998786); durable storage and recovery are not implemented. The generic scheduler's stable ordering, cancellation/invalidation, replacement and queue snapshot tests passed quick hosted validation in [run 46327774274](https://github.com/dizzyvy/LRP/actions/runs/46327774274); gameplay priority/phase mappings, event handlers and durable schedule persistence remain outstanding. The per-life transaction coordinator's revision checks, retry deduplication, receipt replay and terminal outcomes passed quick hosted validation in [run 46333373557](https://github.com/dizzyvy/LRP/actions/runs/46333373557); gameplay handlers and durable repository recovery remain outstanding.
- Deterministic randomness foundation: versioned SplitMix64 streams scoped by typed `LifeId`, ruleset, command/event and system key, exposed through `RandomSource`, passed hosted validation in [runs 46311432704](https://github.com/dizzyvy/LRP/actions/runs/46311432704) and [46312133835](https://github.com/dizzyvy/LRP/actions/runs/46312133835). Versioned state snapshots and a supported-version resume factory are now part of the consumer-facing contract and passed replay tests in quick run [46329227288](https://github.com/dizzyvy/LRP/actions/runs/46329227288); event-coordinator integration and durable save persistence remain outstanding.
- Annual progression boundary: `:game:systems` now provides `AnnualLifeHandler`, and `LifeApplicationService` can delegate annual advancement through the typed `SystemCommandHandler` contract. The remaining coordinator journal and persistence integration is outstanding.
- Life-history persistence: save operations append timeline entries to Room and life deletion removes that life's history rows. Gameplay fact emission and contextual event history remain outstanding.
- Coordinator integration: annual, relationship, education and employment actions now use per-life in-memory `SimulationCoordinator` instances with revision checks and committed-command deduplication. Durable journal and snapshot recovery remain outstanding.
- Character setup: new-life choices cover all seven socioeconomic categories and 1–2-parent household composition with zero or more siblings. Real name/region/cultural generation and unresolved distribution rules remain outstanding.
- Save management: independent Room snapshot IDs can be loaded and deleted through the Compose shell. Configurable slots, autosave, export/restore and migration remain outstanding.
- Relationship presentation: directional relationship records and independently named dimensions are visible in the Family screen. Interaction formulas, compatibility and relationship mutation UX remain outstanding.
- Relationship architecture: explicit dimension updates use a typed game-system handler and life/family ownership validation. Compatibility formulas and relationship UX remain outstanding.
- Career architecture: education and employment state updates use typed game-system handlers. Qualification/job catalogs and progression mechanics remain outstanding.
- Career UI and income: basic education/employment transitions and an implementation-baseline annual employment posting are integrated; qualifications, job catalogs, salary policy and taxes remain unresolved.
- Current checkpoint: HEAD `523d8e6b4bceff27d00748cbeef670b9c025ddd3`; quick run [46491390484](https://github.com/dizzyvy/LRP/actions/runs/46491390484) and full run [46491848079](https://github.com/dizzyvy/LRP/actions/runs/46491848079) passed the relevant build and API 23/API 36 validation.
- Live implementation: annual progression, relationship mutation and career state updates now use typed `:game:systems` handlers. Character setup, saved-life load/delete, family, finance, crime, business, travel, health and successor state have source integration, but first-release depth remains incomplete.
- Gameplay requirements implementation traceability: started; Decisions 004, 031, 043 and 044 have partial domain foundations in progress, while all other gameplay requirements remain pending implementation and verification.
- Full roadmap implementation: explicitly authorized by the project owner on 2026-11-29.

| Decision | Confirmed requirement | Milestone | State |
|---|---|---|---|
| 001 | Classic text/menu/mobile presentation | M8 | Source implemented and instrumentation verified for the current Compose MVP |
| 002 | Annual aging, multiple activities and specialized time scales | M1/M2 | In progress |
| 003 | Every life begins at birth at age zero | M1/M2 | Source implemented and unit/instrumentation verified for seed-life birth |
| 004 | Seven visible attributes | M1 | Unit verified; gameplay effects remain unresolved |
| 005 | Broad socioeconomic choice and procedural family circumstances | M2 | Source implemented for selectable categories and household counts; realistic distributions remain incomplete |
| 006 | Real-world countries and cities | M2/M6 | Not started |
| 007 | High realism with accessible gameplay | M1-M8 | Not started |
| 008 | Detailed childhood experiences and development | M2 | Not started |
| 009 | Extensive family simulation | M2/M4/M7 | Source implemented for family graphs and derived member ages; independent family aging, interactions and life events remain incomplete |
| 010 | Extensive romantic and social relationships | M4 | In progress |
| 011 | Basic initial education system | M3 | In progress |
| 012 | Basic career and employment progression | M3 | In progress |
| 013 | Detailed interconnected economy | M3/M7 | In progress |
| 014 | Extensive crime and underground economy | M5 | In progress |
| 015 | Optional survival and expedition gameplay | M6 | In progress |
| 016 | Travel and relocation | M6 | In progress |
| 017 | Simple health and mortality foundation | M7 | Source implemented for basic health/mortality state; serious events and probabilities remain incomplete |
| 018 | Playable succession through children | M7 | Source implemented for successor-candidate selection; death transition and inheritance remain incomplete |
| 019 | Contextual circumstance/history events | M1/M7 | In progress |
| 020 | Mature audience content | M2-M8 | Not started |
| 021 | Multiple independent saved lives | M1/M7 | Integration verified for independent Room snapshot load/delete; slots, autosave and backup remain incomplete |
| 022 | Major countries across every continent initially | M2/M6 | Not started |
| 023 | Real cities with regional and living-cost differences | M2/M6 | Not started |
| 024 | Birthplace determines initial nationality/citizenship with exceptions | M2/M6 | Not started |
| 025 | Region-appropriate name generation | M2 | Not started |
| 026 | Full character identity generation | M1/M2 | Source implemented for fixed identity fields and player editing of name, birthplace and fixed identity details; cultural/procedural generation remains incomplete |
| 027 | Procedural birth circumstances | M2 | Not started |
| 028 | Parents primarily support childhood | M2/M4 | Not started |
| 029 | Complex family structures | M2 | Source implemented for supported edge kinds; realistic procedural structures remain incomplete |
| 030 | Family circumstances influence without predetermining destiny | M2/M7 | Not started |
| 031 | Five principal life stages | M1 | Unit verified |
| 032 | Age-appropriate childhood activities | M2 | Not started |
| 033 | Simplified worldwide education structure | M3 | Not started |
| 034 | Childhood events throughout childhood | M1/M2 | Not started |
| 035 | Gradual independence with age | M1/M2 | Not started |
| 036 | Dashboard with chronological timeline | M8 | Source implemented and instrumentation verified |
| 037 | Detailed life-history records | M1/M7 | In progress |
| 038 | Natural death from age, health, circumstances and randomness | M7 | Not started |
| 039 | Realistic probability distributions and variety | M1/M7 | Not started |
| 040 | Languages generated based on birthplace/family background | M2/M6 | Not started |
| 041 | Detailed identity fields; generate identity and culture consistently with birthplace and family origins | M1/M2 | Source implemented for fixed field editing and family synchronization; consistent procedural generation remains incomplete |
| 042 | Seven named socioeconomic categories with realistic income, assets, housing, parental occupations and family circumstances | M2 | Source implemented for category selection; realistic generation dimensions remain incomplete |
| 043 | Fixed life stages: infancy 0–2, childhood 3–11, adolescence 12–17, adulthood 18–64, old age 65+ | M1 | Unit verified |
| 044 | Seven visible attributes use 0–100 scales, gradual realistic change and meaningful effects | M1 | Source and unit verified for state/scale; gameplay effects remain unresolved |
| 045 | Multiple activities per year consume time or opportunities; preserve annual and specialized time scales | M1/M2 | Not started |
| 046 | Functional basic education, careers and finances in the first playable release | M3 | In progress |
| 047 | Multiple independent relationship dimensions, including affection, trust, loyalty, attraction and resentment | M4 | Source, unit and integration verified for state and explicit mutation; gameplay effects remain incomplete |
| 048 | Universal currency with realistic regional economic differences; name and detailed balancing remain open | M3 | Not started |
| 049 | Major countries across every continent, curated real cities, regional influence and ongoing expansion | M2/M6 | Not started |
| 050 | All specified major gameplay systems must be functional and integrated in the first playable release; staged development is allowed | M1-M8 | In progress; no major system is complete at full first-release depth |
| 051 | Mortality and serious health events consider age, health, lifestyle, circumstances, medical care and unpredictable events | M7 | Source implemented for basic health/mortality state; probability and serious-event behavior remain incomplete |
| 052 | Continue as a child after death with relevant family circumstances and realistic inheritance | M7 | Source implemented for successor-candidate state; death transition and inheritance remain incomplete |
| 053 | Context-sensitive events, varied frequency, long chains and anti-repetition protection | M1/M7 | Not started |
| 054 | Hybrid dashboard/timeline, character profiles, accessible navigation and contextual activity screens | M8 | Source implemented and instrumentation verified for the current MVP |
| 055 | Multiple independent lives, automatic/manual saving, user-controlled backup/export and continuity of full life history | M1/M7 | Integration verified for independent Room snapshots/load/delete; slots, autosave and export/restore remain incomplete |
| 056 | Universal monetary system; dollar-denominated display for all monetary amounts is confirmed, while underlying currency identity and symbol/formatting details beyond that convention remain open | M3 | Source implemented for dollar-denominated ledger display; underlying currency remains unresolved |
| 057 | Broad and system-specific effects for all seven 0–100 attributes | M1/M7 | Source implemented for bounded values; gameplay effects remain unresolved |
| 058 | Five independent relationship dimensions with separate gameplay effects; no single-score collapse | M4 | Source, unit and integration verified for state and explicit mutation; gameplay effects remain incomplete |
| 059 | Highly detailed interconnected economic simulation; not a simple balance counter | M3/M7 | In progress |
| 060 | Functional first-release business system with employees, expenses, revenue, profitability, growth/failure, competition, markets, differentiated industries and complex operations | M3 | Source implemented for basic operation/profit state; complete management remains incomplete |
| 061 | Interconnected criminal economy including suppliers, customers, inventory, operations, organizations and justice-system consequences | M5 | Source implemented for basic operation/heat/evidence/ledger state; complete criminal economy and justice remain incomplete |
| 062 | Optional short expeditions and longer journeys with preparation, routes, resource management and cumulative consequences | M6 | Source implemented for type/status/supply state; complete expedition behavior remains incomplete |
| 063 | Player selects eligible child successor; default selection rule remains unresolved | M7 | Source implemented for explicit candidate selection; eligibility, death transition and inheritance remain incomplete |
| 064 | Configurable independent save slots within storage constraints, with autosave, manual save and user-controlled backup/export | M1/M7 | In progress; independent snapshot load/delete exists, while slots, autosave and export/restore remain incomplete |

## New-decision specification crosswalk

The primary decision index above contains each Decision ID 001–064 exactly once. This supplementary crosswalk maps new decisions to their detailed master-specification section and roadmap milestone.

| Decision | Master specification section | Roadmap milestone | Open details retained |
|---|---|---|---|
| 056 | §10.6 Economy and personal finance | M3 | Underlying currency identity; symbol/formatting details beyond the confirmed dollar-denominated display |
| 057 | §7.3 Attribute effects | M1/M7 | Formulas, thresholds, modifiers, probabilities and balancing |
| 058 | §10.3 Romantic and social relationships | M4 | Scales, formulas, thresholds and relationship-specific balance |
| 059 | §10.6 Economy and personal finance | M3/M7 | Economic formulas, tax/interest rates, market data and financial balancing |
| 060 | §10.16 Business management | M3 | Industry list, per-industry mechanics and detailed management rules |
| 061 | §10.7 Criminal gameplay and underground economy | M5 | Activity list, progression, police/investigation behavior, legal procedures and balance |
| 062 | §10.8 Survival and expeditions | M6 | Durations, resource quantities, difficulty and encounter probabilities |
| 063 | §10.12 Generational progression | M7 | Eligibility, selection interface, default order and inheritance details |
| 064 | §11.5 Configurable independent save slots | M1/M7 | Slot limits, storage quotas, export format and backup implementation |

## Cross-cutting non-decision requirements

| Requirement | Roadmap coverage | State |
|---|---|---|
| Modular, maintainable architecture | M0-M8 | Planned |
| Save independence, autosave/manual save, backup/export and continuity | M1/M7 | Planned |
| Cross-system consequence testing | M8 | Planned |
| Deterministic, independently scoped random streams with resumable versioned state | M1/M8 | In progress; snapshot/resume is available through `:core:contracts` and passed quick hosted validation in [run 46329227288](https://github.com/dizzyvy/LRP/actions/runs/46329227288); coordinator integration and durable save persistence remain outstanding |
| Versioned calendar policy, date-derived age and ordered simulation instants | M1 | In progress; full hosted validation passed in [run 46323732972](https://github.com/dizzyvy/LRP/actions/runs/46323732972), but the Gregorian candidate is provisional and not integrated into playable-life behavior |
| Payload-bound command identity, journal lifecycle and committed receipts | M1 | In progress; state model passed full hosted validation in [run 46325998786](https://github.com/dizzyvy/LRP/actions/runs/46325998786), with durable storage and coordinator/recovery integration outstanding |
| Deterministic due-event ordering, cancellation/invalidation and queue snapshots | M1 | In progress; generic scheduler and focused JVM tests passed quick hosted validation in [run 46327774274](https://github.com/dizzyvy/LRP/actions/runs/46327774274); gameplay priority/phase mappings, handlers and durable persistence remain outstanding |
| Versioned per-life opaque snapshot storage | M1 | In progress; snapshot contract and Room repository passed quick hosted validation in [run 46334325085](https://github.com/dizzyvy/LRP/actions/runs/46334325085); canonical gameplay state serialization remains outstanding |
| Append-only chronological life-history storage | M1/M7 | In progress; history fact contract and Room repository passed quick hosted validation in [run 46334915803](https://github.com/dizzyvy/LRP/actions/runs/46334915803); gameplay history fact emission remains outstanding |
| Life-scoped durable command journal and recovery checkpoints | M1 | In progress; Room entities, opaque payload/outcome fields and checkpoint invariants passed quick hosted validation in [run 46335885684](https://github.com/dizzyvy/LRP/actions/runs/46335885684); canonical payload serialization and coordinator recovery wiring remain outstanding |
| GitHub Actions APK builds only | M0/M8 | Implemented |
| Confirmed dollar-denominated monetary display without selecting underlying currency identity | M3 | Planned |
| Detailed economy, differentiated businesses and interconnected criminal operations | M3/M5/M7 | Planned |
| Short and long optional expeditions | M6 | Planned |
| Player-selected succession and configurable independent saves | M1/M7 | Planned |
| Character/family/time/finance/event/generational save integrity | M1-M8 | Planned |
| Mobile-readable text and menus | M8 | Planned |
| Functional integration of every Decision 050 system before first playable release | M1-M8 | Planned |

## Traceability maintenance

Update this table for every implementation milestone and every approved change to the master specification. Do not mark a decision `Fully verified` until source behavior is covered by appropriate tests and integrated with the relevant systems. Do not treat milestone sequencing as permission to defer any Decision 050 system beyond the first playable release. Keep unresolved details distinguishable from the confirmed requirement as shown in the new-decision crosswalk.
