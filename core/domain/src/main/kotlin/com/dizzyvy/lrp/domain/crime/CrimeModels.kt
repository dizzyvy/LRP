package com.dizzyvy.lrp.domain.crime

@JvmInline
value class CriminalOrganizationId(val value: String) {
    init {
        require(value.isNotBlank()) { "Criminal organization ID cannot be blank." }
    }
}

@JvmInline
value class JusticeCaseId(val value: String) {
    init {
        require(value.isNotBlank()) { "Justice case ID cannot be blank." }
    }
}
