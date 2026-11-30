package com.dizzyvy.lrp.domain.education

@JvmInline
value class QualificationId(val value: String) {
    init {
        require(value.isNotBlank()) { "Qualification ID cannot be blank." }
    }
}

enum class EducationStatus {
    NOT_ATTENDING,
    ATTENDING,
    COMPLETED,
    INTERRUPTED,
}

data class EducationState(
    val qualificationId: QualificationId?,
    val status: EducationStatus,
) {
    init {
        require((status == EducationStatus.COMPLETED) == (qualificationId != null)) {
            "Only completed education has a qualification."
        }
    }
}
