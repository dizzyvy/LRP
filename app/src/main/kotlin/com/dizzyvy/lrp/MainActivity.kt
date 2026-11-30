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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.attributes.VisibleAttribute
import com.dizzyvy.lrp.domain.character.CharacterIdentity
import com.dizzyvy.lrp.domain.character.PlayableCharacter
import com.dizzyvy.lrp.domain.character.SocioeconomicBackground
import com.dizzyvy.lrp.domain.family.FamilyGraph
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.life.PlayableLifeState
import com.dizzyvy.lrp.domain.lifecycle.lifeStage
import com.dizzyvy.lrp.domain.simulation.SimulationRevision
import com.dizzyvy.lrp.domain.time.GregorianCalendarPolicy
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.domain.world.CountryId
import com.dizzyvy.lrp.domain.world.LocationReference

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LrpApp()
            }
        }
    }
}

private enum class AppSection {
    DASHBOARD,
    PROFILE,
    TIMELINE,
}

@Composable
fun LrpApp() {
    var lifeState by remember { mutableStateOf<PlayableLifeState?>(null) }
    var currentDate by remember { mutableStateOf(GregorianDate(2025, 1, 1)) }
    var section by remember { mutableStateOf(AppSection.DASHBOARD) }
    var timeline by remember { mutableStateOf<List<String>>(emptyList()) }

    fun startLife() {
        val lifeId = LifeId("life-1")
        val attributes = CharacterAttributes(
            health = AttributeValue(70),
            fitness = AttributeValue(60),
            appearance = AttributeValue(65),
            intelligence = AttributeValue(65),
            happiness = AttributeValue(70),
            charisma = AttributeValue(60),
            reputation = AttributeValue(50),
        )
        val identity = CharacterIdentity(
            fullName = "Alex Morgan",
            dateOfBirth = currentDate,
            birthplace = "Sample City",
            nationality = "Sample Nationality",
            citizenship = "Sample Citizenship",
            sex = "Sample sex",
            familyOrigins = "Sample family origins",
            culturalBackground = "Sample cultural background",
        )
        lifeState = PlayableLifeState(
            lifeId = lifeId,
            character = PlayableCharacter(lifeId, identity, attributes),
            family = FamilyGraph(lifeId, emptyList(), emptyList()),
            location = LocationReference(CountryId("sample-country"), null),
            socioeconomicBackground = SocioeconomicBackground.MIDDLE_CLASS,
            revision = SimulationRevision(1),
        )
        timeline = listOf("Birth: Alex Morgan was born in Sample City.")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("LRP", style = MaterialTheme.typography.headlineMedium)

        if (lifeState == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("New life", style = MaterialTheme.typography.titleLarge)
                    Text("Start a playable life from birth with a seed character and household.")
                    Button(onClick = ::startLife) {
                        Text("Start Life")
                    }
                }
            }
        } else {
            val state = lifeState!!
            val age = GregorianCalendarPolicy.ageOn(
                state.character.identity.dateOfBirth,
                currentDate,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = { section = AppSection.DASHBOARD }) { Text("Dashboard") }
                Button(onClick = { section = AppSection.PROFILE }) { Text("Profile") }
                Button(onClick = { section = AppSection.TIMELINE }) { Text("Timeline") }
            }

            when (section) {
                AppSection.DASHBOARD -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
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
                                    val nextDate = currentDate.plusDays(365)
                                    val nextAge = GregorianCalendarPolicy.ageOn(
                                        state.character.identity.dateOfBirth,
                                        nextDate,
                                    )
                                    currentDate = nextDate
                                    lifeState = state.copy(
                                        revision = state.revision.next(),
                                    )
                                    timeline = timeline + "Age ${nextAge.years}: A new year of life began."
                                },
                            ) {
                                Text("Advance One Year")
                            }
                        }
                    }
                }
                AppSection.PROFILE -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Character Profile", style = MaterialTheme.typography.titleLarge)
                            Text("Birthplace: ${state.character.identity.birthplace}")
                            Text("Nationality: ${state.character.identity.nationality}")
                            Text("Citizenship: ${state.character.identity.citizenship}")
                            Text("Background: ${state.socioeconomicBackground}")
                            HorizontalDivider()
                            Text("Attributes", fontWeight = FontWeight.Bold)
                            VisibleAttribute.entries.forEach { attribute ->
                                Text("$attribute: ${state.character.attributes[attribute].value}")
                            }
                        }
                    }
                }
                AppSection.TIMELINE -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Life Timeline", style = MaterialTheme.typography.titleLarge)
                            timeline.forEach { entry ->
                                Text(entry)
                            }
                        }
                    }
                }
            }
        }
    }
}
