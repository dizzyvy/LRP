package com.dizzyvy.lrp.domain.attributes

@JvmInline
value class AttributeValue(val value: Int) {
    init {
        require(value in 0..100) { "Attribute value must be between 0 and 100." }
    }
}
