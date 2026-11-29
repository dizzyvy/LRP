package com.dizzyvy.lrp.domain.lifecycle

@JvmInline
value class Age(val years: Int) {
    init {
        require(years >= 0) { "Age cannot be negative." }
    }
}
