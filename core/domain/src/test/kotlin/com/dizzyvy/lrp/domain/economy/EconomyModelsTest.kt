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
}
