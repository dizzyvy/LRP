package com.dizzyvy.lrp.domain.identity

@JvmInline
value class LifeHistoryId(val value: String) {
    init {
        require(value.isNotBlank()) { "Life history ID cannot be blank." }
    }
}
