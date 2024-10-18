package com.allfuel.autooplata.network.adapter

import com.allfuel.autooplata.model.request.CreatePaymentRequest
import com.allfuel.autooplata.model.response.AdapterResponse
import com.allfuel.autooplata.model.valueobjects.AdapterStation
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AdapterApi {
    @GET("v1/stations")
    suspend fun getStations(
        @Query("pos") pos: String,
        @Query("provider") provider: String
    ): List<AdapterStation>

    @POST("v1/payment")
    suspend fun createPayment(
        @Body createPaymentRequest: CreatePaymentRequest
    ): AdapterResponse
}