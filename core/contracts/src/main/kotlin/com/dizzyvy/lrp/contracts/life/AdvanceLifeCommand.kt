package com.dizzyvy.lrp.contracts.life

import com.dizzyvy.lrp.domain.time.GregorianDate

data class AdvanceLifePayload(
    val nextDate: GregorianDate,
)

data class AdvanceLifeOutcome(
    val nextDate: GregorianDate,
)
