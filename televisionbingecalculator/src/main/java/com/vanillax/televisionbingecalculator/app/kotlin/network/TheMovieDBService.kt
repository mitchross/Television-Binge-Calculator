package com.vanillax.televisionbingecalculator.app.kotlin.network

import com.vanillax.televisionbingecalculator.app.BuildConfig
import com.vanillax.televisionbingecalculator.app.kotlin.network.response.CastResponse
import com.vanillax.televisionbingecalculator.app.kotlin.network.response.Providers
import com.vanillax.televisionbingecalculator.app.kotlin.network.response.QueryResponse
import com.vanillax.televisionbingecalculator.app.kotlin.network.response.SeasonResponse
import com.vanillax.televisionbingecalculator.app.kotlin.network.response.TVShowByIdResponse
import io.reactivex.Single
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TheMovieDBService {
    companion object {
        val instance by lazy {
            val client = OkHttpClient.Builder().addInterceptor { chain ->
                val request = chain.request()
                val url = request.url.newBuilder().addQueryParameter("api_key", BuildConfig.TMDB_API_KEY).build()
                chain.proceed(request.newBuilder().url(url).build())
            }.build()
            create("https://api.themoviedb.org/3/", client)
        }

        fun create(baseUrl: String, client: OkHttpClient): TheMovieDBService =
            Retrofit.Builder()
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .baseUrl(baseUrl)
                .build().create(TheMovieDBService::class.java)
    }

    @GET("search/tv")
    fun queryTV(@Query("query") show: String): Single<QueryResponse>

    @GET("search/movie")
    fun queryMovie(@Query("query") show: String): Single<QueryResponse>

    @GET("{type}/{id}")
    fun details(@Path("type") type: String, @Path("id") id: Int): Single<TVShowByIdResponse>

    @GET("tv/{id}/season/{season}")
    fun season(@Path("id") id: Int, @Path("season") season: Int): Single<SeasonResponse>

    @GET("{type}/{id}/credits")
    fun credits(@Path("type") type: String, @Path("id") id: Int): Single<CastResponse>

    @GET("{type}/{id}/watch/providers")
    fun providers(@Path("type") type: String, @Path("id") id: Int): Single<Providers>
}
