package com.dizzyvy.lrp.domain.character

import com.dizzyvy.lrp.domain.time.GregorianDate

data class CharacterIdentity(
    val fullName: String,
    val dateOfBirth: GregorianDate,
    val birthplace: String,
    val nationality: String,
    val citizenship: String,
    val sex: String,
    val familyOrigins: String,
    val culturalBackground: String,
) {
    init {
        require(fullName.isNotBlank()) { "Character full name cannot be blank." }
        require(birthplace.isNotBlank()) { "Birthplace cannot be blank." }
        require(nationality.isNotBlank()) { "Nationality cannot be blank." }
        require(citizenship.isNotBlank()) { "Citizenship cannot be blank." }
        require(sex.isNotBlank()) { "Sex field cannot be blank." }
        require(familyOrigins.isNotBlank()) { "Family origins cannot be blank." }
        require(culturalBackground.isNotBlank()) { "Cultural background cannot be blank." }
    }
}
