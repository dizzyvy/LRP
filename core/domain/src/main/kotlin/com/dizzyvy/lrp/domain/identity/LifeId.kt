package com.dizzyvy.lrp.domain.identity

@JvmInline
value class LifeId(val value: String) {
    init {
        require(value.isNotBlank()) { "Life ID cannot be blank." }
    }
}
