package com.dizzyvy.lrp.domain.travel

@JvmInline
value class TravelId(val value: String) {
    init {
        require(value.isNotBlank()) { "Travel ID cannot be blank." }
    }
}

enum class TravelStatus {
    PLANNED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    INTERRUPTED,
}

enum class RelocationStatus {
    PLANNING,
    MOVING,
    ESTABLISHED,
    CANCELLED,
}

data class TravelPlan(
    val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
    val travelId: TravelId,
    val destination: String,
    val status: TravelStatus,
) {
    init {
        require(destination.isNotBlank()) { "Travel destination cannot be blank." }
    }
}

data class RelocationPlan(
    val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
    val travelId: TravelId,
    val destination: String,
    val status: RelocationStatus,
) {
    init {
        require(destination.isNotBlank()) { "Relocation destination cannot be blank." }
    }
}
