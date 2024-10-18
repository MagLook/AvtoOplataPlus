package com.allfuel.autooplata.repository

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import com.allfuel.autooplata.MainActivity
import com.allfuel.autooplata.db.LocalDatabase
import com.allfuel.autooplata.model.request.AuthConfirmRequest
import com.allfuel.autooplata.model.request.AuthRequest
import com.allfuel.autooplata.model.request.BaseRequest
import com.allfuel.autooplata.model.request.BlockCardRequest
import com.allfuel.autooplata.model.request.CompaniesGetRequest
import com.allfuel.autooplata.model.request.CreatePaymentRequest
import com.allfuel.autooplata.model.request.DriverCardsRequest
import com.allfuel.autooplata.model.request.DriverInfoRequest
import com.allfuel.autooplata.model.request.DriverUpdateRequest
import com.allfuel.autooplata.model.request.FlowMonthRequest
import com.allfuel.autooplata.model.request.GoodsRequest
import com.allfuel.autooplata.model.request.LoginRequest
import com.allfuel.autooplata.model.request.NotificationReadRequest
import com.allfuel.autooplata.model.request.NotificationsRequest
import com.allfuel.autooplata.model.request.ServiceMessageRequest
import com.allfuel.autooplata.model.request.StationGroupsRequest
import com.allfuel.autooplata.model.request.StationsGetRequest
import com.allfuel.autooplata.model.request.StationsSearchRequest
import com.allfuel.autooplata.model.request.TransactionsRequest
import com.allfuel.autooplata.model.response.AdapterResponse
import com.allfuel.autooplata.model.response.BaseResponse
import com.allfuel.autooplata.model.response.ErrorData
import com.allfuel.autooplata.model.response.ErrorResponse
import com.allfuel.autooplata.model.response.LoginResponse
import com.allfuel.autooplata.model.valueobjects.AdapterStation
import com.allfuel.autooplata.model.valueobjects.DriverInfo
import com.allfuel.autooplata.model.valueobjects.Station
import com.allfuel.autooplata.network.adapter.NetworkObject
import com.allfuel.autooplata.network.main.ServerApi
import com.allfuel.autooplata.utils.API_PASSWORD
import com.allfuel.autooplata.utils.API_URL
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.HttpException
import javax.inject.Inject

class Repository @Inject constructor(
    private val localDatabase: LocalDatabase,
    private val serverApi: ServerApi,
    @ApplicationContext private val context: Context
) {
    private suspend fun login(): BaseResponse {
        val res = try {
            serverApi.logIn(
                BaseRequest("login", LoginRequest("UserMobile", API_PASSWORD))
            )
        } catch (e: Exception) {
            e.parseResponse()
        }

        if (res.error == null && res is LoginResponse) {
            localDatabase.setAccessToken("Bearer ${res.result}")
        }
        return res
    }

    fun logOut() {
        localDatabase.setLoggedIn(false)
        localDatabase.setPhone("")
        localDatabase.setAccessToken("")
    }

    suspend fun personAuth(phone: String, type: Int): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.personAuth(
                    localDatabase.getAccessToken(),
                    BaseRequest("person_auth", AuthRequest(phone, type = type))
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun personAuthConfirm(code: String, phone: String): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.personAuthConfirm(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "person_auth_confirm", AuthConfirmRequest(
                            phone, code
                        )
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun sendServiceMessage(message: String): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.sendServiceMessage(
                    localDatabase.getAccessToken(),
                    BaseRequest("service_message_send", ServiceMessageRequest(message = message))
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getGoods(): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getGoods(
                    localDatabase.getAccessToken(),
                    BaseRequest("book_get", GoodsRequest())
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getAllowedGoods(): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getGoods(
                    localDatabase.getAccessToken(),
                    BaseRequest("book_get", GoodsRequest("goods_allow"))
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getDriverCards(): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getDriverCards(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "driver_cards",
                        DriverCardsRequest(phone = getFormattedPhone())
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getCompany(id: Int): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getCompanies(
                    localDatabase.getAccessToken(),
                    BaseRequest("companies_get", CompaniesGetRequest.newInstance(id))
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getDriverInfo(): BaseResponse {
        var phone = localDatabase.getPhone().filter { it in "0123456789" }
        if (phone[0] == '7') {
            phone = phone.substring(1)
        }
        val res = makeRequest {
            try {
                serverApi.getDriverInfo(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "drivers_get",
                        DriverInfoRequest.newInstance(
                            "[%]$phone"
                        )
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getFlowMonth(number: Int): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getFlowMonth(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "report_card_stats",
                        FlowMonthRequest(number = number)
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getTransactions(number: String): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getTransactions(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "transactions_get",
                        TransactionsRequest.newInstance(number)
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun blockCard(number: Int): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.blockCard(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "card_block",
                        BlockCardRequest(card = number)
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun unblockCard(number: Int): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.unblockCard(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "card_unblock",
                        BlockCardRequest(card = number)
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getNotifications(): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getNotifications(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "notifications_get",
                        NotificationsRequest(account = getFormattedPhone())
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun readNotifications(ids: List<Int>): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.readNotifications(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "notifications_read",
                        NotificationReadRequest(ids)
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun updateProfile(driverInfo: DriverInfo): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.updateDriver(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "driver_update",
                        DriverUpdateRequest(driverInfo, company_id = driverInfo.company.id)
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getStationGroups(): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getStationGroups(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "station_groups",
                        StationGroupsRequest()
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getStations(
        groups: List<Int>?,
        services: List<Int>?,
        allowRub: Boolean,
        allowLtr: Boolean,
        allowWater: Boolean
    ): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getStations(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "stations_get",
                        StationsGetRequest.newInstance(
                            groups,
                            services,
                            allowRub,
                            allowLtr,
                            allowWater
                        )
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun getAllStations(): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getStations(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "stations_get",
                        StationsGetRequest.newAllInstance()
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    suspend fun searchStations(
        query: String,
        services: List<Int>
    ): BaseResponse {
        val res = makeRequest {
            try {
                serverApi.getStations(
                    localDatabase.getAccessToken(),
                    BaseRequest(
                        "stations_get",
                        StationsSearchRequest.newInstance(query, services)
                    )
                )
            } catch (e: Exception) {
                e.parseResponse()
            }
        }
        return res
    }

    fun getStationGroupImage(id: Int) = GlideUrl(
        "${API_URL}image/station_group/8/$id/${if (context.isDarkThemeOn()) "night" else "light"}",
        LazyHeaders.Builder().addHeader("Authorization", localDatabase.getAccessToken()).build()
    )

    private suspend fun makeRequest(body: suspend () -> BaseResponse): BaseResponse {
        if (localDatabase.getAccessToken().isNotEmpty()) {
            var res = body()
            if (res.error != null) {
                if (res.error!!.code == 1009) {
                    login()
                    res = body()
                }
            }
            return res
        } else {
            login()
            return body()
        }
    }

    private fun reloadApp() {
        context.startActivity(Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        })
    }

    private fun Exception.parseResponse(): BaseResponse {
        return ErrorResponse().apply {
            error = ErrorData(
                code = Int.MAX_VALUE,
                message = message ?: ""
            )
        }
    }

    private fun getFormattedPhone(): String {
        val p = localDatabase.getPhone().filter { it in "0123456789" }
        return if (p[0] == '7') {
            "8${p.substring(1)}"
        } else {
            p
        }
    }

    suspend fun getAdapterStation(station: Station): AdapterStation? {
        val emitent = station.emitent.id
        val id = station.origin_id

        return try {
            NetworkObject.getService().getStations(id, emitent.toString()).first()
            //NetworkObject.getService().getStations("190011", "1").first()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createPayment(createPaymentRequest: CreatePaymentRequest): AdapterResponse {
        return try {
            NetworkObject.getService().createPayment(createPaymentRequest)
        } catch (e: HttpException) {
            e.printStackTrace()
            val response = Gson().fromJson(
                e.response()!!.errorBody()!!.string(),
                AdapterResponse::class.java
            )
            response
        } catch (e: Exception) {
            AdapterResponse(message = "Ошибка сети. Проверьте подключение к интернету")
        }
    }

    companion object {
        fun Context.isDarkThemeOn(): Boolean {
            return resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK == UI_MODE_NIGHT_YES
        }
    }
}