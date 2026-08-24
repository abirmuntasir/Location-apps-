package com.example.locationsir.Model

import java.io.Serializable

data class AppUsers(
    val userId: String = "",
    val email: String = "",
    val username: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
) : Serializable {
    constructor() : this("", "", "", null, null)
}