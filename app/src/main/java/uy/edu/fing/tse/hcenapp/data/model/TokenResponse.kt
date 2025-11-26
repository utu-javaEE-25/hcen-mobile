package uy.edu.fing.tse.hcenapp.data.model

import com.google.gson.annotations.SerializedName

data class TokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("expires_in") val expiresIn: Int,
    @SerializedName("id_token") val idToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?
)
