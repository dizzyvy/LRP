package com.dizzyvy.lrp.domain.identity

@JvmInline
value class CommandId(val value: String) {
    init {
        require(value.isNotBlank()) { "Command ID cannot be blank." }
    }
}
