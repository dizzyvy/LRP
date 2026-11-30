package com.dizzyvy.lrp

import com.dizzyvy.lrp.domain.identity.LifeId
import com.dizzyvy.lrp.domain.time.GregorianDate
import com.dizzyvy.lrp.simulation.life.LifeApplicationService
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayableLifeSnapshotCodecTest {
    @Test
    fun roundTripsTheActiveMvpLifeAndTimeline() {
        val service = LifeApplicationService()
        val initial = service.createSeedLife(
            LifeId("life-1"),
            GregorianDate(2025, 1, 1),
        )
        val advanced = service.advanceOneYear(initial)

        val restored = PlayableLifeSnapshotCodec.decode(
            PlayableLifeSnapshotCodec.encode(advanced),
        )

        assertEquals(advanced, restored)
    }
}
