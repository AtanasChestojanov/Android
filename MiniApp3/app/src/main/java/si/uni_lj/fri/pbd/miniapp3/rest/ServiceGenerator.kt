package si.uni_lj.fri.pbd.miniapp3.rest

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import si.uni_lj.fri.pbd.miniapp3.Constants
import java.util.concurrent.TimeUnit

object ServiceGenerator {
    private var sBuilder: Retrofit.Builder? = null
    private var sHttpClient: OkHttpClient.Builder? = null
    private var sRetrofit: Retrofit? = null

    private fun init() {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        sHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .readTimeout(30, TimeUnit.SECONDS)
            .connectTimeout(30, TimeUnit.SECONDS)

        sBuilder = Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())

        sRetrofit = sHttpClient?.build()?.let { sBuilder?.client(it)?.build() }
//        sRetrofit = sBuilder?.client(sHttpClient?.build())?.build()   vaka  bese prvo
    }

    fun <S> createService(serviceClass: Class<S>): S {
        if (sRetrofit == null) {
            init()
        }
        return sRetrofit!!.create(serviceClass)
    }

    init {
        init()
    }
}
