package com.dizzyvy.lrp.domain.economy

@JvmInline
value class AccountId(val value: String) {
    init {
        require(value.isNotBlank()) { "Account ID cannot be blank." }
    }
}

@JvmInline
value class LedgerEntryId(val value: String) {
    init {
        require(value.isNotBlank()) { "Ledger entry ID cannot be blank." }
    }
}

@JvmInline
value class MonetaryAmount(val minorUnits: Long)

data class LedgerPosting(
    val accountId: AccountId,
    val amount: MonetaryAmount,
) {
    init {
        require(amount.minorUnits != 0L) { "Ledger posting cannot have zero amount." }
    }
}
