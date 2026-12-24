package com.hellymods.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

private val Green = Color(0xFF20B66A)
private val DeepGreen = Color(0xFF087A45)
private val White = Color(0xFFFFFFFF)
private val Soft = Color(0xFFF2F8F4)
private val Ink = Color(0xFF17251D)
private val Gray = Color(0xFF68776E)

data class ModEntry(val title:String,val edition:String,val version:String,val loader:String,val author:String,val summary:String,val format:String)
private val demo = listOf(
    ModEntry("Freecam","Java","1.21.4","Fabric","emaeYT","Свободная камера и удобное исследование мира.","JAR"),
    ModEntry("Better Animations","Java","1.21.4","Fabric","Community","Визуальные улучшения анимаций персонажей.","JAR"),
    ModEntry("Utility Add-on","Bedrock","1.21+","Add-on","Community","Дополнение для Minecraft Bedrock Edition.","MCADDON"),
    ModEntry("Clean Texture Pack","Bedrock","1.20–1.21","Resource Pack","Community","Лёгкий ресурспак для Bedrock Edition.","MCPACK")
)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{ App() }}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun App(){
    var tab by remember{mutableStateOf("Каталог")}
    var edition by remember{mutableStateOf("Все")}
    var search by remember{mutableStateOf("")}
    var picked by remember{mutableStateOf<ModEntry?>(null)}
    MaterialTheme(colorScheme=lightColorScheme(primary=Green,secondary=DeepGreen,background=Soft,surface=White,onSurface=Ink)){
        Scaffold(containerColor=Soft,topBar={
            Column(Modifier.fillMaxWidth().background(White).padding(horizontal=20.dp, vertical=15.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){
                    Text("Helly",fontSize=27.sp,fontWeight=FontWeight.Black,color=Ink)
                    Text("Mods",fontSize=27.sp,fontWeight=FontWeight.Black,color=Green)
                    Spacer(Modifier.weight(1f))
                    Surface(color=Soft,shape=RoundedCornerShape(50)){Text("COMMUNITY",Modifier.padding(horizontal=11.dp,vertical=7.dp),fontSize=10.sp,color=DeepGreen,fontWeight=FontWeight.Bold)}
                }
                Text("Моды и дополнения Minecraft",color=Gray,fontSize=12.sp)
            }
        },bottomBar={
            NavigationBar(containerColor=White){
                listOf("Каталог","Загрузить","Профиль").forEach{item->
                    NavigationBarItem(selected=tab==item,onClick={tab=item},icon={Icon(when(item){"Каталог"->Icons.Default.Explore;"Загрузить"->Icons.Default.CloudUpload;else->Icons.Default.Person},null)},label={Text(item)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Green,indicatorColor=Green.copy(alpha=.12f),selectedTextColor=DeepGreen,unselectedTextColor=Gray))
                }
            }
        }){pad->
            when(tab){
                "Каталог"->Column(Modifier.padding(pad).padding(horizontal=16.dp)){
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value=search,onValueChange={search=it},modifier=Modifier.fillMaxWidth(),placeholder={Text("Найти мод...")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true,shape=RoundedCornerShape(16.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Green,unfocusedBorderColor=Color(0xFFDCE8DF),focusedContainerColor=White,unfocusedContainerColor=White))
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Все","Java","Bedrock").forEach{FilterChip(selected=edition==it,onClick={edition=it},label={Text(it)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Green.copy(alpha=.14f),selectedLabelColor=DeepGreen))}}
                    LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(top=8.dp,bottom=20.dp)){
                        items(demo.filter{(edition=="Все"||it.edition==edition)&&(search.isBlank()||it.title.contains(search,true)||it.author.contains(search,true))}){entry->
                            Card(modifier=Modifier.fillMaxWidth().clickable{picked=entry},shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=White),elevation=CardDefaults.cardElevation(1.dp)){
                                Column(Modifier.padding(16.dp)){
                                    Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(entry.title,fontWeight=FontWeight.Bold,fontSize=17.sp,color=Ink);Text("${entry.edition} • Minecraft ${entry.version}",color=Green,fontSize=12.sp)};Surface(color=Soft,shape=RoundedCornerShape(9.dp)){Text(entry.loader,Modifier.padding(horizontal=9.dp,vertical=6.dp),color=DeepGreen,fontSize=11.sp)}}
                                    Spacer(Modifier.height(8.dp));Text(entry.summary,color=Gray,fontSize=13.sp)
                                    Spacer(Modifier.height(10.dp));Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Person,null,tint=Gray,modifier=Modifier.size(14.dp));Text(" ${entry.author}",color=Gray,fontSize=11.sp);Spacer(Modifier.weight(1f));Text(entry.format,color=DeepGreen,fontSize=11.sp,fontWeight=FontWeight.Bold)}
                                }
                            }
                        }
                    }
                }
                "Загрузить"->Info("Опубликовать мод","Войдите в аккаунт, выберите Java или Bedrock и отправьте файл. Каждая публикация должна пройти проверку администратора emaeYT.")
                else->Info("Профиль","Здесь будут регистрация, вход, профиль автора, ваши моды, отзывы и настройки аккаунта.")
            }
        }
        picked?.let{entry->AlertDialog(onDismissRequest={picked=null},containerColor=White,title={Text(entry.title,color=Ink)},text={Column(verticalArrangement=Arrangement.spacedBy(7.dp)){Text("${entry.edition} • ${entry.version} • ${entry.loader}",color=Green,fontWeight=FontWeight.Bold);Text("Автор: ${entry.author}",color=Gray);Text(entry.summary,color=Ink);Text("Демо-карточка: сервер публикаций и реальные файлы ещё подключаются.",color=DeepGreen,fontSize=12.sp)}},confirmButton={TextButton(onClick={picked=null}){Text("Закрыть",color=Green)}})}
    }
}

@Composable private fun Info(title:String,body:String){
    Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text(title,fontSize=24.sp,fontWeight=FontWeight.Bold,color=Ink)
        Text(body,color=Gray,fontSize=15.sp)
        Surface(color=White,shape=RoundedCornerShape(16.dp)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Schedule,null,tint=Green);Spacer(Modifier.width(10.dp));Text("Функция будет активна после подключения серверной части.",color=DeepGreen,fontSize=12.sp)}}
    }
}
