package com.hellylauncher.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HellyLauncherApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HellyLauncherApp() {
    var page by remember { mutableStateOf("Главная") }
    var loader by remember { mutableStateOf("Fabric") }
    var version by remember { mutableStateOf("1.21.4") }
    var folder by remember { mutableStateOf<Uri?>(null) }
    var versions by remember { mutableStateOf(emptyList<String>()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var editLayout by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (_: Exception) {}
            folder = uri
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Background, surface = SurfaceDark)) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(containerColor = SurfaceDark) {
                    listOf("Главная" to Icons.Default.Home, "Версии" to Icons.Default.Extension, "Моды" to Icons.Default.ViewModule, "Файлы" to Icons.Default.Folder, "Настройки" to Icons.Default.Settings).forEach { (name, icon) ->
                        NavigationBarItem(selected = page == name, onClick = { page = name }, icon = { Icon(icon, null) }, label = { Text(name, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, indicatorColor = Purple.copy(alpha = .2f), selectedTextColor = Color.White, unselectedTextColor = Color.LightGray))
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("HELLY", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("LAUNCHER", color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.weight(1f))
                    Text("0.1.0", color = Color.LightGray, fontSize = 12.sp)
                }
                Spacer(Modifier.height(20.dp))
                when (page) {
                    "Главная" -> {
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                Text("ТВОЙ MINECRAFT", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Готов к игре?", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(14.dp))
                                Text("Загрузчик", color = Color.LightGray)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Fabric", "Vanilla").forEach { item -> FilterChip(selected = loader == item, onClick = { loader = item }, label = { Text(item) }) }
                                }
                                OutlinedTextField(value = version, onValueChange = { version = it }, label = { Text("Версия Minecraft") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { page = "Версии" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                                    Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("ВЫБРАТЬ ВЕРСИЮ")
                                }
                                Text("Запуск игры будет добавлен после интеграции игрового ядра и Java.", color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                    "Версии" -> {
                        Text("Версии и загрузчики", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Fabric", "Vanilla").forEach { item -> FilterChip(selected = loader == item, onClick = { loader = item }, label = { Text(item) }) } }
                        Text("Выбрано: $version", color = Color.LightGray)
                        Button(onClick = {
                            loading = true; message = ""
                            scope.launch {
                                try {
                                    versions = loadFabricGameVersions()
                                    if (versions.isNotEmpty()) version = versions.first()
                                    message = "Список версий Fabric загружен."
                                } catch (e: Exception) { message = e.message ?: "Не удалось загрузить версии." }
                                loading = false
                            }
                        }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Загрузить версии Fabric") }
                        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(message, color = Color.LightGray)
                        LazyColumn { items(versions) { item ->
                            ListItem(headlineContent = { Text(item, color = Color.White) }, trailingContent = { TextButton(onClick = { version = item }) { Text("Выбрать") } }, colors = ListItemDefaults.colors(containerColor = Background))
                        } }
                        if (loader == "Vanilla") Text("Vanilla: версию можно указать на главной странице. Загрузка официального manifest добавится позже.", color = Color.LightGray)
                    }
                    "Моды" -> {
                        Text("Моды", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.padding(16.dp)) {
                                Icon(Icons.Default.Extension, null, tint = Purple)
                                Text("Менеджер модов", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Раздел подготовлен. Сканирование папки mods, установка и удаление .jar будут добавлены следующим этапом.", color = Color.LightGray)
                            }
                        }
                    }
                    "Файлы" -> {
                        Text("Папка .minecraft", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { folderPicker.launch(null) }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                            Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("Выбрать папку")
                        }
                        Text(folder?.toString() ?: "Папка ещё не выбрана", color = Color.LightGray, fontSize = 12.sp)
                        Text("Android предоставляет доступ к выбранной папке через системный файловый интерфейс.", color = Color.LightGray)
                    }
                    else -> {
                        Text("Настройки", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Редактирование раскладки", color = Color.White, modifier = Modifier.weight(1f))
                                    Switch(checked = editLayout, onCheckedChange = { editLayout = it })
                                }
                                Text("Перетаскивание элементов и сохранение позиций будут реализованы в следующей версии.", color = Color.LightGray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun loadFabricGameVersions(): List<String> = withContext(Dispatchers.IO) {
    val request = Request.Builder().url("https://meta.fabricmc.net/v2/versions/game").build()
    OkHttpClient().newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("HTTP ${response.code}")
        val data = JSONArray(response.body?.string() ?: "[]")
        (0 until data.length()).mapNotNull { data.optJSONObject(it)?.optString("version") }.distinct()
    }
}
