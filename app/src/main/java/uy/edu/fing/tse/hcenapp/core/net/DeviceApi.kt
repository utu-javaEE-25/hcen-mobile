package uy.edu.fing.tse.hcenapp.core.net

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * POST /api/users/{userCI}/device-tokens
 */
interface DeviceApi {

    @POST("users/{userCI}/device-tokens")
    suspend fun register(
        @Path("userCI") userCi: String,
        @Body body: DeviceRegisterReq
    )
}

data class DeviceRegisterReq(
    val tokenValue: String
)
