package com.example.elsweatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elsweatherapp.ui.theme.ElsWeatherAppTheme
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import com.example.elsweatherapp.data.DataStoreManager
import com.example.elsweatherapp.data.WeatherViewModel
import com.example.elsweatherapp.data.WeatherViewModelFactory


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dataStore = DataStoreManager(applicationContext)
        val factory = WeatherViewModelFactory(dataStore)
        val viewModel: WeatherViewModel by viewModels { factory }
        enableEdgeToEdge()
        setContent {
            ElsWeatherAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    WeatherMainScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun WeatherMainScreen(viewModel: WeatherViewModel) {
    var city by remember { mutableStateOf(TextFieldValue("")) }
    var showWeather by remember { mutableStateOf(false) }
    val weatherData by viewModel.weatherData.observeAsState()

    val conditionText = weatherData?.weather?.firstOrNull()?.main ?: "Unknown"
    val weatherIcon = getWeatherIcon(conditionText)

    val backgroundImage = painterResource(id = R.drawable.weatherbg)

    val isLoading by viewModel.isLoading.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLastCity { lastCity ->
            city = TextFieldValue(lastCity)
            viewModel.getWeather(lastCity)
            showWeather = true
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = backgroundImage,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Weather App", style = MaterialTheme.typography.headlineSmall, color = Color.White)

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Enter city") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedLabelColor = Color.White,
                    focusedLabelColor = Color.White,
                    cursorColor = Color.White,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    showWeather = true
                    viewModel.getWeather(city.text)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Search")
            }

            Spacer(modifier = Modifier.height(24.dp))
            if (isLoading) {
                CircularProgressIndicator(color = Color.White)
            } else if (errorMessage != null) {
                Text(errorMessage!!, color = Color.Red)
            } else if (showWeather && weatherData != null) {
                val cityName = weatherData?.name ?: ""
                val temperature = "${weatherData?.main?.temp ?: "--"}°C"
                val condition = "Condition: ${weatherData?.weather?.firstOrNull()?.main ?: "Unknown"}"

                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA)) // more solid for clarity
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = cityName,
                            fontSize = 22.sp,
                            color = Color(0xFF00796B),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Image(
                            painter = weatherIcon,
                            contentDescription = "Weather Icon",
                            modifier = Modifier.size(72.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = temperature,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = condition,
                            fontSize = 18.sp,
                            color = Color.DarkGray
                        )
                    }
                }

            } else if (showWeather) {
                Text("Loading or no data found...", color = Color.White)
            }
        }
    }
}

@Composable
fun getWeatherIcon(condition: String): Painter {
    return when (condition.lowercase()) {
        "clear" -> painterResource(id = R.drawable.ic_clear)
        "clouds" -> painterResource(id = R.drawable.ic_cloud)
        "rain" -> painterResource(id = R.drawable.ic_rain)
        "drizzle" -> painterResource(id = R.drawable.ic_rain)
        "thunderstorm" -> painterResource(id = R.drawable.ic_thunderstorm)
        "snow" -> painterResource(id = R.drawable.ic_snow)
        "mist", "fog", "haze" -> painterResource(id = R.drawable.ic_foggy)
        else -> painterResource(id = R.drawable.ic_cloud) // fallback
    }
}

