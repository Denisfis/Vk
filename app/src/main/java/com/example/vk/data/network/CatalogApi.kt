package com.example.vk.data.network

import com.example.vk.data.appdetails.AppDetailsDto
import com.example.vk.data.applist.AppDto
import kotlinx.coroutines.delay
import retrofit2.http.GET
import retrofit2.http.Path

interface CatalogApi {

    /** GET http://185.103.109.134/catalog */
    @GET("catalog")
    suspend fun getCatalog(): List<AppDto>

    /** GET http://185.103.109.134/catalog/{id}, где id берётся из элемента каталога */
    @GET("catalog/{id}")
    suspend fun getAppDetails(@Path("id") id: String): AppDetailsDto

    /**
     * Сервер рейтинг не отдаёт. Реализация по умолчанию эмулирует сеть:
     * Retrofit такие методы не превращает в HTTP-вызов.
     */
    @Suppress("UNUSED_PARAMETER")
    suspend fun getRating(id: String): Float {
        delay(1_500)
        return (30..50).random() / 10f
    }
}
