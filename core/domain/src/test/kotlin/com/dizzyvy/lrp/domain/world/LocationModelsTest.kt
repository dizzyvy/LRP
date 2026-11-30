package com.dizzyvy.lrp.domain.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LocationModelsTest {
    @Test
    fun retainsOptionalCuratedCityReference() {
        val country = LocationReference(CountryId("country-1"), null)
        val city = LocationReference(CountryId("country-1"), CityId("city-1"))

        assertEquals(CityId("city-1"), city.cityId)
        assertEquals(null, country.cityId)
    }

    @Test
    fun rejectsBlankLocationIdentifiers() {
        assertThrows(IllegalArgumentException::class.java) {
            CountryId(" ")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CityId("")
        }
    }
}
