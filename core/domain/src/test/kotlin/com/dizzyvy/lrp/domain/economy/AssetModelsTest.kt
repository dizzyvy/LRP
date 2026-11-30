package com.dizzyvy.lrp.domain.economy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AssetModelsTest {
    @Test
    fun retainsAssetIdsAndStatuses() {
        assertEquals("asset-1", AssetId("asset-1").value)
        assertEquals(5, AssetStatus.entries.size)
    }

    @Test
    fun rejectsBlankAssetIds() {
        assertThrows(IllegalArgumentException::class.java) { AssetId(" ") }
    }
}
