package com.dizzyvy.lrp.contracts.career

import com.dizzyvy.lrp.domain.career.EmploymentState
import com.dizzyvy.lrp.domain.education.EducationState

data class UpdateEducationPayload(val education: EducationState)

data class UpdateEducationOutcome(val education: EducationState)

data class UpdateEmploymentPayload(val employment: EmploymentState)

data class UpdateEmploymentOutcome(val employment: EmploymentState)
