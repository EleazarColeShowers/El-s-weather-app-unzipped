package com.example.elsweatherapp.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class WeatherViewModel(private val dataStore: DataStoreManager) : ViewModel() {
    private val _weatherData = MutableLiveData<WeatherResponse?>()
    val weatherData: LiveData<WeatherResponse?> = _weatherData

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun getWeather(city: String) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {

                dataStore.saveLastCity(city)

                val response = RetrofitInstance.api.getWeatherByCity(
                    city,
                    "5aceabe03fa0cc425801a0f231dbae86"
                )
                _weatherData.value = response
            } catch (e: java.net.UnknownHostException) {
                _errorMessage.value = "You're not online"
                _weatherData.value = null
            } catch (e: retrofit2.HttpException) {
                _errorMessage.value = "City not found"
                _weatherData.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Something went wrong"
                _weatherData.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun loadLastCity(onLoaded: (String) -> Unit) {
        viewModelScope.launch {
            dataStore.lastSearchedCity.collect { city ->
                city?.let { onLoaded(it) }
            }
        }
    }
}

class WeatherViewModelFactory(
    private val dataStore: DataStoreManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(dataStore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
