package com.dizzyvy.lrp.domain.economy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EconomyModelsTest {
    @Test
    fun retainsTypedAccountLedgerAndMonetaryIdentifiers() {
        val posting = LedgerPosting(
            AccountId("account-1"),
            MonetaryAmount(125),
        )
        assertEquals(125L, posting.amount.minorUnits)
        assertEquals("account-1", posting.accountId.value)
    }

    @Test
    fun rejectsBlankIdsAndZeroLedgerPostings() {
        assertThrows(IllegalArgumentException::class.java) { AccountId(" ") }
        assertThrows(IllegalArgumentException::class.java) { LedgerEntryId("") }
        assertThrows(IllegalArgumentException::class.java) {
            LedgerPosting(AccountId("account-1"), MonetaryAmount(0))
        }
    }

    @Test
    fun ledgerTransactionRequiresDistinctAccountsAndBalancedPostings() {
        val transaction = LedgerTransaction(
            LedgerEntryId("ledger-1"),
            listOf(
                LedgerPosting(AccountId("debit"), MonetaryAmount(-100)),
                LedgerPosting(AccountId("credit"), MonetaryAmount(100)),
            ),
        )

        assertEquals(2, transaction.postings.size)
        assertThrows(IllegalArgumentException::class.java) {
            LedgerTransaction(
                LedgerEntryId("ledger-2"),
                listOf(
                    LedgerPosting(AccountId("debit"), MonetaryAmount(-100)),
                    LedgerPosting(AccountId("credit"), MonetaryAmount(50)),
                ),
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            LedgerTransaction(
                LedgerEntryId("ledger-3"),
                listOf(
                    LedgerPosting(AccountId("same"), MonetaryAmount(-100)),
                    LedgerPosting(AccountId("same"), MonetaryAmount(100)),
                ),
            )
        }
    }

    @Test
    fun appliesBalancedPostingsToEconomyOwnedBalances() {
        val ledger = LedgerState(
            mapOf(
                AccountId("cash") to AccountBalance(AccountId("cash"), 1000),
                AccountId("income") to AccountBalance(AccountId("income"), 0),
            ),
        )
        val transaction = LedgerTransaction(
            LedgerEntryId("ledger-1"),
            listOf(
                LedgerPosting(AccountId("cash"), MonetaryAmount(100)),
                LedgerPosting(AccountId("income"), MonetaryAmount(-100)),
            ),
        )

        val updated = ledger.post(transaction)
        assertEquals(1100L, updated.balances[AccountId("cash")]?.balanceMinorUnits)
        assertEquals(-100L, updated.balances[AccountId("income")]?.balanceMinorUnits)
    }
}
