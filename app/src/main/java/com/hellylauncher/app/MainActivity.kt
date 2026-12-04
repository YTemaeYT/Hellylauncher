package com.hellylauncher.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

private val Purple = Color(0xFF9B5CFF)
private val Background = Color(0xFF100B1C)
private val SurfaceDark = Color(0xFF211632)
private val http = OkHttpClient()

private data class FabricLoader(val version: String, val stable: Boolean)
private data class TouchKey(val name: String, val key: String, val x: Float, val y: Float, val size: Float)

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
    var folderUri by remember { mutableStateOf(prefs.getString("minecraft_tree_uri", null)?.let(Uri::parse)) }
    var versions by remember { mutableStateOf(emptyList<String>()) }
    var fabricLoaders by remember { mutableStateOf(emptyList<FabricLoader>()) }
    var selectedFabric by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var message by remember { mutableStateOf("") }
    var controls by remember { mutableStateOf(loadTouchKeys(prefs.getString("touch_layout", null))) }
    val scope = rememberCoroutineScope()
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) { }
            folderUri = uri
            prefs.edit().putString("minecraft_tree_uri", uri.toString()).apply()
            message = "Папка Minecraft сохранена."
        }
    }

    fun saveControls(updated: List<TouchKey>) {
        controls = updated
        prefs.edit().putString("touch_layout", saveTouchKeys(updated)).apply()
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Background, surface = SurfaceDark)) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(containerColor = SurfaceDark) {
                    listOf(
                        "Главная" to Icons.Default.Home,
                        "Версии" to Icons.Default.Extension,
                        "Моды" to Icons.Default.ViewModule,
                        "Файлы" to Icons.Default.Folder,
                        "Настройки" to Icons.Default.Settings
                    ).forEach { (name, icon) ->
                        NavigationBarItem(
                            selected = page == name || (page == "Раскладка" && name == "Настройки"),
                            onClick = { page = name },
                            icon = { Icon(icon, null) },
                            label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Purple, indicatorColor = Purple.copy(alpha = .2f),
                                selectedTextColor = Color.White, unselectedTextColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("JUX", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text(" / HELLY", color = Purple, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.weight(1f))
                    Text("0.3.0", color = Color.LightGray, fontSize = 12.sp)
                }
                Spacer(Modifier.height(18.dp))
                when (page) {
                    "Главная" -> {
                        Text("MINECRAFT JAVA", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Готов к игре?", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Загрузчик", color = Color.LightGray)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Fabric", "Vanilla").forEach {
                                        FilterChip(selected = loader == it, onClick = { loader = it }, label = { Text(it) })
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Версия Minecraft", color = Color.LightGray)
                                Text(version, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { page = "Версии" }) { Text("Выбрать версию") }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Игровая папка", color = Color.LightGray)
                                Text(folderUri?.lastPathSegment ?: "Не выбрана", color = Color.White, maxLines = 1)
                                TextButton(onClick = { folderPicker.launch(null) }) { Text("Выбрать .minecraft") }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { message = "Игровой движок Jux/Pojav ещё не подключён к этому исходному проекту. Установка профиля Fabric и файлов игры доступна отдельно." },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple)
                        ) {
                            Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("ИГРАТЬ")
                        }
                        if (message.isNotBlank()) Text(message, color = Color(0xFFFFCC80), fontSize = 12.sp)
                    }
                    "Версии" -> {
                        Text("Версии Minecraft", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Загружаются только официальные релизы.", color = Color.LightGray, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Fabric", "Vanilla").forEach {
                                FilterChip(selected = loader == it, onClick = {
                                    loader = it; versions = emptyList(); fabricLoaders = emptyList(); message = ""
                                }, label = { Text(it) })
                            }
                        }
                        Button(onClick = {
                            loading = true; message = ""
                            scope.launch {
                                try {
                                    versions = if (loader == "Vanilla") loadReleaseVersions()
                                    else loadFabricGameVersions().filter { it in loadReleaseVersions() }
                                    if (version !in versions && versions.isNotEmpty()) version = versions.first()
                                    message = "Найдено версий: ${versions.size}"
                                    if (loader == "Fabric" && version.isNotBlank()) {
                                        fabricLoaders = loadFabricLoaders(version)
                                        selectedFabric = fabricLoaders.firstOrNull()?.version.orEmpty()
                                    }
                                } catch (e: Exception) { message = e.message ?: "Не удалось загрузить версии." }
                                loading = false
                            }
                        }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Загрузить версии") }
                        if (versions.isNotEmpty()) {
                            Text("Выбрано: $version", color = Color.LightGray)
                            LazyColumn(Modifier.weight(1f)) {
                                itemsIndexed(versions) { _, item ->
                                    ListItem(
                                        headlineContent = { Text(item, color = Color.White) },
                                        trailingContent = {
                                            TextButton(onClick = {
                                                version = item; prefs.edit().putString("version", item).apply()
                                                if (loader == "Fabric") scope.launch {
                                                    try {
                                                        fabricLoaders = loadFabricLoaders(item)
                                                        selectedFabric = fabricLoaders.firstOrNull()?.version.orEmpty()
                                                    } catch (e: Exception) { message = e.message ?: "Ошибка Fabric Meta." }
                                                }
                                            }) { Text(if (version == item) "Выбрано" else "Выбрать") }
                                        },
                                        colors = ListItemDefaults.colors(containerColor = Background)
                                    )
                                }
                            }
                        }
                        if (loader == "Fabric") {
                            Spacer(Modifier.height(8.dp))
                            Text("Fabric Loader", color = Color.White, fontWeight = FontWeight.Bold)
                            if (fabricLoaders.isEmpty()) Text("Нажми «Загрузить версии», чтобы получить загрузчики.", color = Color.LightGray, fontSize = 12.sp)
                            fabricLoaders.take(12).forEach { item ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = selectedFabric == item.version, onClick = { selectedFabric = item.version })
                                    Text(item.version + if (item.stable) " · stable" else "", color = Color.White)
                                }
                            }
                            Button(
                                enabled = !loading && selectedFabric.isNotBlank() && folderUri != null,
                                onClick = {
                                    loading = true; progress = 0f; message = "Подготовка Fabric..."
                                    scope.launch {
                                        try {
                                            installFabricProfile(context, folderUri!!, version, selectedFabric) { p, text ->
                                                progress = p; message = text
                                            }
                                            message = "Fabric $selectedFabric для Minecraft $version записан в .minecraft/versions."
                                        } catch (e: Exception) { message = "Ошибка установки: ${e.message ?: "неизвестная ошибка"}" }
                                        loading = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Purple)
                            ) { Text("Установить Fabric в .minecraft") }
                            if (folderUri == null) Text("Сначала выбери папку .minecraft во вкладке «Файлы».", color = Color(0xFFFFCC80), fontSize = 12.sp)
                        }
                        if (loading) LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth(), color = Purple)
                        Text(message, color = Color.LightGray, fontSize = 12.sp)
                    }
                    "Моды" -> {
                        Text("Моды", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Папка mods находится внутри выбранной .minecraft. После подключения игрового движка здесь появится полноценное управление JAR-модами.", color = Color.LightGray)
                    }
                    "Файлы" -> {
                        Text("Папка игры", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { folderPicker.launch(null) }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                            Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("Выбрать папку .minecraft")
                        }
                        Text(folderUri?.toString() ?: "Папка ещё не выбрана", color = Color.LightGray, fontSize = 12.sp)
                        Text("Выбери существующую .minecraft или создай новую папку через системный выбор файлов.", color = Color.LightGray, fontSize = 12.sp)
                    }
                    "Раскладка" -> {
                        Text("Раскладка управления", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Настрой кнопки, подписи, размер и расположение. Профиль сохраняется на телефоне.", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        BoxWithConstraints(
                            Modifier.fillMaxWidth().height(220.dp).background(Color(0xFF090611), RoundedCornerShape(14.dp))
                        ) {
                            controls.forEach { key ->
                                Button(
                                    onClick = { },
                                    modifier = Modifier.offset(x = maxWidth * key.x, y = maxHeight * key.y)
                                        .size((key.size * 1.4f).dp.coerceIn(34.dp, 72.dp)),
                                    contentPadding = PaddingValues(2.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Purple.copy(alpha = .75f))
                                ) { Text(key.key, fontSize = 10.sp) }
                            }
                        }
                        LazyColumn(Modifier.weight(1f)) {
                            itemsIndexed(controls) { index, key ->
                                Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                                    Column(Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(key.name, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            OutlinedTextField(
                                                value = key.key,
                                                onValueChange = { value ->
                                                    val next = controls.toMutableList()
                                                    next[index] = key.copy(key = value.take(10))
                                                    saveControls(next)
                                                },
                                                label = { Text("Клавиша") },
                                                modifier = Modifier.width(125.dp),
                                                singleLine = true
                                            )
                                            IconButton(onClick = {
                                                if (controls.size > 1) saveControls(controls.filterIndexed { i, _ -> i != index })
                                            }) { Icon(Icons.Default.Delete, null, tint = Color.LightGray) }
                                        }
                                        Text("Позиция X", color = Color.LightGray, fontSize = 11.sp)
                                        Slider(value = key.x, onValueChange = { value ->
                                            val next = controls.toMutableList(); next[index] = key.copy(x = value); saveControls(next)
                                        }, valueRange = 0f..0.85f)
                                        Text("Позиция Y", color = Color.LightGray, fontSize = 11.sp)
                                        Slider(value = key.y, onValueChange = { value ->
                                            val next = controls.toMutableList(); next[index] = key.copy(y = value); saveControls(next)
                                        }, valueRange = 0f..0.75f)
                                        Text("Размер", color = Color.LightGray, fontSize = 11.sp)
                                        Slider(value = key.size, onValueChange = { value ->
                                            val next = controls.toMutableList(); next[index] = key.copy(size = value); saveControls(next)
                                        }, valueRange = 24f..52f)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                val n = controls.size + 1
                                saveControls(controls + TouchKey("Кнопка $n", "KEY", .6f, .4f, 34f))
                            }) { Text("Добавить кнопку") }
                            OutlinedButton(onClick = { saveControls(defaultTouchKeys()) }) { Text("Сбросить") }
                        }
                    }
                    else -> {
                        Text("Настройки", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Управление", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Редактор сенсорной раскладки", color = Color.LightGray, fontSize = 12.sp)
                                Button(onClick = { page = "Раскладка" }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                                    Text("Изменить раскладку")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun defaultTouchKeys() = listOf(
    TouchKey("Вперёд", "W", .12f, .48f, 38f),
    TouchKey("Влево", "A", .02f, .60f, 38f),
    TouchKey("Назад", "S", .12f, .60f, 38f),
    TouchKey("Вправо", "D", .22f, .60f, 38f),
    TouchKey("Прыжок", "SPACE", .82f, .54f, 42f),
    TouchKey("Присесть", "SHIFT", .72f, .68f, 38f),
    TouchKey("Инвентарь", "E", .88f, .12f, 34f)
)

private fun loadTouchKeys(raw: String?): List<TouchKey> {
    if (raw.isNullOrBlank()) return defaultTouchKeys()
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            TouchKey(o.optString("name"), o.optString("key"), o.optDouble("x").toFloat(), o.optDouble("y").toFloat(), o.optDouble("size", 38.0).toFloat())
        }.ifEmpty { defaultTouchKeys() }
    } catch (_: Exception) { defaultTouchKeys() }
}

private fun saveTouchKeys(keys: List<TouchKey>): String {
    val array = JSONArray()
    keys.forEach { key ->
        array.put(JSONObject().put("name", key.name).put("key", key.key).put("x", key.x).put("y", key.y).put("size", key.size))
    }
    return array.toString()
}

private suspend fun loadReleaseVersions(): List<String> = withContext(Dispatchers.IO) {
    val root = JSONObject(fetchTextBlocking("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
    val data = root.optJSONArray("versions") ?: JSONArray()
    (0 until data.length()).mapNotNull { i ->
        data.optJSONObject(i)?.takeIf { it.optString("type") == "release" }?.optString("id")
    }
}

private suspend fun loadFabricGameVersions(): List<String> = withContext(Dispatchers.IO) {
    val data = JSONArray(fetchTextBlocking("https://meta.fabricmc.net/v2/versions/game"))
    (0 until data.length()).mapNotNull { data.optJSONObject(it)?.optString("version") }.distinct()
}

private suspend fun loadFabricLoaders(gameVersion: String): List<FabricLoader> = withContext(Dispatchers.IO) {
    val data = JSONArray(fetchTextBlocking("https://meta.fabricmc.net/v2/versions/loader/$gameVersion"))
    (0 until data.length()).mapNotNull { i ->
        data.optJSONObject(i)?.optJSONObject("loader")?.let {
            FabricLoader(it.optString("version"), it.optBoolean("stable"))
        }
    }
}

private suspend fun installFabricProfile(
    context: Context,
    treeUri: Uri,
    gameVersion: String,
    loaderVersion: String,
    onProgress: (Float, String) -> Unit
) = withContext(Dispatchers.IO) {
    val root = DocumentFile.fromTreeUri(context, treeUri) ?: error("Не удалось открыть выбранную .minecraft")
    if (!root.canWrite()) error("Нет разрешения на запись в выбранную папку")
    onProgress(0.05f, "Получение списка версий Minecraft...")
    val manifest = JSONObject(fetchTextBlocking("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
    val entries = manifest.optJSONArray("versions") ?: JSONArray()
    val entry = (0 until entries.length()).mapNotNull { entries.optJSONObject(it) }
        .firstOrNull { it.optString("id") == gameVersion && it.optString("type") == "release" }
        ?: error("Релиз Minecraft $gameVersion не найден")
    val vanillaJsonText = fetchTextBlocking(entry.getString("url"))
    val vanillaJson = JSONObject(vanillaJsonText)
    onProgress(0.12f, "Сохранение профиля Minecraft...")
    writeDocumentText(context, root, "versions/$gameVersion/$gameVersion.json", vanillaJsonText)
    val clientUrl = vanillaJson.optJSONObject("downloads")?.optJSONObject("client")?.optString("url")
    if (!clientUrl.isNullOrBlank()) {
        downloadDocumentFile(context, root, "versions/$gameVersion/$gameVersion.jar", clientUrl, "application/java-archive")
    }
    val assetIndex = vanillaJson.optJSONObject("assetIndex")
    if (assetIndex != null) {
        val assetId = assetIndex.optString("id")
        val assetUrl = assetIndex.optString("url")
        if (assetId.isNotBlank() && assetUrl.isNotBlank()) {
            writeDocumentText(context, root, "assets/indexes/$assetId.json", fetchTextBlocking(assetUrl))
        }
    }
    onProgress(0.25f, "Загрузка библиотек Minecraft...")
    downloadLibraries(context, root, vanillaJson.optJSONArray("libraries"), onProgress, 0.25f, 0.52f)
    onProgress(0.55f, "Получение профиля Fabric...")
    val profileUrl = "https://meta.fabricmc.net/v2/versions/loader/$gameVersion/$loaderVersion/profile/json"
    val profileText = fetchTextBlocking(profileUrl)
    val profile = JSONObject(profileText)
    val profileId = profile.optString("id").ifBlank { "fabric-loader-$loaderVersion-$gameVersion" }
    onProgress(0.62f, "Загрузка библиотек Fabric...")
    downloadLibraries(context, root, profile.optJSONArray("libraries"), onProgress, 0.62f, 0.92f)
    writeDocumentText(context, root, "versions/$profileId/$profileId.json", profileText)
    ensureDocumentDirectory(root, "mods")
    writeDocumentText(
        context, root, ".hellylauncher/fabric-installed.json",
        JSONObject().put("minecraft", gameVersion).put("loader", loaderVersion)
            .put("profile", profileId).put("installedAt", System.currentTimeMillis()).toString(2)
    )
    onProgress(1f, "Профиль Fabric сохранён. Клиент и библиотеки загружены; игровые ресурсы и запуск требуют игрового движка.")
}

private fun downloadLibraries(
    context: Context,
    root: DocumentFile,
    libraries: JSONArray?,
    onProgress: (Float, String) -> Unit,
    start: Float,
    end: Float
) {
    if (libraries == null || libraries.length() == 0) return
    val artifacts = mutableListOf<Pair<String, String>>()
    for (i in 0 until libraries.length()) {
        val lib = libraries.optJSONObject(i) ?: continue
        val artifact = lib.optJSONObject("downloads")?.optJSONObject("artifact") ?: continue
        val url = artifact.optString("url")
        val path = artifact.optString("path")
        if (url.isNotBlank() && path.isNotBlank()) artifacts.add(path to url)
    }
    artifacts.distinctBy { it.first }.forEachIndexed { index, item ->
        val fraction = if (artifacts.isEmpty()) 1f else index.toFloat() / artifacts.size
        onProgress(start + (end - start) * fraction, "Библиотеки: \${index + 1}/\${artifacts.size}")
        downloadDocumentFile(context, root, "libraries/\${item.first}", item.second, "application/java-archive")
    }
}

private fun ensureDocumentDirectory(root: DocumentFile, relativePath: String): DocumentFile {
    var current = root
    relativePath.split('/').filter { it.isNotBlank() }.forEach { segment ->
        current = current.findFile(segment)?.takeIf { it.isDirectory }
            ?: current.createDirectory(segment)
            ?: error("Не удалось создать папку $segment")
    }
    return current
}

private fun documentFile(root: DocumentFile, relativePath: String, mime: String, overwrite: Boolean): DocumentFile {
    val parts = relativePath.split('/').filter { it.isNotBlank() }
    if (parts.isEmpty()) error("Пустой путь файла")
    val parentPath = parts.dropLast(1).joinToString("/")
    val parent = if (parentPath.isBlank()) root else ensureDocumentDirectory(root, parentPath)
    val name = parts.last()
    val existing = parent.findFile(name)
    if (existing != null && existing.isFile) {
        if (!overwrite) return existing
        existing.delete()
    }
    return parent.createFile(mime, name) ?: error("Не удалось создать файл $relativePath")
}

private fun writeDocumentText(context: Context, root: DocumentFile, path: String, value: String) {
    val file = documentFile(root, path, "application/json", true)
    context.contentResolver.openOutputStream(file.uri, "wt")?.bufferedWriter(Charsets.UTF_8)?.use {
        it.write(value)
    } ?: error("Не удалось записать $path")
}

private fun downloadDocumentFile(context: Context, root: DocumentFile, path: String, url: String, mime: String) {
    val existing = findDocumentFile(root, path)
    if (existing?.isFile == true && existing.length() > 0) return
    val file = documentFile(root, path, mime, true)
    val request = Request.Builder().url(url).header("User-Agent", "HellyLauncher/0.3").build()
    http.newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("Ошибка загрузки HTTP \${response.code}: $url")
        val body = response.body ?: error("Пустой файл: $url")
        context.contentResolver.openOutputStream(file.uri, "wt")?.use { output ->
            body.byteStream().use { input -> input.copyTo(output) }
        } ?: error("Не удалось записать $path")
    }
}

private fun findDocumentFile(root: DocumentFile, relativePath: String): DocumentFile? {
    val parts = relativePath.split('/').filter { it.isNotBlank() }
    var current = root
    parts.forEachIndexed { index, segment ->
        val next = current.findFile(segment) ?: return null
        if (index < parts.lastIndex && !next.isDirectory) return null
        current = next
    }
    return current
}

private fun fetchTextBlocking(url: String): String {
    val request = Request.Builder().url(url).header("User-Agent", "HellyLauncher/0.3").build()
    http.newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("HTTP ${response.code}: $url")
        return response.body?.string() ?: error("Пустой ответ сервера")
    }
}
