package com.dizzyvy.lrp.domain.health

enum class MortalityStatus {
    ALIVE,
    DECEASED,
}

@JvmInline
value class HealthConditionId(val value: String) {
    init {
        require(value.isNotBlank()) { "Health condition ID cannot be blank." }
    }
}
