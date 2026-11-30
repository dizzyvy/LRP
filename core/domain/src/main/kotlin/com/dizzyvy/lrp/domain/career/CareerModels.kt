package com.dizzyvy.lrp.domain.career

@JvmInline
value class JobId(val value: String) {
    init {
        require(value.isNotBlank()) { "Job ID cannot be blank." }
    }
}

enum class EmploymentStatus {
    NOT_EMPLOYED,
    EMPLOYED,
    UNEMPLOYED,
    ON_LEAVE,
    RETIRED,
}
