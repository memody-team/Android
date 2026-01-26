package com.guru2.memody.model

data class PatchRegionRequest(
    val region: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)