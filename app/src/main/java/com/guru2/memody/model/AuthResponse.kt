package com.guru2.memody.model

data class SignupResponse(
    val userId: Long
)

data class ApiErrorResponse(
    val code: String?,
    val message: String?
)
