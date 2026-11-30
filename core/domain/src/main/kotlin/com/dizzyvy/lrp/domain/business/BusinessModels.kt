package com.dizzyvy.lrp.domain.business

@JvmInline
value class BusinessId(val value: String) {
    init {
        require(value.isNotBlank()) { "Business ID cannot be blank." }
    }
}

enum class BusinessStatus {
    PLANNING,
    OPERATING,
    GROWING,
    STRUGGLING,
    CLOSED,
    FAILED,
}
