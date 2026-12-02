package cl.duoc.cloro.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // 10.0.2.2 apunta al localhost del PC desde el emulador Android
    private const val HOST = "http://10.0.2.2"

    private val okHttpClient: OkHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder().addInterceptor(logger).build()
    }

    private fun buildRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usuariosApi: UsuariosApi by lazy { buildRetrofit("$HOST:8081/").create(UsuariosApi::class.java) }
    val puntosApi: PuntosApi by lazy { buildRetrofit("$HOST:8082/").create(PuntosApi::class.java) }
    val medicionesApi: MedicionesApi by lazy { buildRetrofit("$HOST:8083/").create(MedicionesApi::class.java) }
    val alertasApi: AlertasApi by lazy { buildRetrofit("$HOST:8084/").create(AlertasApi::class.java) }
    val climaApi: ClimaExternalApi by lazy { buildRetrofit("https://api.open-meteo.com/").create(ClimaExternalApi::class.java) }
}