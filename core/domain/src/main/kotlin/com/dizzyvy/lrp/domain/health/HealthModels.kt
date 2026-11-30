package com.dizzyvy.lrp.domain.health

enum class MortalityStatus {
    ALIVE,
    DECEASED,
}

@JvmInline
value class HealthConditionId(val value: String) {
    init {
        require(value.isNotBlank()) { "Health condition ID cannot be blank." }
    }

    data class HealthCondition(
        val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
        val conditionId: HealthConditionId,
        val name: String,
        val severity: Int,
        val active: Boolean,
    ) {
        init {
            require(name.isNotBlank()) { "Health condition name cannot be blank." }
            require(severity in 0..100) { "Health severity must be between 0 and 100." }
        }
    }

    data class HealthState(
        val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
        val health: Int,
        val mortalityStatus: MortalityStatus,
        val conditions: List<HealthCondition>,
    ) {
        init {
            require(health in 0..100) { "Health must be between 0 and 100." }
            conditions.forEach { condition ->
                require(condition.lifeId == lifeId) { "Health condition belongs to a different life." }
            }
        }
    }
}
