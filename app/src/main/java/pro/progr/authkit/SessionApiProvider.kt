package pro.progr.authkit

import okhttp3.OkHttpClient
import pro.progr.authapi.AuthInterface
import pro.progr.authapi.UnauthorizedInterceptor
import pro.progr.authapi.signingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object SessionApiProvider {
    fun api(auth: AuthInterface, baseUrl: String): SessionApi {
        require(baseUrl.startsWith("https://") && baseUrl.endsWith("/")) {
            "Auth API base URL must use HTTPS and end with /"
        }
        val http = OkHttpClient.Builder()
            .followSslRedirects(false)
            .addInterceptor { chain ->
                if (!chain.request().url.isHttps) throw java.io.IOException("HTTPS required")
                chain.proceed(chain.request())
            }
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(signingInterceptor(auth))
            .addInterceptor(UnauthorizedInterceptor(auth))
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SessionApi::class.java)
    }
}
