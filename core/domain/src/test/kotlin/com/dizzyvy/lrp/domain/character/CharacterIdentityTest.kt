package com.dizzyvy.lrp.domain.character

import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.attributes.AttributeValue
import com.dizzyvy.lrp.domain.attributes.VisibleAttribute
import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CharacterIdentityTest {
    @Test
    fun retainsEveryConfirmedIdentityFieldAndAttributes() {
        val identity = identity()
        val character = PlayableCharacter(
            lifeId = LifeId("life-1"),
            identity = identity,
            attributes = CharacterAttributes(
                health = AttributeValue(50),
                fitness = AttributeValue(50),
                appearance = AttributeValue(50),
                intelligence = AttributeValue(50),
                happiness = AttributeValue(50),
                charisma = AttributeValue(50),
                reputation = AttributeValue(50),
            ),
        )

        assertEquals(identity, character.identity)
        assertEquals(50, character.attributes[VisibleAttribute.INTELLIGENCE].value)
    }

    @Test
    fun rejectsBlankIdentityFields() {
        assertThrows(IllegalArgumentException::class.java) {
            identity(fullName = " ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            identity(birthplace = "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            identity(nationality = " ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            identity(citizenship = "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            identity(sex = " ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            identity(familyOrigins = "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            identity(culturalBackground = " ")
        }
    }

    private fun identity(
        fullName: String = "Sample Character",
        birthplace: String = "Sample City",
        nationality: String = "Sample Nationality",
        citizenship: String = "Sample Citizenship",
        sex: String = "Sample sex value",
        familyOrigins: String = "Sample family origins",
        culturalBackground: String = "Sample cultural background",
    ) = CharacterIdentity(
        fullName = fullName,
        dateOfBirth = GregorianDate(2025, 1, 1),
        birthplace = birthplace,
        nationality = nationality,
        citizenship = citizenship,
        sex = sex,
        familyOrigins = familyOrigins,
        culturalBackground = culturalBackground,
    )
}
