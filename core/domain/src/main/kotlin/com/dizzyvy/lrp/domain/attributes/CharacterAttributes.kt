package com.dizzyvy.lrp.domain.attributes

data class CharacterAttributes(
    val health: AttributeValue,
    val fitness: AttributeValue,
    val appearance: AttributeValue,
    val intelligence: AttributeValue,
    val happiness: AttributeValue,
    val charisma: AttributeValue,
    val reputation: AttributeValue,
) {
    operator fun get(attribute: VisibleAttribute): AttributeValue = when (attribute) {
        VisibleAttribute.HEALTH -> health
        VisibleAttribute.FITNESS -> fitness
        VisibleAttribute.APPEARANCE -> appearance
        VisibleAttribute.INTELLIGENCE -> intelligence
        VisibleAttribute.HAPPINESS -> happiness
        VisibleAttribute.CHARISMA -> charisma
        VisibleAttribute.REPUTATION -> reputation
    }
}
