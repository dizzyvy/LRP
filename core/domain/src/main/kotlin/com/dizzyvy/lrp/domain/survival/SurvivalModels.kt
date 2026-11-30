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
