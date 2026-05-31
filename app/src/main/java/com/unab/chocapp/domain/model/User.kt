package com.unab.chocapp.domain.model

data class User(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val idType: String,
    val idNumber: String,
    val profilePicUrl: String? = null,
    val termsAccepted: Boolean
)
