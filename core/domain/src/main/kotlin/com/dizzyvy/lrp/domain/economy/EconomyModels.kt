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

data class AccountBalance(
    val accountId: AccountId,
    val balanceMinorUnits: Long,
)

data class LedgerTransaction(
    val entryId: LedgerEntryId,
    val postings: List<LedgerPosting>,
) {
    init {
        require(postings.size >= 2) { "A ledger transaction requires at least two postings." }
        require(postings.map { it.accountId }.distinct().size >= 2) {
            "A ledger transaction requires at least two distinct accounts."
        }
        require(postings.sumOf { it.amount.minorUnits } == 0L) {
            "Ledger postings must balance to zero."
        }
    }
}
