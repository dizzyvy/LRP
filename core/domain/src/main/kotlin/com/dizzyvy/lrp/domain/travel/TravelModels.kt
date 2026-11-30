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
