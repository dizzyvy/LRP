package com.dizzyvy.lrp.domain.events

@JvmInline
value class EventId(val value: String) {
    init {
        require(value.isNotBlank()) { "Event ID cannot be blank." }
    }
}

@JvmInline
value class EventChainId(val value: String) {
    init {
        require(value.isNotBlank()) { "Event chain ID cannot be blank." }
    }
}

enum class EventInstanceStatus {
    PENDING,
    ACTIVE,
    COMPLETED,
    INVALIDATED,
    CANCELLED,
}
