package com.example

import kotlinx.serialization.Serializable

@Serializable
data class ShortenRequest(val longUrl: String)

@Serializable
data class ShortenResponse(
    val shortCode: String,
    val shortUrl: String
)

@Serializable
data class StatsResponse(
    val shortCode: String,
    val longUrl: String,
    val clickCount: Int,
    val createdAt: String?
)

@Serializable
data class ErrorResponse(val error: String)