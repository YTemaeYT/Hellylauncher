package com.hellylauncher.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

private val Purple = Color(0xFF9B5CFF)
private val Background = Color(0xFF100B1C)
private val SurfaceDark = Color(0xFF211632)
private val http = OkHttpClient()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HellyLauncherApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HellyLauncherApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("helly_settings", 0) }
    var page by remember { mutableStateOf("Главная") }
    var loader by remember { mutableStateOf("Fabric") }
    var version by remember { mutableStateOf(prefs.getString("version", "1.21.4") ?: "1.21.4") }
    var folder by remember { mutableStateOf<Uri?>(null) }
    var versions by remember { mutableStateOf(emptyList<String>()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var editLayout by remember { mutableStateOf(false) }
    var homeOrder by remember {
        mutableStateOf((prefs.getString("home_order", "loader,version,play") ?: "loader,version,play").split(",").filter { it in listOf("loader", "version", "play") })
    }
    val scope = rememberCoroutineScope()
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (_: Exception) {}
            folder = uri
        }
    }

    fun moveItem(index: Int, delta: Int) {
        val target = index + delta
        if (target !in homeOrder.indices) return
        val changed = homeOrder.toMutableList()
        val item = changed.removeAt(index)
        changed.add(target, item)
        homeOrder = changed
        prefs.edit().putString("home_order", changed.joinToString(",")).apply()
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Background, surface = SurfaceDark)) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(containerColor = SurfaceDark) {
                    listOf("Главная" to Icons.Default.Home, "Версии" to Icons.Default.Extension, "Моды" to Icons.Default.ViewModule, "Файлы" to Icons.Default.Folder, "Настройки" to Icons.Default.Settings).forEach { (name, icon) ->
                        NavigationBarItem(selected = page == name || (page == "Раскладка" && name == "Настройки"), onClick = { page = name }, icon = { Icon(icon, null) }, label = { Text(name, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, indicatorColor = Purple.copy(alpha = .2f), selectedTextColor = Color.White, unselectedTextColor = Color.LightGray))
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("HELLY", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("LAUNCHER", color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.weight(1f))
                    Text("0.2.0", color = Color.LightGray, fontSize = 12.sp)
                }
                Spacer(Modifier.height(20.dp))
                when (page) {
                    "Главная" -> {
                        Text("ТВОЙ MINECRAFT", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Готов к игре?", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        homeOrder.forEach { part ->
                            when (part) {
                                "loader" -> Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text("Загрузчик", color = Color.LightGray)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("Fabric", "Vanilla").forEach { item -> FilterChip(selected = loader == item, onClick = { loader = item }, label = { Text(item) }) }
                                        }
                                    }
                                }
                                "version" -> Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text("Версия Minecraft", color = Color.LightGray)
                                        Text(version, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                        TextButton(onClick = { page = "Версии" }) { Text("Выбрать версию") }
                                    }
                                }
                                "play" -> Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Button(onClick = { message = "Игровой движок Android ещё не подключён. Сейчас нельзя честно запустить Minecraft из этой сборки." }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                                            Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("ИГРАТЬ")
                                        }
                                        if (message.isNotBlank()) Text(message, color = Color(0xFFFFCC80), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    "Версии" -> {
                        Text("Стабильные версии", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Показываются только официальные релизы Minecraft.", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Fabric", "Vanilla").forEach { item -> FilterChip(selected = loader == item, onClick = { loader = item; versions = emptyList(); message = "" }, label = { Text(item) }) }
                        }
                        Text("Выбрано: $version", color = Color.LightGray)
                        Button(onClick = {
                            loading = true; message = ""
                            scope.launch {
                                try {
                                    val releases = loadReleaseVersions()
                                    versions = if (loader == "Vanilla") releases else {
                                        val fabric = loadFabricGameVersions()
                                        fabric.filter { it in releases }
                                    }
                                    if (version !in versions && versions.isNotEmpty()) version = versions.first()
                                    message = if (versions.isEmpty()) "Стабильные версии не найдены." else "Загружено релизов: ${versions.size}"
                                } catch (e: Exception) { message = e.message ?: "Не удалось загрузить версии." }
                                loading = false
                            }
                        }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Загрузить релизы") }
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Purple)
                        Text(message, color = Color.LightGray)
                        LazyColumn { itemsIndexed(versions) { _, item ->
                            ListItem(headlineContent = { Text(item, color = Color.White) }, trailingContent = {
                                TextButton(onClick = { version = item; prefs.edit().putString("version", item).apply() }) { Text(if (version == item) "Выбрано" else "Выбрать") }
                            }, colors = ListItemDefaults.colors(containerColor = Background))
                        } }
                    }
                    "Моды" -> {
                        Text("Моды", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.padding(16.dp)) {
                                Icon(Icons.Default.Extension, null, tint = Purple)
                                Text("Менеджер модов", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Раздел будет подключён к игровой папке после интеграции игрового движка.", color = Color.LightGray)
                            }
                        }
                    }
                    "Файлы" -> {
                        Text("Папка игры", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { folderPicker.launch(null) }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                            Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("Выбрать папку")
                        }
                        Text(folder?.toString() ?: "Папка ещё не выбрана", color = Color.LightGray, fontSize = 12.sp)
                    }
                    "Раскладка" -> {
                        Text("Редактор раскладки", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Меняй порядок блоков на главном экране. Изменения сохраняются автоматически.", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))
                        homeOrder.forEachIndexed { index, part ->
                            val title = when (part) { "loader" -> "Выбор загрузчика"; "version" -> "Выбор версии"; else -> "Кнопка Играть" }
                            Card(Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(title, color = Color.White, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { moveItem(index, -1) }, enabled = index > 0) { Icon(Icons.Default.KeyboardArrowUp, "Выше", tint = Purple) }
                                    IconButton(onClick = { moveItem(index, 1) }, enabled = index < homeOrder.lastIndex) { Icon(Icons.Default.KeyboardArrowDown, "Ниже", tint = Purple) }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { homeOrder = listOf("loader", "version", "play"); prefs.edit().putString("home_order", "loader,version,play").apply() }) { Text("Сбросить раскладку") }
                    }
                    else -> {
                        Text("Настройки", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Редактор раскладки", color = Color.White, modifier = Modifier.weight(1f))
                                    Switch(checked = editLayout, onCheckedChange = { editLayout = it })
                                }
                                Text("Перестановка блоков главного экрана.", color = Color.LightGray, fontSize = 12.sp)
                                Button(onClick = { page = "Раскладка" }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Открыть редактор") }
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun loadReleaseVersions(): List<String> = withContext(Dispatchers.IO) {
    val request = Request.Builder().url("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").build()
    http.newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("Ошибка списка Minecraft: HTTP ${response.code}")
        val root = org.json.JSONObject(response.body?.string() ?: "{}")
        val data = root.optJSONArray("versions") ?: JSONArray()
        (0 until data.length()).mapNotNull { i ->
            data.optJSONObject(i)?.takeIf { it.optString("type") == "release" }?.optString("id")
        }
    }
}

private suspend fun loadFabricGameVersions(): List<String> = withContext(Dispatchers.IO) {
    val request = Request.Builder().url("https://meta.fabricmc.net/v2/versions/game").build()
    http.newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("Ошибка списка Fabric: HTTP ${response.code}")
        val data = JSONArray(response.body?.string() ?: "[]")
        (0 until data.length()).mapNotNull { data.optJSONObject(it)?.optString("version") }.distinct()
    }
}
