package com.example.ceylonessence.data

// --- Auth requests ---

data class LoginReq(
    val email: String,
    val password: String
)

data class RegisterReq(
    val name: String,
    val email: String,
    val password: String,
    // Laravel Fortify expects this key if you confirm on the client
    val password_confirmation: String? = null
)

// --- Auth responses ---

data class LoginRes(
    val token: String,   // Bearer token returned by your API
    val user: User
)

// Keep this simple; add fields as your backend returns them
data class User(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null
)
