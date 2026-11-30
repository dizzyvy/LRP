package com.dizzyvy.lrp.domain.business

@JvmInline
value class BusinessId(val value: String) {
    init {
        require(value.isNotBlank()) { "Business ID cannot be blank." }
    }
}

enum class BusinessStatus {
    PLANNING,
    OPERATING,
    GROWING,
    STRUGGLING,
    CLOSED,
    FAILED,
}

enum class BusinessIndustry {
    RETAIL,
    FOOD_SERVICE,
    TECHNOLOGY,
    TRANSPORT,
    MANUFACTURING,
    SERVICES,
}

data class Business(
    val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
    val businessId: BusinessId,
    val name: String,
    val industry: BusinessIndustry,
    val status: BusinessStatus,
    val employees: Int,
    val revenueMinorUnits: Long,
    val expensesMinorUnits: Long,
) {
    init {
        require(name.isNotBlank()) { "Business name cannot be blank." }
        require(employees >= 0) { "Business employees cannot be negative." }
        require(revenueMinorUnits >= 0) { "Business revenue cannot be negative." }
        require(expensesMinorUnits >= 0) { "Business expenses cannot be negative." }
    }

    val profitMinorUnits: Long
        get() = revenueMinorUnits - expensesMinorUnits
}
