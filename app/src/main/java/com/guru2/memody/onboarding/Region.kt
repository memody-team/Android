package com.guru2.memody.onboarding

import java.io.Serializable

data class Region(
    val siDo: String,
    val siGunGu: String,
    val dong: String
) : Serializable {
    fun displayText(): String = "$siDo $siGunGu $dong"
}
