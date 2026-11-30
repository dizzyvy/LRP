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

data class EmploymentState(
    val jobId: JobId?,
    val status: EmploymentStatus,
) {
    init {
        require((status == EmploymentStatus.EMPLOYED || status == EmploymentStatus.ON_LEAVE) == (jobId != null)) {
            "A job is retained only while employed or on leave."
        }
    }
}
