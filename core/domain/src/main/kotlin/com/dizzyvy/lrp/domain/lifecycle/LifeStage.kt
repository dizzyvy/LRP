package com.dizzyvy.lrp.domain.lifecycle

enum class LifeStage {
    INFANCY,
    CHILDHOOD,
    ADOLESCENCE,
    ADULTHOOD,
    OLD_AGE,
}

fun Age.lifeStage(): LifeStage = when {
    years <= 2 -> LifeStage.INFANCY
    years <= 11 -> LifeStage.CHILDHOOD
    years <= 17 -> LifeStage.ADOLESCENCE
    years <= 64 -> LifeStage.ADULTHOOD
    else -> LifeStage.OLD_AGE
}
