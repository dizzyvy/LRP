package com.dizzyvy.lrp.domain.crime

@JvmInline
value class CriminalOrganizationId(val value: String) {
    init {
        require(value.isNotBlank()) { "Criminal organization ID cannot be blank." }
    }
}

@JvmInline
value class JusticeCaseId(val value: String) {
    init {
        require(value.isNotBlank()) { "Justice case ID cannot be blank." }
    }
}

@JvmInline
value class CriminalOperationId(val value: String) {
    init {
        require(value.isNotBlank()) { "Criminal operation ID cannot be blank." }
    }
}

enum class CriminalActivityType {
    PETTY_THEFT,
    FRAUD,
    DRUG_DEALING,
    SMUGGLING,
    ROBBERY,
    HACKING,
}

enum class CriminalRisk {
    LOW,
    MODERATE,
    HIGH,
    SEVERE,
}

enum class CriminalOperationStatus {
    PLANNING,
    ACTIVE,
    DISRUPTED,
    CLOSED,
}

enum class JusticeCaseStatus {
    UNDER_INVESTIGATION,
    CHARGED,
    TRIAL,
    CONVICTED,
    ACQUITTED,
    CLOSED,
}

data class CriminalOperation(
    val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
    val operationId: CriminalOperationId,
    val organizationId: CriminalOrganizationId?,
    val name: String,
    val activity: CriminalActivityType,
    val risk: CriminalRisk,
    val status: CriminalOperationStatus,
    val heat: Int,
) {
    init {
        require(name.isNotBlank()) { "Criminal operation name cannot be blank." }
        require(heat in 0..100) { "Criminal heat must be between 0 and 100." }
    }
}

data class JusticeCase(
    val lifeId: com.dizzyvy.lrp.domain.identity.LifeId,
    val caseId: JusticeCaseId,
    val operationId: CriminalOperationId?,
    val status: JusticeCaseStatus,
    val evidence: Int,
) {
    init {
        require(evidence in 0..100) { "Justice evidence must be between 0 and 100." }
    }
}
