package com.dizzyvy.lrp.domain.character

import com.dizzyvy.lrp.domain.attributes.CharacterAttributes
import com.dizzyvy.lrp.domain.identity.LifeId

data class PlayableCharacter(
    val lifeId: LifeId,
    val identity: CharacterIdentity,
    val attributes: CharacterAttributes,
)
