package pro.progr.authkit

import retrofit2.Response
import retrofit2.http.POST

interface SessionApi {
    @POST("auth/logout")
    suspend fun logout(): Response<Unit>
}
