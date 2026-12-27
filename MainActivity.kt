package com.fakegram.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

private val TgBlue = Color(0xFF229ED9)
private val Bg = Color(0xFFF2F5F7)
private val Ink = Color(0xFF17212B)
private val Muted = Color(0xFF78909C)

data class Chat(val name: String, val message: String, val time: String, val avatar: String, val unread: Int = 0, val kind: String = "личный")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FakeGramApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FakeGramApp() {
    var tab by remember { mutableStateOf("Чаты") }
    var stars by remember { mutableIntStateOf(25000) }
    var selectedChat by remember { mutableStateOf<Chat?>(null) }
    var showTopUp by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf("") }

    val chats = remember {
        listOf(
            Chat("Alex", "Бро, подарок уже у тебя 🎁", "00:18", "A", 2),
            Chat("Denis", "Этот NFT выглядит мощно 🔥", "23:41", "D"),
            Chat("Max", "Спасибо за звёзды ⭐", "Вчера", "M", 1),
            Chat("FakeGram News", "Новые подарки уже доступны", "Вчера", "F", 0, "канал"),
            Chat("VIP Lounge", "Добро пожаловать в группу", "Пн", "V", 4, "группа")
        )
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = TgBlue, background = Bg, surface = Color.White)) {
        Scaffold(
            topBar = {
                if (selectedChat == null) {
                    TopAppBar(
                        title = {
                            Column {
                                Text("FakeGram", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 21.sp)
                                Text("DEMO · локальный симулятор", color = Color.White.copy(alpha = .8f), fontSize = 10.sp)
                            }
                        },
                        navigationIcon = { IconButton(onClick = { tab = "Профиль" }) { Icon(Icons.Default.Menu, null, tint = Color.White) } },
                        actions = {
                            TextButton(onClick = { showTopUp = true }) {
                                Text("⭐ ${stars}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { toast = "Поиск доступен в демонстрационной версии" }) {
                                Icon(Icons.Default.Search, null, tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = TgBlue)
                    )
                } else {
                    TopAppBar(
                        title = { Column { Text(selectedChat!!.name, color = Color.White); Text("был(а) недавно · демо", color = Color.White.copy(.8f), fontSize = 11.sp) } },
                        navigationIcon = { IconButton(onClick = { selectedChat = null }) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) } },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = TgBlue)
                    )
                }
            },
            bottomBar = {
                if (selectedChat == null) NavigationBar(containerColor = Color.White) {
                    listOf("Контакты", "Звонки", "Чаты", "Настройки").forEach { label ->
                        NavigationBarItem(
                            selected = tab == label, onClick = { tab = label },
                            icon = { Icon(when(label) { "Контакты" -> Icons.Default.People; "Звонки" -> Icons.Default.Call; "Чаты" -> Icons.Default.Chat; else -> Icons.Default.Settings }, null) },
                            label = { Text(label) }
                        )
                    }
                }
            },
            containerColor = Bg
        ) { padding ->
            if (selectedChat != null) {
                ChatScreen(selectedChat!!, Modifier.padding(padding), onAction = { toast = it })
            } else {
                when (tab) {
                    "Чаты" -> ChatList(chats, Modifier.padding(padding), onOpen = { selectedChat = it })
                    "Контакты" -> SimplePage("Контакты", "Создавай вымышленные профили и открывай тестовые диалоги.")
                    "Звонки" -> SimplePage("Звонки", "История звонков в демо-режиме.")
                    else -> SettingsPage(stars, onGift = { tab = "Подарки" }, onTopUp = { showTopUp = true })
                }
            }
        }

        if (showTopUp) {
            AlertDialog(
                onDismissRequest = { showTopUp = false },
                title = { Text("Бесплатные звёзды ⭐") },
                text = { Text("Добавить 1 000 звёзд в локальный демо-баланс? Они существуют только внутри FakeGram.") },
                confirmButton = {
                    TextButton(onClick = { stars += 1000; showTopUp = false; toast = "+1 000 демо-звёзд ⭐" }) { Text("Получить бесплатно") }
                },
                dismissButton = { TextButton(onClick = { showTopUp = false }) { Text("Отмена") } }
            )
        }
        if (toast.isNotBlank()) {
            AlertDialog(onDismissRequest = { toast = "" }, confirmButton = { TextButton(onClick = { toast = "" }) { Text("ОК") } },
                title = { Text("FakeGram · Demo") }, text = { Text(toast) })
        }
    }
}

@Composable
fun ChatList(chats: List<Chat>, modifier: Modifier = Modifier, onOpen: (Chat) -> Unit) {
    Column(modifier.fillMaxSize()) {
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Все чаты", fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("⭐ Подарки и звёзды — демо", color = Muted, fontSize = 11.sp)
            }
        }
        LazyColumn {
            items(chats) { chat ->
                Row(
                    Modifier.fillMaxWidth().background(Color.White).clickable { onOpen(chat) }.padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(52.dp).background(avatarColor(chat.avatar), CircleShape), contentAlignment = Alignment.Center) {
                        Text(chat.avatar, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(chat.name, fontWeight = FontWeight.SemiBold, color = Ink)
                            if (chat.kind != "личный") { Spacer(Modifier.width(6.dp)); Text(chat.kind, color = TgBlue, fontSize = 10.sp) }
                            Spacer(Modifier.weight(1f))
                            Text(chat.time, color = Muted, fontSize = 11.sp)
                        }
                        Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1)
                    }
                    if (chat.unread > 0) {
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.background(TgBlue, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp)) {
                            Text("${chat.unread}", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFFE9EEF1), thickness = .6.dp)
            }
        }
    }
}

@Composable
fun ChatScreen(chat: Chat, modifier: Modifier = Modifier, onAction: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    val messages = remember(chat.name) {
        mutableStateListOf(
            "Привет! Это тестовый диалог FakeGram.",
            "Здесь можно разыгрывать вымышленные переписки.",
            "Отправь мне подарок 🎁"
        )
    }
    Column(modifier.fillMaxSize()) {
        Surface(color = Color(0xFFE5F0F6), modifier = Modifier.fillMaxWidth()) {
            Text("ДЕМОНСТРАЦИЯ · сообщения не отправляются в Telegram", Modifier.padding(8.dp), color = Color(0xFF547080), fontSize = 10.sp)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Surface(color = Color(0xFFD8F4CB), shape = RoundedCornerShape(14.dp)) {
                        Text(msg, Modifier.padding(11.dp), color = Ink, fontSize = 14.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onAction("Выбери подарок в разделе настроек или добавь его через демо-действие.") }) { Icon(Icons.Default.CardGiftcard, null, tint = TgBlue) }
            OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), placeholder = { Text("Сообщение") }, singleLine = true)
            IconButton(onClick = { if (draft.isNotBlank()) { messages.add(draft); draft = "" } }) { Icon(Icons.Default.Send, null, tint = TgBlue) }
        }
    }
}

@Composable
fun SettingsPage(stars: Int, onGift: () -> Unit, onTopUp: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Аккаунт", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("Мой профиль", fontWeight = FontWeight.Bold, color = Ink)
                Text("@fakegram_demo · локальный профиль", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Text("Баланс: ⭐ $stars", color = TgBlue, fontWeight = FontWeight.Bold)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Виртуальная экономика", fontWeight = FontWeight.Bold, color = Ink)
                Button(onClick = onTopUp, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Бесплатно получить 1 000 звёзд") }
                OutlinedButton(onClick = onGift, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.CardGiftcard, null); Spacer(Modifier.width(6.dp)); Text("NFT-подарки (демо)") }
                Text("Звёзды, подарки и переводы — вымышленные элементы интерфейса. Реальных платежей и блокчейн-транзакций нет.", color = Muted, fontSize = 11.sp)
            }
        }
        Text("FakeGram v1.0 · Demo build", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun SimplePage(title: String, description: String) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(description, color = Muted)
        Text("Демо-режим: данные хранятся только в текущем запуске приложения.", color = Muted, fontSize = 12.sp)
    }
}

fun avatarColor(seed: String): Color {
    val colors = listOf(Color(0xFF579BD3), Color(0xFF8A70C7), Color(0xFF4D9A83), Color(0xFFCB8B54), Color(0xFFCA6C83))
    return colors[(seed.firstOrNull()?.code ?: 0) % colors.size]
}
