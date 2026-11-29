# LRP — MASTER GAME DESIGN SPECIFICATION
## Corrected Consolidated Edition — Version 0.5.0

**Project:** LRP  
**Document status:** Consolidated design specification  
**Revision:** 0.5.0<br>
**Audience:** Project owner, design planning, future development  
**Platform:** Android  
**Target audience:** Adults (18+)  
**Development approach:** Visual Studio / VS Code, GitHub and GitHub Copilot  
**APK build and distribution mechanism:** GitHub Actions exclusively

---

# Document Control

## Purpose

This document is the authoritative consolidated design specification for LRP.

It brings together:

- The original project blueprint, version 0.1.
- The expanded design decisions established in version 0.2.
- The 19 additional design answers submitted through Questionnaire 002 and incorporated into version 0.3.
- The 15 additional confirmed design decisions, numbered 041–055, incorporated into version 0.4.
- The nine additional confirmed design decisions, numbered 056–064, incorporated into version 0.5.
- Corrections necessary to preserve the original requirements and distinguish confirmed decisions from proposals and unresolved details.

This revision is intended to preserve the established design, not to reduce its ambition or silently change its requirements.

## Authority and decision status

The document distinguishes three categories:

**CONFIRMED** — A decision explicitly established by the project owner through an earlier decision or questionnaire answer.

**PROPOSED** — A design direction, example, suggested implementation or recommendation that has not been independently approved as a final requirement.

**UNRESOLVED** — A subject that still requires a decision, further design work or balancing.

A confirmed system's full intended depth does not automatically have to be implemented at once. However, Decision 050 requires every major gameplay system to be functional and integrated in the first playable release; technical milestones may stage implementation, but may not defer a confirmed major system beyond that release.

Where a later confirmed decision develops or changes an earlier proposal, the later decision governs. The earlier proposal remains part of the design history so that the evolution is transparent.

---

# 1. Project Overview

## 1.1 Project identity

LRP is an original, mature life-simulation game for Android.

The central premise is to simulate an individual's life from birth through childhood, adolescence, adulthood, old age and eventual death.

The player should be able to experience a wide range of possible lives. Their decisions, circumstances, relationships, opportunities, mistakes and experiences should influence how their life develops.

The game should support ordinary and extraordinary life paths, including education, employment, relationships, family life, financial success, poverty, entrepreneurship, criminal activity, travel, survival experiences and generational continuation.

LRP is intended to provide a deeper and more interconnected simulation than a simple sequence of independent life events.

## 1.2 Genre and influences

**Confirmed project direction:**

- Life simulation.
- Role-playing game elements.
- Strategy and management elements.
- Mature gameplay intended for adults.
- Text-based and menu-driven presentation.

The project's general inspirations include:

- BitLife-style life progression and decision-making.
- The Oregon Trail's resource management, survival risks and consequential journeys.
- Drug-dealing and street-economy games.
- Business and financial management simulators.
- Traditional RPG progression and character development.

These are broad gameplay inspirations. LRP is an original project and should develop its own systems, mechanics, identity and presentation rather than simply reproduce another game's implementation.

## 1.3 Platform

The initial target platform is Android.

The design should account for mobile interaction, readable text, responsive menus, accessible controls and practical performance on Android devices.

## 1.4 Intended audience

LRP is intended for an adult audience.

The game may include mature themes and situations, including crime, drugs, addiction, violence, sexuality, financial hardship, exploitation, family breakdown and incarceration.

The mature audience designation is part of the game's intended identity.

## 1.5 Project priorities

The initial priority is to create a substantial personal-use game.

Commercial distribution, publishing and monetization are not current priorities.

The project should be designed with sufficient modularity and maintainability to permit future expansion, but commercial release requirements must not be assumed to be immediate development requirements.

---

# 2. Project Objectives and Development Restrictions

## 2.1 Primary objectives

LRP should:

1. Simulate a character's life from birth to death.
2. Generate varied and believable characters, families and starting circumstances.
3. Provide meaningful choices and activities throughout life.
4. Make decisions produce immediate and long-term consequences.
5. Support extensive family, social and romantic relationships.
6. Simulate education, employment, finances, property and business activity.
7. Support substantial criminal and underground-economy gameplay.
8. Include optional survival and expedition gameplay.
9. Represent real-world geography, countries and cities.
10. Support travel, relocation and changing life circumstances.
11. Simulate aging, health, mortality and death.
12. Allow playable generational succession.
13. Generate contextual events that respond to the character's circumstances and history.
14. Maintain multiple independent saved lives.
15. Provide a coherent, interconnected simulation rather than unrelated collections of activities.

## 2.2 Development environment and workflow

**Confirmed restrictions:**

- The user will manage development through Visual Studio / VS Code.
- GitHub and GitHub Copilot will be used as development tools.
- GitHub Actions will be the exclusive mechanism for building APKs.
- The user does not want to build APKs locally.
- The workflow must not depend on setting up or operating a local Android APK build pipeline.
- ChatGPT's role is design, planning, prompt preparation, specification review and independent auditing.
- ChatGPT must not directly modify the project repository or independently build the application.

Future development instructions must respect these restrictions.

No implementation plan should instruct the user to compile an APK locally. Build and release automation must be designed around GitHub Actions.

## 2.3 Development philosophy

The project should be developed in controlled stages.

The design should be established before implementation begins. Major systems should have clear responsibilities and defined interactions.

The codebase should ultimately be modular enough to allow systems to be improved or expanded without unnecessarily destabilizing unrelated features.

Development should prioritize:

- Correctness.
- Maintainability.
- Consistent simulation rules.
- Reliable save data.
- Performance.
- Thorough testing.
- Clear documentation.
- Controlled feature integration.

These are project-level development principles, not authorization to begin implementation.

---

# 3. Core Gameplay Philosophy

LRP should be designed around five central principles.

## 3.1 Freedom

Players should have meaningful freedom to determine how their characters live.

The game should support different approaches to life, including conventional, unconventional, successful, unsuccessful, lawful and criminal paths.

The player should not be forced into one predetermined career, lifestyle or personality.

Freedom does not mean every action must be available at every age or under every circumstance. Actions may have realistic requirements, risks, restrictions and consequences.

## 3.2 Depth

Gameplay systems should have enough depth to make decisions meaningful.

Family, relationships, money, work, education, crime, travel and other systems should not exist merely as decorative menus.

They should have understandable rules, consequences and interactions.

Depth should be introduced in a manageable way, without making ordinary gameplay unnecessarily complicated.

## 3.3 Consequences

Player decisions should matter.

Consequences may be:

- Immediate or delayed.
- Positive or negative.
- Financial, social, personal, legal or physical.
- Temporary or permanent.
- Direct or indirect.

A decision may influence later opportunities, relationships, reputation, finances, health, family circumstances or future events.

The game should remember important decisions and use relevant history when determining future outcomes.

## 3.4 Unpredictability

Every life should be capable of developing differently.

Procedural generation, random events and probability-based outcomes should create substantial variety.

Randomness should be contextual and believable. Events should reflect the character's age, location, circumstances, relationships, finances and previous experiences.

The game should avoid making every character experience the same predictable sequence.

## 3.5 Longevity

A life should have enough content and progression to remain interesting over many in-game years.

The game should support childhood, adulthood, family development, career progression, aging, death and continuation through descendants.

A character's life history should contribute to the experience of later generations.

---

# 4. Gameplay Presentation

## 4.1 Primary presentation style

**CONFIRMED — Decision 001**

LRP will use a classic text-based life-simulation presentation.

The game does not require a 3D open world or real-time character movement.

Gameplay will primarily use:

- Text.
- Menus.
- Buttons.
- Lists.
- Character profiles.
- Statistics.
- Timelines.
- Event descriptions.
- Interactive decisions.
- Financial and relationship information.

The interface should make a complex simulation understandable and convenient on a mobile device.

## 4.2 Interface and navigation

**CONFIRMED — Decision 054**

LRP uses a hybrid dashboard and chronological timeline, character profiles, accessible navigation menus and contextual activity screens, while preserving the classic text-based life-simulation presentation.

The following are proposed organizational areas; the exact navigation hierarchy and screen layouts remain unresolved:

- Home or life dashboard.
- Character profile.
- Family.
- Relationships.
- Education.
- Career.
- Finances.
- Activities.
- Travel.
- Businesses.
- Criminal activities.
- Survival expeditions.
- Events and life history.
- Settings and saved lives.

The final navigation structure, screen count and layout remain subject to interface design.

## 4.3 Dashboard and chronological timeline

**CONFIRMED — Decisions 036 and 054**

The interface should combine a dashboard with a chronological timeline.

The dashboard should provide convenient access to important current information.

The timeline should present significant life events and the progression of the character's life.

These are complementary elements, not competing interface alternatives.

## 4.4 Life history

**CONFIRMED — Decision 037**

The game should maintain a detailed life history.

It should record important events, relationships and decisions.

The exact categories, storage structure, filtering and presentation remain to be designed.

---

# 5. Time and Aging System

## 5.1 Primary time progression

**CONFIRMED — Decision 002**

The primary life progression system uses annual aging.

The character normally advances through life one year at a time.

The player should have opportunities to undertake multiple activities before advancing to the next year.

The year-advancement action should not be the only meaningful interaction available during a character's life.

**CONFIRMED — Decision 045**: Activities consume time or opportunities according to their nature. The activity model should support multiple meaningful choices within a year without changing annual aging as the primary life-progression mechanism.

## 5.2 Specialized time scales

Different gameplay systems may use more specific time increments where necessary.

Examples include:

| System | Relevant time scale |
|---|---|
| General life progression | Annual |
| Childhood | Events and activities throughout the year |
| Education | Semesters, academic years and examinations |
| Relationships | Individual interactions and relationship milestones |
| Criminal transactions | Individual transactions |
| Ongoing criminal operations | Continuing operations and relevant elapsed time |
| Business operations | Daily activity and operational periods |
| Business finances | Monthly and annual accounting |
| Survival expeditions | Days, supplies, weather and encounters |
| Investigations | Investigation periods and developments |
| Arrests and courts | Case progression, hearings and trials |
| Prison | Sentence duration and relevant prison events |

These time scales must remain coherent with the overall world simulation.

## 5.3 Time consistency

A specialized system should not create contradictory timelines.

For example, a business operation, relationship, investigation and character's age must all remain consistent when time advances.

The exact technical approach to coordinating time across systems remains an architectural decision for a later phase.

## 5.4 Childhood events

**CONFIRMED — Decision 034**

Childhood events should occur throughout childhood, not only once per year.

Annual aging remains the primary life-progression mechanism. Events can occur between birthdays or during other appropriate periods.

---

# 6. Character Creation and Life Progression

## 6.1 Starting age

**CONFIRMED — Decision 003**

Every new playable character begins at birth, at age zero.

The player does not begin by creating an already-adult character.

The character progresses through the stages of life.

## 6.2 Major life stages

The five principal stages selected in Questionnaire 002 are:

1. Infancy.
2. Childhood.
3. Adolescence.
4. Adulthood.
5. Old age.

These are the main organizational stages. **CONFIRMED — Decision 043** sets the exact age ranges:

| Life stage | Ages |
|---|---:|
| Infancy | 0–2 |
| Childhood | 3–11 |
| Adolescence | 12–17 |
| Adulthood | 18–64 |
| Old age | 65+ |

The original blueprint also identified more detailed subdivisions that may be used for content organization within the five confirmed stages:

- Birth and infancy.
- Early childhood.
- Later childhood.
- Adolescence.
- Young adulthood.
- Adulthood.
- Middle age.
- Old age.
- Death.

The detailed subdivisions should be retained as design concepts within the five principal stages.

The detailed subdivisions do not change the confirmed age ranges above. Exact activity restrictions within those ranges remain to be designed.

## 6.3 Character identity

**CONFIRMED — Decision 026**

**CONFIRMED — Decision 041** specifies that every character has a detailed identity including full name, date of birth, birthplace, nationality, citizenship, sex, family origins and cultural background.

Names, identities and cultural backgrounds should be generated consistently with birthplace and family origins. Identity generation should account for:

- Birthplace.
- Nationality and citizenship.
- Full name and date of birth.
- Sex.
- Family origins.
- Cultural background.
- Other relevant personal characteristics.

The confirmed identity fields are fixed. Exact generation rules, including citizenship exceptions, remain open where not otherwise decided.

## 6.4 Name generation

**CONFIRMED — Decision 025**

Names should be appropriate to the character's nationality, culture and region.

Name generation should produce plausible names rather than relying on a single generic worldwide name pool.

## 6.5 Birth circumstances

**CONFIRMED — Decision 027**

Birth circumstances should be procedurally generated.

Possible circumstances include:

- Hospital birth.
- Home birth.
- Other plausible birth situations.

The game should generate circumstances appropriate to the character's location and family situation.

The degree of medical detail remains undecided.

## 6.6 Independence

**CONFIRMED — Decision 035**

The character should gradually gain independence with age.

Access to activities and responsibilities should develop as the character matures.

The system should avoid treating childhood and adulthood as identical gameplay states.

Exact independence milestones and age requirements remain unresolved.

---

# 7. Character Attributes

## 7.1 Initial visible attributes

**CONFIRMED — Decision 004**

The initial character system includes seven visible attributes:

1. Health.
2. Fitness.
3. Appearance.
4. Intelligence.
5. Happiness.
6. Charisma.
7. Reputation.

These are the initial visible attributes and should remain recognizable throughout the initial design.

**CONFIRMED — Decisions 044 and 057** set each of these seven visible attributes on a 0–100 scale. Changes should be gradual and realistic. Attributes have broad effects across relevant gameplay and specific interactions with individual systems; they must meaningfully and consistently influence gameplay outcomes, opportunities, events and character development.

## 7.2 Attribute philosophy

The original design intentionally favors a straightforward visible attribute system.

Hidden personality traits, secret modifiers and complex psychological simulation are not part of the initial attribute design.

Additional attributes or deeper character systems may be considered later, but should not be assumed to be part of the initial system.

## 7.3 Attribute effects

The scale and broad/specific effect requirements are confirmed; exact formulas, thresholds, modifiers, probability distributions, progression rates and numerical balancing remain unresolved.

The attributes should have meaningful gameplay relevance rather than being decorative statistics.

For example, health may affect mortality and illness risk, while intelligence may influence educational opportunities.

These are illustrative relationships, not finalized formulas.

---

# 8. Family Generation and Childhood

## 8.1 Player-selected socioeconomic background

**CONFIRMED — Decision 005**

The player chooses a broad socioeconomic starting background.

The game then procedurally generates the specific family and circumstances consistent with that background.

The player does not manually construct every family member or determine every household detail.

This preserves player choice while allowing substantial procedural variety.

## 8.2 Confirmed socioeconomic categories

**CONFIRMED — Decision 042** retains these seven player-selectable starting categories:

1. Extremely poor.
2. Poor.
3. Working-class.
4. Middle-class.
5. Upper-middle-class.
6. Wealthy.
7. Extremely wealthy.

Generate realistic and varied income, assets, housing, parental occupations and family circumstances appropriate to the selected category. Exact category boundaries and balancing remain unresolved; the category names and required generation dimensions are confirmed.

## 8.3 Procedural family generation

The game should generate a family and household consistent with the selected starting background.

Generated circumstances may include:

- Two-parent households.
- Single-parent households.
- Stepparents.
- Siblings.
- Half-siblings.
- Step-siblings.
- Twins.
- Extended family.
- Grandparents.
- Aunts and uncles.
- Cousins.
- Other plausible family structures.

Not every family needs to contain every relationship type.

## 8.4 Parent characteristics

Generated parents may have individual characteristics including:

- Age.
- Occupation.
- Financial circumstances.
- Relationship status.
- Health.
- Living circumstances.
- Relationship with the player.

These characteristics should help establish the player's childhood circumstances.

## 8.5 Household circumstances

The generated household may account for:

- Household wealth.
- Parental relationships.
- Parents' occupations.
- Housing.
- Family size.
- Urban, suburban or rural surroundings.
- Financial hardship.
- Stability or instability.
- Other relevant household circumstances.

Housing circumstances may range from homelessness or insecure housing to ordinary housing and luxury properties.

These are possibilities within the generation system, not requirements that every character experience each condition.

## 8.6 Family-member individuality

Family members should have individual identities and relationships with the player.

The original design requires family members to have their own lives, ages and relevant life events, and to eventually experience aging and death.

The depth of independent simulation may vary by family role and implementation stage.

## 8.7 Parent simulation scope

**CONFIRMED — Decision 028**

Parents mainly support the player's childhood.

This is a scope decision about their initial gameplay role.

It does not remove the previously established requirements that parents have identities, ages, occupations, finances, relationship circumstances, health, living circumstances and relationships with the player.

Nor does it cancel the broader requirement that family members age, experience relevant events and eventually die.

The initial implementation does not need to simulate every independent aspect of every parent's life in exhaustive detail.

## 8.8 Family relationships and interactions

Family relationships should be individually represented.

Potential interactions include:

- Spending time together.
- Giving gifts.
- Arguments.
- Reconciliation.
- Financial assistance.
- Borrowing money.
- Sibling interactions.
- Sibling conflict.
- Maintaining family relationships after moving out.
- Supporting or helping relatives.

The exact interaction list and mechanics remain subject to further design.

## 8.9 Family influence on childhood

**CONFIRMED — Decision 030**

Family circumstances should influence the player's childhood and opportunities without determining the player's entire future.

Possible influences include:

- Household wealth.
- Parental support.
- Financial hardship.
- Family instability.
- Family criminal background.
- Available opportunities.
- Living environment.
- Family relationships.

A difficult childhood should not make success impossible. A wealthy upbringing should not guarantee success.

## 8.10 Childhood activities and development

**CONFIRMED — Decision 031**

Childhood should include age-appropriate activities and experiences.

These may include:

- School.
- Friends.
- Hobbies.
- Family interactions.
- Personal development.
- Other age-appropriate activities and events.

The available activities should reflect the character's stage of development.

## 8.11 Siblings and complex family structures

**CONFIRMED — Decision 029**

Family generation should support complex structures, including:

- Half-siblings.
- Step-siblings.
- Twins.
- Other plausible family relationships.

Family structures should be generated coherently.

## 8.12 Childhood and later life

Childhood experiences should have consequences that can influence later life.

The system should preserve the principle that upbringing influences opportunities without predetermining destiny.

---

# 9. World and Geographical System

## 9.1 Real-world geography

**CONFIRMED — Decision 006**

LRP should use real-world countries and cities.

The world should be based on recognizable geography rather than an entirely fictional setting.

## 9.2 Initial country coverage

**CONFIRMED — Decision 022**

The initial geographic direction is to include major countries across every continent.

This is a broad coverage requirement.

It does not mean every country must initially have exhaustive local content, every settlement represented or every regional system simulated in equal detail.

The exact initial country list remains to be established.

## 9.3 City generation and selection

**CONFIRMED — Decision 023**

Cities should be real places with realistic regional differences and living costs.

The initial implementation may use a curated selection of real cities.

City selection should consider meaningful differences in:

- Cost of living.
- Housing.
- Employment.
- Education.
- Local economy.
- Laws.
- Activities.
- Culture.
- Social circumstances.

The exact city list and depth of city-specific data remain unresolved.

**CONFIRMED — Decision 049** requires the initial geography to include major countries across every continent, represented by a curated selection of real cities, with geographical content expanded over time. Location must influence opportunities, living costs, employment, education, laws, culture and other gameplay systems. This initial coverage is part of the confirmed first-release scope; exhaustive detail for every location is not required.

## 9.4 Regional influence

Location should influence the character's available opportunities and circumstances.

Relevant areas include:

- Employment.
- Housing.
- Education.
- Cost of living.
- Laws.
- Economy.
- Travel.
- Activities.
- Culture.
- Social environment.

## 9.5 Nationality and citizenship

**CONFIRMED — Decision 024**

Birthplace determines the character's initial nationality and citizenship, with possible exceptions.

This is the selected default starting rule.

The exact exceptions, dual citizenship rules, parental citizenship effects and legal implementation remain to be designed.

The document should not assume that birthplace is an absolute rule without exceptions.

## 9.6 Languages

**CONFIRMED — Decision 040**

Languages should be generated based on birthplace and family background.

The game should account for the relationship between a character's location, cultural background and languages.

The initial language-generation rules and any future language-proficiency mechanics remain unresolved.

---

# 10. Major Gameplay Systems

The following systems form the intended overall game direction. **CONFIRMED — Decision 050** requires all major systems listed in the first-playable scope in Section 13 to be functional and integrated in the first playable release. The depth of each system may vary; technical milestone sequencing is allowed, but deferring a listed system to an unspecified later release is not.

## 10.1 Realism

**CONFIRMED — Decision 007**

LRP should aim for a high degree of realism.

Realism should apply to areas such as:

- Laws.
- Economics.
- Health.
- Society.
- Aging.
- Relationships.
- Employment.
- Business.
- Criminal risk.
- Legal consequences.

Realism must remain accessible and understandable as gameplay.

The goal is not to reproduce every real-world detail at the cost of playability.

## 10.2 Family simulation

**CONFIRMED — Decision 009**

Family is a major gameplay system.

It should include meaningful family relationships, support, conflict, family events, financial assistance, aging, death and continuity.

Family relationships should be distinct from general social relationships while remaining interconnected with them.

The system should support parents, siblings and extended family.

## 10.3 Romantic and social relationships

**CONFIRMED — Decision 010**

LRP should include extensive romantic and social relationships.

Potential areas include:

- Dating.
- Romance.
- Marriage.
- Divorce.
- Friendships.
- Compatibility.
- Jealousy.
- Arguments.
- Breakups.
- Relationship history.
- Children.
- Parenting.
- Social networks.
- Long-term consequences.

Relationships should develop over time and respond to the character's actions and circumstances.

Family relationships and romantic or social relationships should remain distinguishable within the overall simulation.

**CONFIRMED — Decision 047** requires multiple independently tracked relationship dimensions, not one aggregate relationship score. Dimensions include affection, trust, loyalty, attraction and resentment. They should interact meaningfully with relationship events, decisions, compatibility, conflict and long-term consequences. Exact scales, formulas and interaction rules remain unresolved.

**CONFIRMED — Decision 058** confirms these five dimensions as independently tracked, each with meaningful effects. They interact with compatibility, personal decisions, relationship events, conflict and reconciliation, stability and long-term consequences. Do not collapse them into one generic score. Exact scales, formulas, thresholds and balancing remain unresolved.

## 10.4 Education

**CONFIRMED — Decision 011**

The initial education system should be basic and accessible.

It should support:

- School attendance.
- Basic academic progression.
- University.
- Basic qualifications.
- Education-related opportunities.

The initial system should not become an excessively detailed academic simulator.

**CONFIRMED — Decision 033**

The initial education structure should be simplified and consistent worldwide.

This is an initial gameplay simplification. It does not mean real-world geography and regional differences should be ignored in every future expansion.

## 10.5 Careers and employment

**CONFIRMED — Decision 012**

The initial career system should support:

- Available jobs.
- Job requirements.
- Employment.
- Income.
- Promotions.
- Unemployment.
- Career progression.
- Leaving a job.
- Losing a job.

Advanced workplace simulation is deferred beyond the basic initial system.

Career opportunities should be influenced by relevant character and world circumstances.

## 10.6 Economy and personal finance

**CONFIRMED — Decision 013**

The economic system should be detailed and interconnected.

It should include relevant areas such as:

- Income.
- Household income.
- Expenses.
- Savings.
- Banking.
- Credit.
- Debt.
- Loans.
- Interest.
- Taxes.
- Inflation.
- Property.
- Investments.
- Assets.
- Business finances.
- Financial risk.

Individual, household, business and location-based financial systems should be integrated coherently.

The exact accounting rules, formulas, financial products and economic balancing remain to be designed.

**CONFIRMED — Decision 048** establishes one universal in-game monetary system rather than separate national currencies. Preserve realistic differences between countries and cities through local prices, wages, purchasing power, living costs, taxation and economic conditions.

**CONFIRMED — Decision 056** requires monetary amounts—including prices, wages, income, expenses, assets and other financial values—to be displayed using dollar-denominated amounts. This display convention does not identify the underlying currency as United States dollars, Canadian dollars or any other real-world currency. The underlying currency identity, currency symbol and exact formatting beyond dollar denomination remain unresolved; do not invent them.

**CONFIRMED — Decision 059** requires a highly detailed, interconnected economic simulation including personal and household income and expenses; savings and banking; credit, debt, loans and interest; taxes and regional taxation differences; inflation and changing economic conditions; property and real estate; investments and other assets; business finances, profitability and financial risk; regional wages and prices; living costs and purchasing power. These systems interact with employment, businesses, geography, family circumstances and personal financial decisions. Do not reduce the economy to a simple balance counter. Exact formulas, rates, market data and balancing remain unresolved.

**CONFIRMED — Decision 046** requires functional basic finances in the first playable release, including income, expenses and savings, with progression integrated with education and employment. Businesses and the wider economy must also be functional in that release under Decision 050.

## 10.7 Criminal gameplay and underground economy

**CONFIRMED — Decision 014**

Criminal gameplay is intended to be an extensive and important part of LRP.

It should not be limited to a collection of unrelated random crime buttons.

Potential gameplay areas include:

- Criminal activities.
- Drug dealing.
- Suppliers.
- Inventory.
- Customers.
- Individual transactions.
- Underground businesses.
- Criminal reputation.
- Gangs.
- Rivalries.
- Territory.
- Organized crime.
- Criminal enterprises.
- Police investigations.
- Arrests.
- Trials.
- Prison.
- Legal and personal consequences.

Criminal systems should interact with:

- The economy.
- Reputation.
- Location.
- Law enforcement.
- Relationships.
- Financial circumstances.
- Other life systems.

The exact criminal activities, progression systems, economic mechanics, legal rules and implementation priorities remain to be designed.

**CONFIRMED — Decision 061** requires a fully interconnected criminal economy, not isolated crime buttons or unrelated random events. The system includes suppliers and supply networks, customers and customer relationships, transactions, inventory and resource management, criminal businesses and operations, gangs and organizational structures, territory, rivalries and organized crime.

It must integrate with the wider economy, character finances and assets, reputation, relationships, geography and location, law enforcement, investigations, arrests, trials, prison, criminal consequences and long-term progression. These first-release systems must not be omitted or represented only by disconnected placeholders. Specific activities, progression, supplier/customer mechanics, police behavior, investigation algorithms, crime probabilities, legal procedures and balancing remain unresolved. Decision 061 supplements, and does not replace or weaken, Decisions 014 and 050.

## 10.8 Survival and expeditions

**CONFIRMED — Decision 015**

Survival gameplay should be optional.

It should not be mandatory for ordinary life progression.

The intended inspiration includes Oregon Trail-style expeditions and resource management.

Potential elements include:

- Food.
- Water.
- Equipment.
- Supplies.
- Weather.
- Illness.
- Injuries.
- Encounters.
- Planning.
- Resource management.
- Expedition risks.

The survival system should operate with appropriate time increments and meaningful consequences.

**CONFIRMED — Decision 062** requires both short, contained survival expeditions and longer journeys. Longer journeys involve more extensive preparation, route planning, supplies, resource management, weather, illness, injuries, encounters and cumulative consequences. Expeditions remain optional and must not be mandatory for ordinary life progression. Exact durations, resource quantities, difficulty and encounter probabilities remain unresolved.

## 10.9 Travel and relocation

**CONFIRMED — Decision 016**

LRP should support domestic and international travel.

Travel and relocation should interact with the world and the character's circumstances.

Potential elements include:

- Travel expenses.
- Moving between cities.
- Moving between countries.
- New opportunities.
- Changes in living circumstances.
- Immigration.
- Residency.
- Citizenship.

More sophisticated visa, residency and citizenship systems may be developed later.

The initial geographic system should not be mistaken for a requirement to simulate every immigration process in exhaustive detail immediately.

## 10.10 Health and mortality

**CONFIRMED — Decision 017**

The initial health system should be relatively simple.

It should support believable health and mortality outcomes without becoming a complicated medical simulator.

Initial areas include:

- Health.
- Aging.
- Basic illnesses.
- Injuries.
- Medical care.
- Mortality.
- Death.
- Lifestyle-related effects.
- Serious health events.

## 10.11 Natural death

**CONFIRMED — Decision 038**

Natural death should be determined through a combination of:

- Age.
- Health.
- Circumstances.
- Random events.

The exact mortality model and probability distributions remain unresolved.

**CONFIRMED — Decision 051** requires mortality and serious health events to consider age, health, lifestyle, personal circumstances, medical care and unpredictable events. Outcomes should use believable probabilities and meaningful consequences without requiring an excessively complex medical simulator.

## 10.12 Generational progression

**CONFIRMED — Decision 018**

LRP should support playable generational succession.

When a playable character dies, the player should be able to continue as one of that character's children.

The successor should have their own:

- Identity.
- Attributes.
- Relationships.
- Life progression.
- Opportunities.
- Financial circumstances.

Relevant family circumstances should persist.

Inheritance may include:

- Money.
- Property.
- Assets.
- Reputation.
- Relationships.

The exact inheritance and succession rules remain undecided.

The initial generational system should provide playable succession without requiring an elaborate dynasty-management simulator.

**CONFIRMED — Decision 052** reiterates that, on the playable character's death, the player can continue as one of their children. The successor inherits relevant family circumstances and may inherit money, property, assets and other applicable circumstances under realistic inheritance rules.

**CONFIRMED — Decision 063** requires the player to select an eligible child as successor when the character dies. If the player does not select one, the game applies a default successor-selection rule. Eligibility, the selection interface, default order and inheritance details remain unresolved; do not assume that the oldest child is selected automatically.

## 10.13 Contextual events

**CONFIRMED — Decision 019**

Random events should be influenced by the character's circumstances and history.

Relevant factors include:

- Age.
- Location.
- Wealth.
- Family.
- Relationships.
- Education.
- Career.
- Criminal activity.
- Previous decisions.
- Other relevant circumstances.

Events should have immediate effects and may create longer event chains.

The game should avoid making all characters experience identical events regardless of their lives.

## 10.14 Randomness and probability

**CONFIRMED — Decision 039**

Randomness should use realistic probability distributions with substantial variety.

Events should be believable within their context.

The system should provide variety without making every unusual event impossible.

The exact distributions, weighting, balancing and probability formulas remain unresolved.

**CONFIRMED — Decision 053** further requires context-sensitive probability distributions, varied event frequency, long-term event chains and protection against repetitive events. Event context includes age, location, wealth, family, relationships, education, career, criminal activity, previous decisions and other relevant circumstances.

## 10.15 Mature content

**CONFIRMED — Decision 020**

LRP is intended for adults and may address a broad range of mature life experiences.

These may include:

- Sexuality and relationships.
- Drugs.
- Addiction.
- Crime.
- Violence.
- Financial hardship.
- Exploitation.
- Family breakdown.
- Incarceration.
- Other mature experiences.

The specific presentation and implementation of individual content areas remain subject to detailed design.

## 10.16 Business management

**CONFIRMED — Decision 060**

The first playable release must include a functional business system supporting:

- Business ownership and management.
- Employees and operating expenses.
- Revenue, profit and losses.
- Business growth and failure.
- Management decisions and competition.
- Market conditions.
- Multiple business industries.
- Complex business operations.

Industries should have meaningful differences in operating requirements, expenses, risks, opportunities and potential returns. Business operations must integrate with the wider economic simulation and relevant character, financial and gameplay systems. The approved industry list and detailed mechanics remain unresolved; do not invent them. The business system must not be deferred beyond the first playable release.

---

# 11. Saving and Life Continuity

## 11.1 Multiple independent saved lives

**CONFIRMED — Decision 021**

The game should support multiple independent saved lives.

Each save should preserve the state of its own life.

Relevant saved information includes:

- Character.
- Family.
- Attributes.
- Relationships.
- Finances.
- Progression.
- Location.
- Events.
- Generational history.

## 11.2 Save independence

Switching between saved lives must not overwrite or unintentionally alter another saved life.

Each life should remain independently accessible.

## 11.3 Save continuity

A saved life should retain enough information to continue its simulation coherently.

Generational history and relevant family circumstances should remain available where needed for succession.

## 11.4 Backup and export

**CONFIRMED — Decision 055** requires automatic saving, manual saving and user-controlled backup/export, in addition to the multiple independent playable lives already confirmed by Decision 021.

Each saved life must preserve its character, family, relationships, finances, progression, location, events and generational history. The exact save limit, export format, import behavior, compatibility and integrity protections remain unresolved.

## 11.5 Configurable independent save slots

**CONFIRMED — Decision 064**

Players can configure the number of independent saved lives, subject to practical device-storage limitations. Each saved life independently preserves its character identity and attributes, family, relationships, finances and assets, life progression, location, events and decisions, and generational history.

Automatic saving, manual saving and user-controlled backup/export remain required. Do not invent a minimum or maximum number of slots, storage quota, export format or backup implementation.

---

# 12. Additional Everyday Life Systems

The original blueprint identified several additional gameplay areas as potential parts of the broader simulation.

They should remain visible in the design rather than disappearing during consolidation.

These areas are **proposed or subject to further specification**, unless explicitly confirmed elsewhere in this document.

Potential systems include:

- Personal possessions.
- Vehicles.
- Housing and property ownership.
- Retirement.
- Everyday activities.
- Hobbies.
- Lifestyle choices.
- Personal spending.
- Household responsibilities.
- Other ordinary life experiences.

These systems may interact with finances, relationships, location, health and life progression.

Their precise scope and implementation priority remain unresolved.

---

# 13. Initial Playable Version: Scope and Priorities

## 13.1 Purpose

The first playable release must establish a stable, coherent foundation and include every major system specified in Decision 050. All listed systems must be functional and integrated, though they do not need equal depth. Development may proceed through technical milestones and progressive integration; this is not a requirement to implement every system simultaneously. It is not permission to defer any listed system beyond the first playable release.

## 13.2 Confirmed first-playable scope

The first playable release must include:

1. Character creation and family generation.
2. Childhood and life progression.
3. Education and careers.
4. Family, friendships and romantic relationships.
5. Personal finances and the economy.
6. Businesses.
7. Criminal activities and the underground economy.
8. Gangs, rivalries and organized crime.
9. Geography, travel and relocation.
10. Optional survival expeditions.
11. Health, aging and mortality.
12. Random events and long-term consequences.
13. Saving and loading.
14. Generational succession.

This list makes the specified major systems explicit first-release requirements. “Functional” means a system supports meaningful play and interacts with relevant other systems; superficial or disconnected placeholders do not satisfy the requirement. Detailed acceptance criteria and depth may be refined without removing a listed system.

The first-playable versions must also satisfy the new system-depth decisions: the economy is detailed and interconnected; businesses include ownership, employees, expenses, revenue, profit/loss, growth/failure, management, competition, markets, multiple differentiated industries and complex operations; criminal play is a connected economy including networks, customers, inventory, organizations, territory and justice-system consequences; survival includes both short expeditions and longer journeys; succession lets the player choose an eligible child and defines a default selection behavior; and independent save slots are configurable within practical device-storage limits, with automatic/manual saving and backup/export. The exact mechanics left open by Decisions 056–064 remain unresolved.

## 13.3 Foundational integration requirements

The initial architecture and staged implementation should support coherent integration across the complete confirmed scope.

For example:

- Character identity should accommodate geographical and cultural information.
- Family generation should accommodate complex family structures.
- Time progression should allow more detailed time scales.
- Financial systems should be capable of future expansion.
- Relationship data should support more than one relationship category.
- Event systems should be capable of using character circumstances and history.
- Save data should support future character and family development.
- The life history should be capable of recording important events.

These are integration requirements for the first playable release, not authorization to begin implementation without the project owner's explicit approval.

## 13.4 Scope beyond the first playable release

After the first playable release, later expansion may deepen and broaden existing systems, improve content coverage, or add features not required for that release. Examples include:

- Hidden personality traits.
- Advanced procedural world generation.
- Greater geographic coverage and location-specific content.
- More detailed business, criminal, legal, survival, travel, health and relationship mechanics.

Further depth is not a reason to omit the functional first-release versions of confirmed major systems. Hidden personality traits remain outside the initial visible attribute design and are not a confirmed requirement.

---

# 14. Development Philosophy and Future Implementation

## 14.1 Staged development

The project should proceed through controlled stages.

The recommended technical sequence is:

1. Complete the core design.
2. Establish the foundational architecture.
3. Implement character creation and family generation.
4. Implement the primary life progression and time systems.
5. Implement foundational attributes, activities and events.
6. Implement family and relationship foundations.
7. Implement initial education, employment and finances.
8. Add functional business, criminal, travel, survival, health and mortality systems.
9. Establish reliable multiple-life saving, backup/export and generational succession.
10. Integrate and test cross-system consequences across every first-release system.
11. Optimize and refine the complete experience.

This is a proposed sequence, not a final technical implementation plan. The order may change, but every system in Section 13 must be functional and integrated before the first playable release. Gameplay implementation requires the project owner's explicit authorization.

## 14.2 Modular systems

The eventual implementation should separate major responsibilities into understandable, maintainable systems.

Potential system boundaries include:

- Character generation.
- Family generation.
- Time progression.
- Character attributes.
- Life stages.
- Education.
- Careers.
- Relationships.
- Family simulation.
- Finance.
- Businesses.
- Criminal gameplay.
- Travel.
- Survival.
- Events.
- Health and mortality.
- Generational succession.
- Saving and loading.
- User interface.

The exact architecture and technical boundaries remain for the development-planning phase.

## 14.3 Testing and reliability

The eventual development process should include testing for:

- Correct character generation.
- Consistent family structures.
- Age and time progression.
- Relationship changes.
- Financial calculations.
- Event outcomes.
- Death and succession.
- Save independence.
- Save continuity.
- Cross-system interactions.
- Regression prevention.

The project should not treat a feature as complete merely because its interface appears to work.

---

# 15. Formal Design Decision Register

This register is the consolidated record of the 64 confirmed decisions.

The original decisions 001–021 are retained. Questionnaire 002 established decisions 022–040, Decisions 041–055 were added in version 0.4.0, and Decisions 056–064 are added in version 0.5.0.

## Original and Questionnaire 001 decisions

| No. | Decision | Status |
|---|---|---|
| 001 | Classic text-based life-simulation presentation | CONFIRMED |
| 002 | Annual aging with multiple activities and specialized time scales | CONFIRMED |
| 003 | All new playable characters begin at birth, age zero | CONFIRMED |
| 004 | Seven initial visible attributes: Health, Fitness, Appearance, Intelligence, Happiness, Charisma and Reputation | CONFIRMED |
| 005 | Player selects a broad socioeconomic background; the game procedurally generates the specific family and circumstances | CONFIRMED |
| 006 | Real-world countries and cities, with progressive geographic expansion | CONFIRMED |
| 007 | High realism across major gameplay systems while remaining accessible | CONFIRMED |
| 008 | Detailed childhood experiences and development | CONFIRMED |
| 009 | Extensive family simulation, including relationships, family events, aging and continuity | CONFIRMED |
| 010 | Extensive romantic and social relationships | CONFIRMED |
| 011 | Basic initial education system | CONFIRMED |
| 012 | Basic initial career and employment progression | CONFIRMED |
| 013 | Detailed interconnected economic and financial systems | CONFIRMED |
| 014 | Extensive criminal and underground-economy gameplay | CONFIRMED |
| 015 | Optional Oregon Trail-inspired survival and expedition gameplay | CONFIRMED |
| 016 | Domestic and international travel and relocation | CONFIRMED |
| 017 | Simple initial health and mortality system | CONFIRMED |
| 018 | Playable succession through a character's children | CONFIRMED |
| 019 | Contextual events influenced by circumstances and history | CONFIRMED |
| 020 | Mature content intended for an adult audience | CONFIRMED |
| 021 | Multiple independent saved lives | CONFIRMED |

## Questionnaire 002 decisions

| No. | Decision | Status |
|---|---|---|
| 022 | Initial country coverage should include major countries across every continent | CONFIRMED |
| 023 | Use real cities with realistic regional differences and living costs | CONFIRMED |
| 024 | Birthplace determines initial nationality and citizenship, with possible exceptions | CONFIRMED |
| 025 | Generate names appropriate to nationality, culture and region | CONFIRMED |
| 026 | Generate full identity, including family origins and cultural background | CONFIRMED |
| 027 | Procedurally generate plausible birth circumstances, including hospital, home and other situations | CONFIRMED |
| 028 | Parents primarily support the player's childhood | CONFIRMED |
| 029 | Support complex family structures, including half-siblings, step-siblings and twins | CONFIRMED |
| 030 | Family circumstances influence the character without determining their destiny | CONFIRMED |
| 031 | Use infancy, childhood, adolescence, adulthood and old age as the five main life stages | CONFIRMED |
| 032 | Include age-appropriate childhood activities, school, friends, hobbies and family interactions | CONFIRMED |
| 033 | Use one simplified education structure worldwide initially | CONFIRMED |
| 034 | Childhood events occur throughout childhood, not just once per year | CONFIRMED |
| 035 | Characters gradually gain independence with age | CONFIRMED |
| 036 | Combine a dashboard and chronological timeline interface | CONFIRMED |
| 037 | Maintain detailed life history covering important events, relationships and decisions | CONFIRMED |
| 038 | Natural death depends on age, health, circumstances and random events | CONFIRMED |
| 039 | Use realistic probability distributions with substantial variety | CONFIRMED |
| 040 | Generate languages based on birthplace and family background | CONFIRMED |

## New confirmed decisions

| No. | Decision | Status |
|---|---|---|
| 041 | Every character has a detailed identity: full name, date of birth, birthplace, nationality, citizenship, sex, family origins and cultural background; generate names, identities and cultural backgrounds consistently with birthplace and family origins | CONFIRMED |
| 042 | Retain seven starting socioeconomic categories—Extremely poor, Poor, Working-class, Middle-class, Upper-middle-class, Wealthy and Extremely wealthy—and generate realistic varied income, assets, housing, parental occupations and family circumstances appropriate to the category | CONFIRMED |
| 043 | Fixed life-stage ranges: Infancy 0–2, Childhood 3–11, Adolescence 12–17, Adulthood 18–64, Old age 65+ | CONFIRMED |
| 044 | Use 0–100 scales for the seven visible attributes; changes are gradual and realistic, with meaningful gameplay effects | CONFIRMED |
| 045 | Multiple activities per year; activities consume time or opportunities according to their nature; preserve annual life progression and specialized time scales | CONFIRMED |
| 046 | Functional basic education, career and finance systems—including realistic qualifications, employment, income, expenses, savings and progression—are required in the first playable release and may deepen later | CONFIRMED |
| 047 | Relationships use multiple independently tracked dimensions, including affection, trust, loyalty, attraction and resentment, interacting with events, decisions, compatibility, conflict and long-term consequences | CONFIRMED |
| 048 | Use one universal currency; retain regional economic differences through local prices, wages, purchasing power, living costs, taxation and economic conditions; currency name and detailed balance remain open | CONFIRMED |
| 049 | Initially include major countries across every continent with curated real cities; expand geography over time; location influences opportunities, costs, employment, education, laws, culture and other systems | CONFIRMED |
| 050 | First playable release includes functional, integrated character/family, life progression, education/careers, relationships, finances/economy, businesses, criminal/underground economy, gangs/rivalries/organized crime, geography/travel/relocation, optional survival, health/mortality, contextual events, saves and generational succession; implementation may be staged and system depth may vary | CONFIRMED |
| 051 | Mortality and serious health events consider age, health, lifestyle, personal circumstances, medical care and unpredictable events, with believable probabilities and meaningful consequences | CONFIRMED |
| 052 | On playable-character death, continue as one of their children; successors inherit relevant family circumstances and may inherit money, property, assets and other applicable circumstances under realistic rules | CONFIRMED |
| 053 | Random events use context-sensitive probability distributions, varied frequency, long-term chains and anti-repetition protection, reflecting relevant character circumstances and history | CONFIRMED |
| 054 | Use a hybrid dashboard and chronological timeline, character profiles, accessible navigation and contextual activity screens; preserve classic text-based presentation | CONFIRMED |
| 055 | Support multiple independent lives, automatic and manual saving, and user-controlled backup/export; preserve character, family, relationships, finances, progression, location, events and generational history | CONFIRMED |

## New confirmed decisions — Version 0.5.0

| No. | Decision | Status |
|---|---|---|
| 056 | Use one universal in-game monetary system; dollar-denominated display for all monetary amounts is confirmed and does not imply a real-world currency; underlying currency identity and any symbol/formatting details not established by that display convention remain unresolved | CONFIRMED |
| 057 | Seven visible attributes retain 0–100 scales and have meaningful broad and system-specific effects on outcomes, opportunities, events and character development; formulas and balancing remain unresolved | CONFIRMED |
| 058 | Independently track Affection, Trust, Loyalty, Attraction and Resentment, each with meaningful effects; dimensions interact with compatibility, decisions, events, conflict/reconciliation, stability and long-term consequences and are not collapsed to one score | CONFIRMED |
| 059 | Provide a highly detailed interconnected economic simulation including personal/household finances, banking, credit/debt, loans/interest, taxes, inflation, real estate, investments/assets, business finances/profitability/risk and regional wages/prices/living costs/purchasing power; do not reduce it to a balance counter; exact formulas and rates remain unresolved | CONFIRMED |
| 060 | First playable release has a functional business system with ownership/management, employees, expenses, revenue, profit/loss, growth/failure, decisions, competition, market conditions, multiple differentiated industries and complex operations; exact industry list/mechanics remain unresolved | CONFIRMED |
| 061 | Criminal gameplay is a fully interconnected economy with suppliers/networks, customers/relationships, transactions, inventory/resources, criminal businesses/operations, gangs/organizations, territory and rivalries; integrate with the economy, finances/assets, reputation, relationships, geography, law enforcement, investigations, arrests, trials, prison and long-term consequences; supplements Decisions 014 and 050 | CONFIRMED |
| 062 | Optional survival supports both short contained expeditions and longer journeys involving preparation, route planning, supplies, resource management, weather, illness, injuries, encounters and cumulative consequences; durations and balancing remain unresolved | CONFIRMED |
| 063 | On death, the player selects an eligible child as successor; if none is selected, apply a default rule; eligibility, interface, default order and inheritance details remain unresolved, and the eldest child is not presumed to be the default | CONFIRMED |
| 064 | Let players configure the number of independent saved lives within practical device-storage limits; each save preserves its own identity/attributes, family, relationships, finances/assets, progression, location, events/decisions and generational history; retain autosave, manual save and user-controlled backup/export without inventing limits or formats | CONFIRMED |

**Register integrity requirement:** Decisions 001–064 must not be silently deleted, renumbered, weakened or replaced in subsequent specification revisions. Any future change must be explicitly approved and recorded in the decision history.

---

# 16. Outstanding Design Questions

The following matters remain open. A confirmed high-level direction does not automatically settle the detailed mechanics.

## 16.1 Character creation and identity

- Which nationality and citizenship exceptions should exist?
- How should dual citizenship be represented?
- How should family origins and cultural background be generated?
- How should confirmed identity fields be procedurally generated and how should date of birth be represented?

## 16.2 Family generation

- What financial boundaries and distributions distinguish the seven confirmed socioeconomic categories?
- How should household wealth be generated?
- How should family structures and sibling age differences be distributed?
- How should absent parents and deceased parents be represented?
- How should stepparent and half-sibling relationships be generated?
- How much independent simulation should different family members receive?
- Which family interactions should be available at each age?
- How should family relationship values work?

## 16.3 Geography

- Which exact countries should be included initially?
- Which real cities should be represented?
- How many cities should each country initially contain?
- How should city-level cost of living be calculated?
- How should regional laws and opportunities differ?
- How should rural areas, suburbs and smaller towns be represented?
- Which countries and cities should be added in later expansions?

## 16.4 Languages

- How should a character's initial languages be selected?
- How should multiple family languages be handled?
- Should language proficiency be represented?
- Should language affect employment, education, travel or social opportunities?

## 16.5 Time and activities

- How should time and opportunity costs vary by activity and age while respecting annual progression?
- Which activities should be available at each life stage?
- How should events occurring between birthdays be scheduled?
- How should simultaneous or overlapping systems be coordinated?

## 16.6 Attributes and character development

- How do attributes change?
- Which activities affect each attribute?
- How do attributes influence opportunities and outcomes?
- How should broad and system-specific effects be balanced across outcomes and events?
- What attribute formulas, thresholds and modifiers should be used?
- Are any additional visible attributes desired in a future approved revision?

## 16.7 Education

- What is the exact simplified worldwide education structure?
- At what ages should school and university become available?
- How should academic performance work?
- Which qualifications should exist?
- How should education influence employment?

## 16.8 Careers

- Which jobs should exist initially?
- What are their requirements and income ranges?
- How should promotions work?
- How should unemployment and job loss be determined?
- How should careers interact with education and location?

## 16.9 Relationships

- What scales or formulas should be used for the confirmed relationship dimensions?
- How should compatibility be calculated across independently tracked dimensions?
- How should dating, marriage and divorce work?
- How should friendships develop?
- How should jealousy, conflict and reconciliation work?
- How should relationships persist through relocation and aging?
- How should relationship history affect future events?

## 16.10 Economy

- What is the underlying identity of the universal currency?
- What currency symbol and exact formatting details beyond the confirmed dollar-denominated display should be used?
- How should income and expenses be calculated?
- How should banking, credit and loans work?
- How should taxes and inflation be represented?
- How should property values and investments change?
- How should household finances interact with family members?
- How should business finances differ from personal finances?
- What economic formulas, tax/interest rates, regional datasets and balancing values should be used?

## 16.11 Criminal gameplay

- Which criminal activities should be available?
- How should suppliers, networks, customers, transactions and inventory/resource management work?
- How should criminal businesses, operations and organizational structures develop?
- How should criminal reputation develop?
- How should gangs, rivalries and territory work?
- How should investigations and police detection operate?
- How should arrests, trials and sentences be determined?
- How should prison gameplay work?
- What functional depth and content should each connected criminal sub-system have in the first playable release?
- What investigation algorithms, police behavior, crime probabilities and legal procedures should be used?

## 16.12 Survival

- How should short expeditions differ from longer journeys in duration, preparation and progression?
- How should expeditions begin and how should routes be planned?
- Which resources should be tracked?
- What resource quantities and consumption rules should apply?
- How should difficulty and weather, illness, injury and encounter probabilities work?
- How should expedition success and failure be determined?
- How should survival gameplay interact with ordinary life progression?

## 16.13 Travel and immigration

- How should travel costs be calculated?
- Which travel methods should exist?
- How should relocation work?
- How should immigration and residency be represented?
- Which visa and citizenship mechanics should be included initially or deferred?

## 16.14 Health and mortality

- What illnesses and injuries should be represented initially?
- How should medical care work?
- How should lifestyle influence health?
- How should mortality probabilities be calculated?
- How should sudden death and serious health events be represented?

## 16.15 Generational succession

- What are the eligibility requirements for selecting a child as successor?
- What selection interface and default successor-selection order should apply if the player does not choose?
- How should inheritance be calculated?
- How should property, businesses, debt and other assets transfer?
- How should reputation and relationships persist?
- What happens when a character dies without eligible children?

## 16.16 Events and randomness

- How should event frequency be determined?
- How should event probabilities vary by age and circumstances?
- How should event chains be stored and continued?
- How should the game prevent repetitive events?
- How should unusual but plausible events be balanced?

## 16.17 Interface

- What should the final navigation structure be?
- Which dashboard information should always be visible?
- How should the chronological timeline be organized?
- How should detailed life history be accessed?
- How should complex systems be presented on mobile?

## 16.18 Saving and continuity

- What configurable minimum and maximum save-slot counts and storage limits should apply?
- Which backup/export formats and import safeguards should be used?
- What should happen when a save becomes incompatible with a future game version?
- What save-integrity protections are required?

## 16.19 Initial playable release

- What functional minimum depth and acceptance criteria should each confirmed major system meet in the first release?
- Which non-mandatory advanced mechanics should be deferred while preserving every confirmed first-release system?
- What constitutes a complete first playable life?
- What minimum level of content is necessary for meaningful replayability?

These questions should be resolved through deliberate design work. They must not be silently answered by implementation assumptions.

## 16.20 Business management

- Which industries should be available in the first playable release?
- How should operating requirements, employee management, costs, revenues, competition, markets, risks and returns differ by industry?
- What business-management decisions and failure/growth rules should be used?

The system directions, first-release inclusion, dollar-denominated display, attribute scales/effect requirements, five relationship dimensions, economic scope, business and criminal system requirements, short/long expedition types, player-selected succession, configurable saves, automatic/manual saving and backup/export have been confirmed. Open items above concern implementation depth, balancing, content selection and technical details, not whether those approved requirements apply.

---

# 17. Version History and Change Control

## 17.1 Version 0.1 — Initial project blueprint

Established the original project identity, objectives, development restrictions, core gameplay philosophy, text-based presentation, annual aging, birth as the starting point, seven initial attributes and procedural family generation.

It also established the initial-scope recommendations, development philosophy and outstanding design questions.

Generational progression was described as a potential future system rather than a confirmed playable-succession requirement.

## 17.2 Version 0.2 — Expanded design decisions

Expanded the initial five decisions into 21 confirmed decisions.

The major developments included:

- Real-world geography.
- High realism.
- Detailed childhood.
- Extensive family and relationship systems.
- Education and careers.
- Detailed economy.
- Extensive criminal gameplay.
- Optional survival.
- Travel and relocation.
- Health and mortality.
- Playable generational succession.
- Contextual events.
- Mature content.
- Multiple independent saved lives.

**Explicit design evolution:** Playable generational succession became a confirmed gameplay direction in Decision 018. This superseded the earlier status of generational progression as merely a potential future system.

The confirmation did not automatically make elaborate dynasty management part of the first playable release.

## 17.3 Version 0.3 — Questionnaire 002 integration

Added 19 confirmed decisions, numbered 022–040.

These decisions established additional requirements for:

- Country coverage.
- Citizenship.
- Real cities.
- Regional naming.
- Character identity.
- Birth circumstances.
- Parent simulation scope.
- Complex family structures.
- Family influence.
- Life stages.
- Childhood activities.
- Simplified worldwide education.
- Childhood event frequency.
- Gradual independence.
- Dashboard and timeline presentation.
- Detailed life history.
- Natural mortality.
- Probability distributions.
- Language generation.

## 17.4 Version 0.3.1 — Corrected consolidation

This revision restores and clarifies material from the original blueprint that was weakened or omitted during consolidation.

Corrections include:

- Restoring the five core gameplay philosophy principles.
- Preserving the original project objectives and development restrictions.
- Restoring the detailed proposed interface organization.
- Preserving the original detailed life-stage concepts alongside the five selected major stages.
- Restoring parent characteristics and household-generation details.
- Clarifying the distinction between limited independent parent simulation and the wider family-aging and family-life requirements.
- Restoring family interactions and individual family relationships.
- Preserving childhood consequences and examples.
- Restoring additional everyday-life systems as proposals.
- Restoring the original initial playable-version recommendations.
- Separating confirmed long-term systems from first-release implementation priorities.
- Restoring the proposed staged development philosophy.
- Consolidating all 40 confirmed decisions.
- Retaining unresolved design questions rather than silently deciding them.

## 17.5 Version 0.4.0 — Decisions 041–055

Added the 15 newly confirmed decisions, numbered 041–055, while preserving Decisions 001–040 and all established objectives and gameplay direction.

The new decisions establish:

- Detailed character identity fields and consistent generation.
- The seven named socioeconomic categories and household-generation dimensions.
- Exact life-stage age boundaries and 0–100 attribute scales.
- Activities consuming time or opportunities within annual life progression.
- Functional basic education, careers and finances in the first playable release.
- Multi-dimensional relationship tracking.
- A universal currency with regional economic variation.
- Curated major-country coverage across all continents.
- Functional inclusion of all major gameplay systems in the first playable release, including businesses, organized crime, travel and optional survival.
- Expanded mortality, inheritance and contextual-event requirements.
- A hybrid dashboard/timeline interface.
- Automatic and manual saves plus user-controlled backup/export.

**Explicit scope refinement:** Decision 050 supersedes earlier recommendations that treated criminal gameplay, business management, travel, survival or other confirmed major systems as optional first-release deferrals. Every listed system must be functional and integrated in the first playable release, though development may be staged and system depth may vary. This does not require simultaneous implementation.

## 17.6 Version 0.5.0 — Decisions 056–064

Retains confirmed Decisions 001–055 and adds nine confirmed decisions, numbered 056–064.

Version 0.5.0:

- Clarifies dollar-denominated monetary display while leaving the underlying currency identity unresolved.
- Expands attribute-effect and independent relationship-dimension requirements.
- Establishes a highly detailed interconnected economic simulation.
- Expands functional first-release business and criminal-economy requirements.
- Confirms both short and long optional survival expeditions.
- Confirms player-selected generational succession with an unresolved default rule.
- Establishes configurable independent save slots, subject to practical device storage, while retaining automatic/manual saving and backup/export.
- Updates the roadmap, traceability register, Copilot instructions and project status.

This is a documentation update only. It does not claim or authorize implementation of any gameplay system.

## 17.7 Future change-control requirements

Future revisions should:

1. Preserve all previously confirmed decisions unless the project owner explicitly changes them.
2. Record newly confirmed decisions with unique numbers.
3. Identify superseded decisions and explain why they changed.
4. Distinguish confirmed decisions from proposals.
5. Preserve deferred features in the broader design.
6. Record changes to implementation priority separately from changes to gameplay direction.
7. Check the full document for contradictions after every major revision.
8. Maintain a traceable version history.
9. Avoid shortening sections in ways that remove established gameplay requirements.
10. Never treat an omission from a later document as proof that a previous requirement was cancelled.
11. Preserve the requirement that every Decision 050 system is functional and integrated in the first playable release.
12. Preserve Decisions 056–064 and their unresolved details unless the project owner explicitly changes them.

---

# 18. Final Project Direction

LRP should simulate a life, not simply present a sequence of unrelated random events.

The character should be born into a procedurally generated family and set of circumstances. Their identity, family background, location and childhood should establish the starting conditions of their life.

As the character grows, they should gain independence, experience events, develop relationships, pursue education, work, manage money and make decisions.

They should be able to follow conventional or unconventional paths, experience success or failure, build relationships, create a family, travel, engage in business or criminal activity, and encounter opportunities and setbacks.

Their decisions and circumstances should affect their future.

The world should respond to their actions. Relationships should have continuity. Financial decisions should matter. Events should reflect personal history. Family members should have their own identities and lives. Aging and death should have consequences.

When a character dies, the player should be able to continue through a child and experience the next generation with relevant family history and circumstances preserved.

The game should offer substantial freedom while maintaining believable systems and meaningful consequences.

The ultimate objective is a coherent, replayable life simulation in which different starting circumstances, choices, opportunities and random events can produce genuinely different lives.

**This document is the consolidated design baseline. It does not itself authorize application implementation. Begin gameplay implementation only when the project owner explicitly authorizes it. Remaining open details must be recorded and resolved without silently changing confirmed decisions.**