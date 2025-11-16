package uy.edu.fing.tse.hcenapp.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

data class MobileTokenRequest(
    val tokenValue: String
)

interface HcenApi {

    // POST /hcen/api/users/{ci}/device-tokens
    @POST("users/{ci}/device-tokens")
    suspend fun registerDeviceToken(
        @Path("ci") ci: String,
        @Body body: MobileTokenRequest
    ): Response<Unit>
}
