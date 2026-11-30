package com.dizzyvy.lrp.domain.survival

@JvmInline
value class ExpeditionId(val value: String) {
    init {
        require(value.isNotBlank()) { "Expedition ID cannot be blank." }
    }
}

enum class ExpeditionType {
    SHORT_CONTAINED,
    LONG_JOURNEY,
}

enum class ExpeditionStatus {
    PLANNING,
    ACTIVE,
    RETURNED,
    INTERRUPTED,
    FAILED,
}

data class SurvivalExpedition(
    val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
    val expeditionId: ExpeditionId,
    val name: String,
    val type: ExpeditionType,
    val status: ExpeditionStatus,
    val supplies: Int,
) {
    init {
        require(name.isNotBlank()) { "Expedition name cannot be blank." }
        require(supplies >= 0) { "Expedition supplies cannot be negative." }
    }
}
