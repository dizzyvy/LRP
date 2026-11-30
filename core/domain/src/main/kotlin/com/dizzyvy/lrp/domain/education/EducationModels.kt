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
