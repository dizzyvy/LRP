package com.dizzyvy.lrp.domain.world

@JvmInline
value class CountryId(val value: String) {
    init {
        require(value.isNotBlank()) { "Country ID cannot be blank." }
    }
}

@JvmInline
value class CityId(val value: String) {
    init {
        require(value.isNotBlank()) { "City ID cannot be blank." }
    }
}

data class LocationReference(
    val countryId: CountryId,
    val cityId: CityId?,
)
