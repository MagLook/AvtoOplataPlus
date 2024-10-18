package com.allfuel.autooplata.viewmodels

import android.location.Location
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allfuel.autooplata.model.response.*
import com.allfuel.autooplata.model.valueobjects.*
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.utils.SingleLiveEvent
import com.yandex.mapkit.map.CameraPosition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel() {
    private val TAG = "MainViewModel"

    val notificationsData: MutableLiveData<List<NotificationData>> = MutableLiveData()
    val cardsInfoData: MutableLiveData<List<Card>> = MutableLiveData()
    val driverInfoData: MutableLiveData<DriverInfo> = MutableLiveData()
    val stationGroups: MutableLiveData<List<StationGroup>> = MutableLiveData()
    val goodsData: MutableLiveData<List<Good>> = MutableLiveData()
    val goodsAllowedData: MutableLiveData<List<Good>> = MutableLiveData()
    val stations: MutableLiveData<List<Station>> = MutableLiveData()
    val allStations: MutableLiveData<List<Station>> = MutableLiveData(emptyList())
    val onUpdateError: MutableLiveData<String> = SingleLiveEvent()
    val onError: MutableLiveData<String> = SingleLiveEvent()
    val onMessage: MutableLiveData<String> = SingleLiveEvent()
    val onSupportMessageSent: MutableLiveData<Unit> = SingleLiveEvent()
    val onUpdateSelectedCard: MutableLiveData<Unit> = SingleLiveEvent()
    var selectedCard = 0

    var cameraPosition: CameraPosition? = null

    var filter: StationsFilter = StationsFilter(
        groups = emptyList(),
        services = emptyList(),
        waterStations = false,
        allowRub = true,
        allowLtr = true,
        bestPrice = true,
        nearStations = false,
        serviceType = ServiceType.AZS
    )
    lateinit var selectedStation: Station
    var selectedTransaction: Transaction? = null
    var lastLocation: Location? = null
    var searchedStations: List<Station>? = null
    lateinit var selectedCardDetail: Card
    lateinit var selectedPaymentCard: Card

    lateinit var selectedAdapterStation: AdapterStation
    lateinit var selectedAdapterService: AdapterService
    var selectedAmount: Double = 0.0

    fun updateInfo() {
        viewModelScope.launch {
            val cardsInfoResponse = repository.getDriverCards()
            if (cardsInfoResponse.error != null) {
                onUpdateError.value = cardsInfoResponse.error!!.message
                return@launch
            }
            val cardList = (cardsInfoResponse as DriverCardsResponse).result

            val goodsResponse = repository.getGoods()
            if (goodsResponse.error != null) {
                onUpdateError.value = goodsResponse.error!!.message
                return@launch
            }
            val goods = (goodsResponse as GoodsResponse).result
            goodsData.value = goods

            val goodsAllowedResponse = repository.getAllowedGoods()
            if (goodsAllowedResponse.error != null) {
                onUpdateError.value = goodsAllowedResponse.error!!.message
                return@launch
            }
            val goodsAllowed = (goodsAllowedResponse as GoodsResponse).result
            goodsAllowedData.value = goodsAllowed

            cardList.forEach {
                it.purses.forEach { p ->
                    val productsString = mutableListOf<String>()
                    p.product.forEach { product ->
                        val good = goods.first { g -> g.id == product }
                        productsString.add(good.shortname ?: good.name)
                    }
                    p.productString = productsString
                }
            }

            cardList.forEach {
                val companiesResponse = repository.getCompany(it.company_id)
                if (companiesResponse.error != null) {
                    onUpdateError.value = companiesResponse.error!!.message
                    return@launch
                }
                it.companyName = (companiesResponse as CompaniesGetResponse).result.first().name
            }

            val userInfoResponse = repository.getDriverInfo()
            if (userInfoResponse.error != null) {
                onUpdateError.value = userInfoResponse.error!!.message
                return@launch
            }
            val driverInfo = (userInfoResponse as DriverInfoResponse).result.first()

            cardList.forEach {
                val flowMonthResponse = repository.getFlowMonth(it.number)
                if (flowMonthResponse.error != null) {
                    onUpdateError.value = flowMonthResponse.error!!.message
                    return@launch
                }
                it.flowMonth = (flowMonthResponse as FlowMonthResponse).result.flow_month[1]

                val transactionsResponse = repository.getTransactions(it.number.toString())
                if (transactionsResponse.error != null) {
                    onUpdateError.value = transactionsResponse.error!!.message
                    return@launch
                }
                it.transactions =
                    (transactionsResponse as TransactionsResponse).result.transactions.toMutableList()
                allStations.value = allStations.value!! + transactionsResponse.result.stations
            }

            val notificationsResponse = repository.getNotifications()
            if (notificationsResponse.error != null) {
                onUpdateError.value = notificationsResponse.error!!.message
                return@launch
            }
            val notifications = (notificationsResponse as NotificationsResponse).result

            val stationGroupsResponse = repository.getStationGroups()
            if (stationGroupsResponse.error != null) {
                onUpdateError.value = stationGroupsResponse.error!!.message
                return@launch
            }
            val groups = (stationGroupsResponse as StationGroupsResponse).result
            stationGroups.value = groups

            resetStationsFilter()

            cardsInfoData.value = cardList
            driverInfoData.value = driverInfo
            notificationsData.value = notifications

            if (this@MainViewModel::selectedCardDetail.isInitialized) {
                cardList.firstOrNull { it.number == selectedCardDetail.number }?.let {
                    selectedCardDetail = it
                    (onUpdateSelectedCard as SingleLiveEvent).call()
                }
            }
        }
    }

    fun resetStationsFilter() {
        filter = StationsFilter(
            groups = stationGroups.value!!.map { it.isChecked = true; it },
            services = goodsAllowedData.value!!.map { it.isChecked = false; it },
            waterStations = false,
            allowRub = true,
            allowLtr = true,
            bestPrice = true,
            nearStations = false,
            serviceType = ServiceType.AZS
        )
    }

    fun updateStations() {
        viewModelScope.launch {
            var services = filter.services.filter { it.isChecked }.map { it.id }
            if (services.isEmpty()) {
                services = filter.services.map { it.id }
            }
            val stationsResponse =
                repository.getStations(
                    filter.groups.filter { it.isChecked }.map { it.id },
                    services,
                    filter.allowRub,
                    filter.allowLtr,
                    filter.waterStations
                )
            if (stationsResponse.error != null) {
                onError.value = stationsResponse.error!!.message
                return@launch
            }
            var result = (stationsResponse as StationsGetResponse).result
            if (filter.nearStations) {
                result = result.filter { s ->
                    val stationLocation = Location("STATION")
                    stationLocation.latitude = s.address.latitude!!
                    stationLocation.longitude = s.address.longitude!!
                    lastLocation != null && lastLocation!!.distanceTo(stationLocation) <= 3000.0
                }
            }
            stations.value = result
        }
    }

    fun lockCard(card: Int) {
        viewModelScope.launch {
            val res = repository.blockCard(card)
            if (res.error != null) {
                onError.value = res.error!!.message
            } else {
                updateInfo()
            }
        }
    }

    fun unlockCard(card: Int) {
        viewModelScope.launch {
            val res = repository.unblockCard(card)
            if (res.error != null) {
                onError.value = res.error!!.message
            } else {
                updateInfo()
            }
        }
    }

    fun readNotifications() {
        viewModelScope.launch {
            val res = repository.readNotifications(notificationsData.value!!.filter { it.read == 0 }
                .map { it.id })
            if (res.error != null) {
                notificationsData.value = notificationsData.value!!.map { it.copy(read = 1) }
            }
        }
    }

    fun updateDriver(driverInfo: DriverInfo) {
        viewModelScope.launch {
            val res = repository.updateProfile(driverInfo)
            if (res.error != null) {
                onError.value = res.error!!.message
            } else {
                driverInfoData.value = driverInfo
            }
        }
    }

    fun sendSupportMessage(message: String) {
        viewModelScope.launch {
            val res = repository.sendServiceMessage(message)
            if (res.error != null) {
                onError.value = res.error!!.message
                return@launch
            }
            (onSupportMessageSent as SingleLiveEvent).call()
        }
    }

    companion object {
        const val CARD_LOCKED_MESSAGE = "CARD_LOCKED_MESSAGE"
        const val CARD_UNLOCKED_MESSAGE = "CARD_UNLOCKED_MESSAGE"
    }
}