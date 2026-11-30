package com.dizzyvy.lrp.domain.succession

enum class SuccessionStatus {
    ELIGIBLE,
    SELECTED,
    DEFAULTED,
    INELIGIBLE,
}

data class SuccessionCandidate(
    val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
    val memberId: com.dizzyvy.lrp.domain.identity.FamilyMemberId,
    val status: SuccessionStatus,
)
