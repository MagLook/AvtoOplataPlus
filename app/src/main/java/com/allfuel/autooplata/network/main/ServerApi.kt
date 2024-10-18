package com.allfuel.autooplata.network.main

import com.allfuel.autooplata.model.request.BaseRequest
import com.allfuel.autooplata.model.response.*
import retrofit2.http.*

interface ServerApi {
    @POST("v1/login")
    suspend fun logIn(
        @Body baseRequest: BaseRequest
    ): LoginResponse

    @POST("beta/person_auth")
    suspend fun personAuth(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): IntResponse

    @POST("beta/person_auth_confirm")
    suspend fun personAuthConfirm(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): AuthConfirmResponse

    @POST("v1/service_message_send")
    suspend fun sendServiceMessage(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): IntResponse

    @POST("v1/book_get")
    suspend fun getGoods(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): GoodsResponse

    @POST("v1/driver_cards")
    suspend fun getDriverCards(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): DriverCardsResponse

    @POST("v1/companies_get")
    suspend fun getCompanies(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): CompaniesGetResponse

    @POST("v1/drivers_get")
    suspend fun getDriverInfo(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): DriverInfoResponse

    @POST("v1/report_card_stats")
    suspend fun getFlowMonth(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): FlowMonthResponse

    @POST("v2/transactions_get")
    suspend fun getTransactions(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): TransactionsResponse

    @POST("v1/card_block")
    suspend fun blockCard(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): IntResponse

    @POST("v1/card_unblock")
    suspend fun unblockCard(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): IntResponse

    @POST("v1/notifications_get")
    suspend fun getNotifications(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): NotificationsResponse

    @POST("v1/notifications_read")
    suspend fun readNotifications(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): IntResponse

    @POST("v1/driver_update")
    suspend fun updateDriver(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): IntResponse

    @POST("v1/station_groups")
    suspend fun getStationGroups(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): StationGroupsResponse

    @POST("v2/stations_get")
    suspend fun getStations(
        @Header("Authorization") accessToken: String,
        @Body baseRequest: BaseRequest
    ): StationsGetResponse
}