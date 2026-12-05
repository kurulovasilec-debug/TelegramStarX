package com.starx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101B2D)
private val Panel = Color(0xFF192941)
private val Accent = Color(0xFF55A7F7)
private val Gold = Color(0xFFFFD15C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StarXApp() }
    }
}

@Composable
fun StarXApp() {
    var tab by remember { mutableStateOf("Чаты") }
    var stars by remember { mutableLongStateOf(125000L) }
    var showEditor by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Navy,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf(
                        "Чаты" to Icons.Default.Chat,
                        "Подарки" to Icons.Default.CardGiftcard,
                        "Активы" to Icons.Default.AccountBalanceWallet,
                        "Профиль" to Icons.Default.Person
                    ).forEach { (name, icon) ->
                        NavigationBarItem(
                            selected = tab == name,
                            onClick = { tab = name },
                            icon = { Icon(icon, contentDescription = name) },
                            label = { Text(name) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent,
                                selectedTextColor = Accent,
                                indicatorColor = Accent.copy(alpha = .15f),
                                unselectedIconColor = Color.LightGray,
                                unselectedTextColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                TopBar(stars) { showEditor = true }
                when (tab) {
                    "Чаты" -> ChatsScreen()
                    "Подарки" -> GiftsScreen()
                    "Активы" -> AssetsScreen()
                    else -> ProfileScreen()
                }
            }
        }

        if (showEditor) {
            var draft by remember { mutableStateOf(stars.toString()) }
            AlertDialog(
                onDismissRequest = { showEditor = false },
                title = { Text("Настроить визуальный баланс ⭐") },
                text = {
                    Column {
                        Text("Это демонстрационное отображение. Реальный баланс Telegram не меняется.")
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it.filter(Char::isDigit).take(15) },
                            label = { Text("Количество звёзд") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        draft.toLongOrNull()?.let { stars = it }
                        showEditor = false
                    }) { Text("Сохранить") }
                },
                dismissButton = {
                    TextButton(onClick = { showEditor = false }) { Text("Отмена") }
                },
                containerColor = Panel,
                titleContentColor = Color.White,
                textContentColor = Color.LightGray
            )
        }
    }
}

@Composable
fun TopBar(stars: Long, onEdit: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Panel).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("StarX", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Ваше пространство общения", color = Color.LightGray, fontSize = 12.sp)
        }
        Surface(
            color = Color(0xFF3B3320),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.clickable { onEdit() }
        ) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("⭐", fontSize = 17.sp)
                Spacer(Modifier.width(6.dp))
                Text("%,d".format(stars), color = Gold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.Edit, null, tint = Gold, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String? = null) {
    Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 10.dp)) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) Text(subtitle, color = Color.LightGray, fontSize = 13.sp)
    }
}

@Composable
fun ChatsScreen() {
    SectionTitle("Сообщения", "Подключение настоящего Telegram через TDLib — следующий этап")
    CardRow("Официальная авторизация", "Вход по номеру телефона через Telegram", "🔐")
    CardRow("Ваши личные чаты", "После подключения здесь появятся реальные диалоги", "💬")
    CardRow("Группы и каналы", "Список чатов будет синхронизироваться с аккаунтом", "📢")
    Spacer(Modifier.height(14.dp))
    Surface(
        color = Panel, shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Статус подключения", color = Color.LightGray)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(Color(0xFFFFC857), CircleShape))
                Spacer(Modifier.width(8.dp))
                Text("Telegram ещё не подключён", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun GiftsScreen() {
    SectionTitle("Подарки", "Визуальная витрина")
    val gifts = listOf(
        Triple("🌹", "Роза", "Обычный подарок"),
        Triple("🎁", "Сюрприз", "Обычный подарок"),
        Triple("💎", "Алмаз", "Коллекционный предмет"),
        Triple("🚀", "Ракета", "Коллекционный предмет"),
        Triple("🧸", "Мишка", "Коллекционный предмет"),
        Triple("👑", "Корона", "Редкий предмет")
    )
    gifts.forEach { (emoji, name, type) ->
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 32.sp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, fontWeight = FontWeight.Bold)
                    Text(type, color = Color.LightGray, fontSize = 12.sp)
                }
                Text("Просмотр", color = Accent, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AssetsScreen() {
    SectionTitle("Активы", "Отображение балансов")
    AssetCard("TON", "0.00 TON", "💎", "Баланс появится после подключения кошелька")
    AssetCard("GRAM", "0 GRAM", "🪙", "Отдельный пользовательский визуальный счётчик")
    AssetCard("Telegram Stars", "Демо-баланс", "⭐", "Не является реальным балансом Telegram")
}

@Composable
fun ProfileScreen() {
    SectionTitle("Профиль", "Настройки приложения и аккаунта")
    Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(88.dp).background(Accent, CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("S", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color.White) }
            Spacer(Modifier.height(10.dp))
            Text("Пользователь StarX", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Telegram не подключён", color = Color.LightGray)
        }
    }
    Spacer(Modifier.height(20.dp))
    CardRow("Подключить Telegram", "Официальная авторизация через TDLib", "🔗")
    CardRow("Внешний вид", "Тема, оформление и анимации", "🎨")
    CardRow("Безопасность", "Сессии и настройки приватности", "🛡️")
}

@Composable
fun CardRow(title: String, subtitle: String, emoji: String) {
    Surface(
        color = Panel, shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 25.sp)
            Spacer(Modifier.width(13.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AssetCard(name: String, balance: String, emoji: String, note: String) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 26.sp)
                Spacer(Modifier.width(10.dp))
                Text(name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(balance, color = Gold, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(7.dp))
            Text(note, color = Color.LightGray, fontSize = 12.sp)
        }
    }
}
