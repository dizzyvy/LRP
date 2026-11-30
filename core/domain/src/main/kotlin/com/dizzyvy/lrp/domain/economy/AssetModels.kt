package com.dizzyvy.lrp.domain.economy

@JvmInline
value class AssetId(val value: String) {
    init {
        require(value.isNotBlank()) { "Asset ID cannot be blank." }
    }
}

enum class AssetStatus {
    OWNED,
    LEASED,
    SOLD,
    LOST,
    LIENED,
}
