package com.dizzyvy.lrp.domain.identity

@JvmInline
value class FamilyMemberId(val value: String) {
    init {
        require(value.isNotBlank()) { "Family member ID cannot be blank." }
    }
}
