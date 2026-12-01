package com.dizzyvy.lrp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.dizzyvy.lrp.contracts.persistence.LifeSnapshotStore
import com.dizzyvy.lrp.domain.attributes.VisibleAttribute
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.lifecycle.lifeStage
import com.dizzyvy.lrp.domain.time.GregorianCalendarPolicy
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.data.local.LrpDatabase
import com.dizzyvy.lrp.data.local.RoomLifeSnapshotStore
import com.dizzyvy.lrp.data.local.RoomLifeHistoryStore
import com.dizzyvy.lrp.contracts.history.LifeHistoryEntry
import com.dizzyvy.lrp.contracts.history.LifeHistoryStore
import com.dizzyvy.lrp.domain.identity.LifeHistoryId
import com.dizzyvy.lrp.simulation.life.LifeApplicationService
import com.dizzyvy.lrp.simulation.life.LifeApplicationSession
import com.dizzyvy.lrp.domain.crime.CriminalActivityType
import com.dizzyvy.lrp.domain.crime.CriminalRisk
import com.dizzyvy.lrp.domain.survival.ExpeditionType
import com.dizzyvy.lrp.domain.crime.JusticeCaseStatus
import com.dizzyvy.lrp.domain.business.BusinessIndustry
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.career.JobId
import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.career.EmploymentStatus
import com.dizzyvy.lrp.domain.education.QualificationId
import com.dizzyvy.lrp.domain.education.EducationState
import com.dizzyvy.lrp.domain.education.EducationStatus
import com.dizzyvy.lrp.game.life.AnnualLifeHandler
import com.dizzyvy.lrp.game.relationships.RelationshipHandler
import com.dizzyvy.lrp.game.career.EducationHandler
import com.dizzyvy.lrp.game.career.EmploymentHandler
import kotlinx.coroutines.launch
import java.util.UUID
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    private val database by lazy {
        Room.databaseBuilder(applicationContext, LrpDatabase::class.java, "lrp.db").build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LrpTheme {
                LrpApp(
                    RoomLifeSnapshotStore(database.lifeSnapshotDao()),
                    RoomLifeHistoryStore(database.lifeHistoryDao()),
                )
            }
        }
    }
}

private object NesPalette {
    val dark = Color(0xFF101820)
    val panel = Color(0xFF202A35)
    val border = Color(0xFFF8F8F8)
    val red = Color(0xFFE7473C)
    val blue = Color(0xFF2F80ED)
    val yellow = Color(0xFFF6C945)
    val green = Color(0xFF58C8A6)
    val text = Color(0xFFF8F8F8)
}

@Composable
private fun LrpTheme(content: @Composable () -> Unit) {
    val colors = lightColorScheme(
        primary = NesPalette.red,
        onPrimary = NesPalette.text,
        secondary = NesPalette.blue,
        onSecondary = NesPalette.text,
        tertiary = NesPalette.yellow,
        background = NesPalette.dark,
        onBackground = NesPalette.text,
        surface = NesPalette.panel,
        onSurface = NesPalette.text,
        surfaceVariant = NesPalette.panel,
        outline = NesPalette.border,
    )
    val baseTypography = Typography()
    val typography = baseTypography.copy(
        displayLarge = baseTypography.displayLarge.copy(fontFamily = FontFamily.Monospace),
        displayMedium = baseTypography.displayMedium.copy(fontFamily = FontFamily.Monospace),
        displaySmall = baseTypography.displaySmall.copy(fontFamily = FontFamily.Monospace),
        headlineLarge = baseTypography.headlineLarge.copy(fontFamily = FontFamily.Monospace),
        headlineMedium = baseTypography.headlineMedium.copy(fontFamily = FontFamily.Monospace),
        headlineSmall = baseTypography.headlineSmall.copy(fontFamily = FontFamily.Monospace),
        titleLarge = baseTypography.titleLarge.copy(fontFamily = FontFamily.Monospace),
        titleMedium = baseTypography.titleMedium.copy(fontFamily = FontFamily.Monospace),
        titleSmall = baseTypography.titleSmall.copy(fontFamily = FontFamily.Monospace),
        bodyLarge = baseTypography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
        bodyMedium = baseTypography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
        bodySmall = baseTypography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        labelLarge = baseTypography.labelLarge.copy(fontFamily = FontFamily.Monospace),
        labelMedium = baseTypography.labelMedium.copy(fontFamily = FontFamily.Monospace),
        labelSmall = baseTypography.labelSmall.copy(fontFamily = FontFamily.Monospace),
    )
    MaterialTheme(
        colorScheme = colors,
        typography = typography,
        content = content,
    )
}

@Composable
private fun NesCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = NesPalette.panel,
            contentColor = NesPalette.text,
        ),
        border = BorderStroke(2.dp, NesPalette.border),
        content = content,
    )
}

private enum class AppSection {
    DASHBOARD,
    PROFILE,
    TIMELINE,
    FAMILY,
    FINANCES,
    CRIME,
    WORLD,
}

@Composable
fun LrpApp(
    snapshotStore: LifeSnapshotStore? = null,
    historyStore: LifeHistoryStore? = null,
) {
    var session by remember { mutableStateOf<LifeApplicationSession?>(null) }
    var currentDate by remember { mutableStateOf(GregorianDate(2025, 1, 1)) }
    var section by remember { mutableStateOf(AppSection.DASHBOARD) }
    var saveStatus by remember { mutableStateOf("") }
    var historyStatus by remember { mutableStateOf("") }
    var historyTimeline by remember { mutableStateOf<List<String>>(emptyList()) }
    var activeLifeId by remember { mutableStateOf(LifeId("life-1")) }
    var savedLifeIds by remember { mutableStateOf<List<LifeId>>(emptyList()) }
    var socioeconomicBackground by remember {
        mutableStateOf(SocioeconomicBackground.MIDDLE_CLASS)
    }
    var parentCount by remember { mutableStateOf(2) }
    var siblingCount by remember { mutableStateOf(0) }
    var identityName by remember { mutableStateOf("Alex Morgan") }
    var identityBirthplace by remember { mutableStateOf("Sample City") }
    var identityNationality by remember { mutableStateOf("Sample Nationality") }
    var identityCitizenship by remember { mutableStateOf("Sample Citizenship") }
    var identitySex by remember { mutableStateOf("Sample sex") }
    var identityFamilyOrigins by remember { mutableStateOf("Sample family origins") }
    var identityCulturalBackground by remember { mutableStateOf("Sample cultural background") }
    val service = remember {
        LifeApplicationService(
            AnnualLifeHandler(),
            RelationshipHandler(),
            EducationHandler(),
            EmploymentHandler(),
        )
    }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(snapshotStore) {
        snapshotStore?.let { store ->
            savedLifeIds = store.lifeIds()
        }
    }

    fun startLife() {
        activeLifeId = LifeId(UUID.randomUUID().toString())
        session = service.createSeedLife(
            activeLifeId,
            currentDate,
            socioeconomicBackground,
            parentCount,
            siblingCount,
        )
        identityName = "Alex Morgan"
        identityBirthplace = "Sample City"
        identityNationality = "Sample Nationality"
        identityCitizenship = "Sample Citizenship"
        identitySex = "Sample sex"
        identityFamilyOrigins = "Sample family origins"
        identityCulturalBackground = "Sample cultural background"
        historyTimeline = session?.timeline ?: emptyList()
        saveStatus = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NesPalette.dark)
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "LRP // LIFE SYSTEM",
            style = MaterialTheme.typography.headlineMedium.copy(
                color = NesPalette.yellow,
                fontWeight = FontWeight.Black,
            ),
        )

        if (session == null) {
            NesCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("New life", style = MaterialTheme.typography.titleLarge)
                    Text("Start a playable life from birth with a seed character and household.")
                    Text("Socioeconomic background: $socioeconomicBackground")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val values = SocioeconomicBackground.entries
                            val index = values.indexOf(socioeconomicBackground)
                            socioeconomicBackground = values[
                                if (index == 0) values.lastIndex else index - 1
                            ]
                        }) {
                            Text("Previous")
                        }
                        Button(onClick = {
                            val values = SocioeconomicBackground.entries
                            val index = values.indexOf(socioeconomicBackground)
                            socioeconomicBackground = values[
                                if (index == values.lastIndex) 0 else index + 1
                            ]
                        }) {
                            Text("Next")
                        }
                    }
                    Text("Parents: $parentCount")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { parentCount = (parentCount - 1).coerceAtLeast(1) }) {
                            Text("- Parent")
                        }
                        Button(onClick = { parentCount = (parentCount + 1).coerceAtMost(2) }) {
                            Text("+ Parent")
                        }
                    }
                    Text("Siblings: $siblingCount")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { siblingCount = (siblingCount - 1).coerceAtLeast(0) }) {
                            Text("- Sibling")
                        }
                        Button(onClick = { siblingCount = siblingCount + 1 }) {
                            Text("+ Sibling")
                        }
                    }
                    Button(onClick = ::startLife) {
                        Text("Start Life")
                    }
                    if (savedLifeIds.isNotEmpty()) {
                        Text("Saved lives: ${savedLifeIds.size}")
                        savedLifeIds.forEach { savedLifeId ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    activeLifeId = savedLifeId
                                    coroutineScope.launch {
                                        val snapshot = snapshotStore?.load(savedLifeId)
                                        if (snapshot != null) {
                                            val loaded = PlayableLifeSnapshotCodec.decode(snapshot)
                                            session = loaded
                                            currentDate = loaded.currentDate
                                            identityName = loaded.state.character.identity.fullName
                                            identityBirthplace = loaded.state.character.identity.birthplace
                                            identityNationality = loaded.state.character.identity.nationality
                                            identityCitizenship = loaded.state.character.identity.citizenship
                                            identitySex = loaded.state.character.identity.sex
                                            identityFamilyOrigins = loaded.state.character.identity.familyOrigins
                                            identityCulturalBackground = loaded.state.character.identity.culturalBackground
                                            val historyCount = historyStore?.load(savedLifeId)?.size ?: 0
                                            historyStatus = "History entries: $historyCount"
                                            historyTimeline = historyStore?.load(savedLifeId)
                                                ?.map { it.payload.toString(StandardCharsets.UTF_8) }
                                                ?: loaded.timeline
                                            saveStatus = "Load: completed"
                                        }
                                    }
                                }) {
                                    Text("Load ${savedLifeId.value}")
                                }
                                if (snapshotStore != null) {
                                    Button(onClick = {
                                        coroutineScope.launch {
                                            snapshotStore.delete(savedLifeId)
                                            historyStore?.delete(savedLifeId)
                                            savedLifeIds = snapshotStore.lifeIds()
                                            if (activeLifeId == savedLifeId) {
                                                session = null
                                                activeLifeId = LifeId("life-1")
                                                historyTimeline = emptyList()
                                                historyStatus = ""
                                            }
                                            saveStatus = "Delete: completed"
                                        }
                                    }) {
                                        Text("Delete ${savedLifeId.value}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val currentSession = session!!
            val state = currentSession.state
            val age = GregorianCalendarPolicy.ageOn(
                state.character.identity.dateOfBirth,
                currentDate,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = { section = AppSection.DASHBOARD }) { Text("Dashboard") }
                Button(onClick = { section = AppSection.PROFILE }) { Text("Profile") }
                Button(onClick = { section = AppSection.TIMELINE }) { Text("Timeline") }
                Button(onClick = { section = AppSection.FAMILY }) { Text("Family") }
                Button(onClick = { section = AppSection.FINANCES }) { Text("Finances") }
                Button(onClick = { section = AppSection.CRIME }) { Text("Crime") }
                Button(onClick = { section = AppSection.WORLD }) { Text("World") }
            }

            when (section) {
                AppSection.DASHBOARD -> {
                    NesCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(state.character.identity.fullName, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Age ${age.years}  -  ${
                                    age.lifeStage().name.lowercase().replace('_', ' ')
                                }",
                            )
                            Text("Date: ${currentDate.year}-${currentDate.month}-${currentDate.day}")
                            Text("Revision: ${state.revision.value}")
                            Button(
                                onClick = {
                                    val advanced = service.advanceOneYear(currentSession)
                                    session = advanced
                                    currentDate = advanced.currentDate
                                    saveStatus = ""
                                },
                            ) {
                                Text("Advance One Year")
                            }
                            if (snapshotStore != null) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(onClick = {
                                        coroutineScope.launch {
                                            snapshotStore.save(PlayableLifeSnapshotCodec.encode(currentSession))
                                            if (historyStore != null) {
                                                val existingPayloads = historyStore.load(activeLifeId)
                                                    .map { it.payload.toString(StandardCharsets.UTF_8) }
                                                    .toSet()
                                                currentSession.timeline.forEachIndexed { index, entry ->
                                                    if (entry !in existingPayloads) {
                                                        historyStore.append(
                                                            LifeHistoryEntry(
                                                                lifeId = activeLifeId,
                                                                entryId = LifeHistoryId(
                                                                    "${activeLifeId.value}-timeline-$index-${UUID.randomUUID()}",
                                                                ),
                                                                date = currentSession.currentDate,
                                                                sequence = index.toLong(),
                                                                systemKey = "life",
                                                                factKey = "timeline.entry",
                                                                payload = entry.toByteArray(StandardCharsets.UTF_8),
                                                            ),
                                                        )
                                                    }
                                                }
                                                val historyCount = historyStore.load(activeLifeId).size
                                                historyStatus = "History entries: $historyCount"
                                                historyTimeline = historyStore.load(activeLifeId)
                                                    .map { it.payload.toString(StandardCharsets.UTF_8) }
                                            }
                                            savedLifeIds = snapshotStore.lifeIds()
                                            saveStatus = "Save: completed"
                                        }
                                    }) { Text("Save Life") }
                                    Button(onClick = {
                                        coroutineScope.launch {
                                            val snapshot = snapshotStore.load(activeLifeId)
                                            if (snapshot == null) {
                                                saveStatus = "Load: no saved life"
                                            } else {
                                                val loaded = PlayableLifeSnapshotCodec.decode(snapshot)
                                                session = loaded
                                                currentDate = loaded.currentDate
                                                identityName = loaded.state.character.identity.fullName
                                                identityBirthplace = loaded.state.character.identity.birthplace
                                                identityNationality = loaded.state.character.identity.nationality
                                                identityCitizenship = loaded.state.character.identity.citizenship
                                                identitySex = loaded.state.character.identity.sex
                                                identityFamilyOrigins = loaded.state.character.identity.familyOrigins
                                                identityCulturalBackground = loaded.state.character.identity.culturalBackground
                                                historyTimeline = historyStore?.load(activeLifeId)
                                                    ?.map { it.payload.toString(StandardCharsets.UTF_8) }
                                                    ?: loaded.timeline
                                                saveStatus = "Load: completed"
                                            }
                                        }
                                    }) { Text("Load Life") }
                                }
                            }
                            if (saveStatus.isNotEmpty()) {
                                Text(saveStatus)
                            }
                            if (historyStatus.isNotEmpty()) {
                                Text(historyStatus)
                            }
                        }
                    }
                }
                AppSection.PROFILE -> {
                    NesCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Character Profile", style = MaterialTheme.typography.titleLarge)
                            TextField(
                                value = identityName,
                                onValueChange = { identityName = it },
                                label = { Text("Full Name") },
                            )
                            TextField(
                                value = identityBirthplace,
                                onValueChange = { identityBirthplace = it },
                                label = { Text("Birthplace") },
                            )
                            TextField(
                                value = identityNationality,
                                onValueChange = { identityNationality = it },
                                label = { Text("Nationality") },
                            )
                            TextField(
                                value = identityCitizenship,
                                onValueChange = { identityCitizenship = it },
                                label = { Text("Citizenship") },
                            )
                            TextField(
                                value = identitySex,
                                onValueChange = { identitySex = it },
                                label = { Text("Sex") },
                            )
                            TextField(
                                value = identityFamilyOrigins,
                                onValueChange = { identityFamilyOrigins = it },
                                label = { Text("Family Origins") },
                            )
                            TextField(
                                value = identityCulturalBackground,
                                onValueChange = { identityCulturalBackground = it },
                                label = { Text("Cultural Background") },
                            )
                            Button(onClick = {
                                session = service.updateIdentity(
                                    currentSession,
                                    identityName,
                                    identityBirthplace,
                                    identityNationality,
                                    identityCitizenship,
                                    identitySex,
                                    identityFamilyOrigins,
                                    identityCulturalBackground,
                                )
                                saveStatus = "Identity: saved"
                            }) {
                                Text("Save Identity")
                            }
                            Text("Birthplace: ${state.character.identity.birthplace}")
                            Text("Nationality: ${state.character.identity.nationality}")
                            Text("Citizenship: ${state.character.identity.citizenship}")
                            Text("Background: ${state.socioeconomicBackground}")
                            Text("Education: ${state.education.status}")
                            Text("Employment: ${state.employment.status}")
                            if (state.education.status != EducationStatus.COMPLETED) {
                                Button(onClick = {
                                    session = service.updateEducation(
                                        currentSession,
                                        EducationState(
                                            QualificationId("basic-qualification"),
                                            EducationStatus.COMPLETED,
                                        ),
                                    )
                                }) {
                                    Text("Complete Basic Education")
                                }
                            }
                            if (state.employment.status != EmploymentStatus.EMPLOYED) {
                                Button(onClick = {
                                    session = service.updateEmployment(
                                        currentSession,
                                        EmploymentState(
                                            JobId("basic-job"),
                                            EmploymentStatus.EMPLOYED,
                                        ),
                                    )
                                }) {
                                    Text("Start Basic Employment")
                                }
                            } else {
                                Button(onClick = {
                                    session = service.updateEmployment(
                                        currentSession,
                                        EmploymentState(null, EmploymentStatus.NOT_EMPLOYED),
                                    )
                                }) {
                                    Text("Leave Employment")
                                }
                            }
                            HorizontalDivider()
                            Text("Attributes", fontWeight = FontWeight.Bold)
                            VisibleAttribute.entries.forEach { attribute ->
                                Text("$attribute: ${state.character.attributes[attribute].value}")
                            }
                            if (saveStatus.isNotEmpty()) {
                                Text(saveStatus)
                            }
                        }
                    }
                }
                AppSection.FAMILY -> {
                    NesCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Family", style = MaterialTheme.typography.titleLarge)
                            Text("Family members: ${state.family.members.size}")
                            Text("Family edges: ${state.family.edges.size}")
                            Text("Relationships: ${state.relationships.size}")
                            state.family.members.forEach { member ->
                                val memberAge = GregorianCalendarPolicy.ageOn(
                                    member.identity.dateOfBirth,
                                    currentDate,
                                )
                                Text("${member.identity.fullName} - Age ${memberAge.years}")
                            }
                            if (state.relationships.isNotEmpty()) {
                                HorizontalDivider()
                                Text("Relationships", fontWeight = FontWeight.Bold)
                                state.relationships.forEach { relationship ->
                                    val actorName = state.family.members
                                        .firstOrNull { it.memberId == relationship.actorId }
                                        ?.identity?.fullName ?: relationship.actorId.value
                                    val targetName = state.family.members
                                        .firstOrNull { it.memberId == relationship.targetId }
                                        ?.identity?.fullName ?: relationship.targetId.value
                                    Text("$actorName -> $targetName")
                                    relationship.values.forEach { (dimension, value) ->
                                        Text("${dimension.name}: ${value.value}")
                                    }
                                }
                            }
                            if (state.family.members.isEmpty()) {
                                Text("No household members are modeled yet.")
                            }
                        }
                    }
                }
                AppSection.FINANCES -> {
                    NesCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Finances", style = MaterialTheme.typography.titleLarge)
                            state.ledger.balances.values.forEach { balance ->
                                val absolute = kotlin.math.abs(balance.balanceMinorUnits)
                                val dollars = absolute / 100
                                val cents = absolute % 100
                                val sign = if (balance.balanceMinorUnits < 0) "-" else ""
                                val display = "$sign\$${dollars}.${cents.toString().padStart(2, '0')}"
                                Text("${balance.accountId.value}: $display")
                            }
                            HorizontalDivider()
                            Text("Businesses", fontWeight = FontWeight.Bold)
                            Text("Businesses: ${state.businesses.size}")
                            Button(onClick = {
                                session = service.startBusiness(
                                    currentSession,
                                    "Morgan Workshop",
                                    BusinessIndustry.SERVICES,
                                )
                            }) {
                                Text("Start Business")
                            }
                            state.businesses.forEach { business ->
                                Text("${business.name}: ${business.status}")
                                if (business.status.name == "PLANNING" ||
                                    business.status.name == "OPERATING" ||
                                    business.status.name == "STRUGGLING"
                                ) {
                                    Button(onClick = {
                                        session = service.operateBusiness(
                                            session!!,
                                            business.businessId,
                                            20000,
                                            12000,
                                        )
                                    }) {
                                        Text("Run Business Cycle")
                                    }
                                }
                            }
                        }
                    }
                }
                AppSection.CRIME -> {
                    NesCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Crime", style = MaterialTheme.typography.titleLarge)
                            Text("Operations: ${state.criminalOperations.size}")
                            Text("Justice cases: ${state.justiceCases.size}")
                            Button(onClick = {
                                session = service.startCriminalOperation(
                                    currentSession,
                                    "Neighborhood network",
                                    CriminalActivityType.PETTY_THEFT,
                                    CriminalRisk.MODERATE,
                                )
                            }) {
                                Text("Start Criminal Operation")
                            }
                            state.criminalOperations.forEach { operation ->
                                Text(
                                    "${operation.name}: ${operation.status}  -  heat ${operation.heat}",
                                )
                                if (operation.status.name == "PLANNING") {
                                    Button(onClick = {
                                        session = service.commitCriminalOperation(
                                            session!!,
                                            operation.operationId,
                                            2500,
                                        )
                                    }) {
                                        Text("Commit Operation")
                                    }
                                }
                            }
                            state.justiceCases.forEach { case ->
                                Text("Case ${case.caseId.value}: ${case.status}")
                                if (case.status == JusticeCaseStatus.UNDER_INVESTIGATION) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            session = service.resolveJusticeCase(
                                                session!!,
                                                case.caseId,
                                                convicted = false,
                                            )
                                        }) {
                                            Text("Resolve Acquitted")
                                        }
                                        Button(onClick = {
                                            session = service.resolveJusticeCase(
                                                session!!,
                                                case.caseId,
                                                convicted = true,
                                            )
                                        }) {
                                            Text("Resolve Convicted")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                AppSection.WORLD -> {
                    NesCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("World and Life Continuity", style = MaterialTheme.typography.titleLarge)
                            Text("Health: ${state.health?.health ?: 0}/100")
                            Text("Mortality: ${state.health?.mortalityStatus ?: "UNKNOWN"}")
                            Text("Travel plans: ${state.travelPlans.size}")
                            Text("Expeditions: ${state.expeditions.size}")
                            Text("Succession selections: ${state.successionCandidates.size}")
                            Button(onClick = {
                                session = service.planTravel(currentSession, "Sample destination")
                            }) {
                                Text("Plan Travel")
                            }
                            Button(onClick = {
                                session = service.startExpedition(
                                    currentSession,
                                    "Mountain route",
                                    ExpeditionType.SHORT_CONTAINED,
                                )
                            }) {
                                Text("Plan Expedition")
                            }
                            state.travelPlans.forEach { plan ->
                                Text("${plan.destination}: ${plan.status}")
                                if (plan.status.name == "PLANNED") {
                                    Button(onClick = {
                                        session = service.completeTravel(session!!, plan.travelId)
                                    }) {
                                        Text("Complete Travel")
                                    }
                                }
                            }
                            state.expeditions.forEach { expedition ->
                                Text("${expedition.name}: ${expedition.status}")
                                Text("Supplies: ${expedition.supplies}")
                                if (expedition.status.name == "PLANNING") {
                                    Button(onClick = {
                                        session = service.completeExpedition(
                                            session!!,
                                            expedition.expeditionId,
                                        )
                                    }) {
                                        Text("Complete Expedition")
                                    }
                                }
                            }
                            Button(onClick = {
                                val successor = state.family.members.firstOrNull()
                                if (successor != null) {
                                    session = service.selectSuccessor(currentSession, successor.memberId)
                                }
                            }) {
                                Text("Select Successor")
                            }
                        }
                    }
                }
                AppSection.TIMELINE -> {
                    NesCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Life Timeline", style = MaterialTheme.typography.titleLarge)
                            val timelineEntries =
                                if (historyTimeline.isNotEmpty()) historyTimeline
                                else currentSession.timeline
                            timelineEntries.forEach { entry ->
                                Text(entry)
                            }
                        }
                    }
                }
            }
        }
    }
}
