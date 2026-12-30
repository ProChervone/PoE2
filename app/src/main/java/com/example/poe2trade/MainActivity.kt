package com.example.poe2trade

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PoE2TradeApp()
            }
        }
    }
}

@Composable
fun PoE2TradeApp() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var poeSessId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Поиск") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Мои лоты") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("Трекер") },
                    icon = {}
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> PoE2TradeWebView(
                    url = "https://pathofexile2.com/ru/trade/search/poe2/",
                    onSessionCaptured = { sessId, _ ->
                        if (poeSessId == null) {
                            poeSessId = sessId
                            Toast.makeText(context, "Сессия аккаунта подключена!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                1 -> PoE2TradeWebView(
                    url = "https://pathofexile2.com/ru/trade/search/poe2/Standard",
                    onSessionCaptured = { _, _ -> }
                )
                2 -> {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (poeSessId != null)
                                "Аккаунт авторизован. Можно добавлять предметы в отслеживание."
                            else
                                "Сначала войдите в аккаунт на вкладке «Поиск»."
                        )
                    }
                }
            }
        }
    }
}
