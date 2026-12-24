package com.hellymods.app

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green=Color(0xFF20B66A)
private val Deep=Color(0xFF087A45)
private val Ink=Color(0xFF17251D)
private val Muted=Color(0xFF718078)
private val Bg=Color(0xFFF5F8F6)
private val Mint=Color(0xFFEAF8F0)
data class ModItem(val name:String,val edition:String,val loader:String,val version:String,val author:String,val description:String,val downloads:String,val rating:String,val color:Color)
private val mods=listOf(
 ModItem("Freecam","Java","Fabric","1.21.4","emaeYT","Свободная камера для исследования мира и создания скриншотов.","12.4k","4.9",Color(0xFFDDF6E7)),
 ModItem("Better Animations","Java","Fabric","1.21.x","BlockSmith","Более выразительные анимации существ и персонажей.","8.2k","4.8",Color(0xFFE1F1FF)),
 ModItem("Clean UI Pack","Bedrock","Resource Pack","1.21","PixelFox","Чистый и удобный интерфейс для Bedrock Edition.","6.7k","4.7",Color(0xFFF0E8FF)),
 ModItem("Adventure Tools","Java","Forge","1.20.1","CraftDev","Новые инструменты и возможности для приключений.","4.1k","4.6",Color(0xFFFFF0D9)),
 ModItem("Utility Add-on","Bedrock","Add-on","1.21+","RedstoneLab","Полезные игровые дополнения для Bedrock.","3.8k","4.5",Color(0xFFE4F2FF)),
 ModItem("Soft Pixels","Java","Resource Pack","1.21.x","emaeYT","Мягкий стиль текстур с атмосферой Minecraft.","2.9k","4.9",Color(0xFFE2F6E9))
)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{HellyModsApp()}}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun HellyModsApp(){
 var tab by remember{mutableStateOf(0)}
 var filter by remember{mutableStateOf("Все")}
 var query by remember{mutableStateOf("")}
 var selected by remember{mutableStateOf<ModItem?>(null)}
 MaterialTheme(colorScheme=lightColorScheme(primary=Green,secondary=Deep,background=Bg,surface=Color.White,onSurface=Ink)){
  Scaffold(containerColor=Bg,topBar={
   Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal=18.dp,vertical=13.dp)){
    Row(verticalAlignment=Alignment.CenterVertically){Text("Helly",fontSize=25.sp,fontWeight=FontWeight.Black,color=Ink);Text("Mods",fontSize=25.sp,fontWeight=FontWeight.Black,color=Green);Spacer(Modifier.weight(1f));Surface(color=Mint,shape=CircleShape){Text("COMMUNITY",Modifier.padding(horizontal=11.dp,vertical=7.dp),fontSize=10.sp,fontWeight=FontWeight.Bold,color=Deep)}}
    Text("Твой Minecraft. Твои возможности.",fontSize=12.sp,color=Muted)
   }
  },bottomBar={
   NavigationBar(containerColor=Color.White){
    val labels=listOf("Главная","Каталог","Загрузить","Профиль")
    val icons=listOf(Icons.Default.Home,Icons.Default.Explore,Icons.Default.CloudUpload,Icons.Default.Person)
    labels.forEachIndexed{i,label->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(icons[i],null)},label={Text(label)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Green,indicatorColor=Mint,selectedTextColor=Deep,unselectedTextColor=Muted))}
   }
  }){padding->
   when(tab){
    0->HomeScreen(padding,{tab=1},{selected=it})
    1->CatalogScreen(padding,filter,{filter=it},query,{query=it},{selected=it})
    2->InfoScreen(padding,"Стать автором","Публикуй свои моды и дополнения для Java и Bedrock. В полноценной версии здесь будут вход, загрузка файлов, скриншоты, описание, выбор версии и отправка на модерацию.","Публикации будут доступны после подключения аккаунтов и сервера.")
    else->InfoScreen(padding,"Профиль автора","Твой профиль, аватар, описание, опубликованные проекты, отзывы, оценки и подписчики.","Авторизация и профиль требуют серверной части.")
   }
  }
  selected?.let{m->AlertDialog(onDismissRequest={selected=null},containerColor=Color.White,title={Text(m.name,fontWeight=FontWeight.Bold,color=Ink)},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("${m.edition} • ${m.loader} • Minecraft ${m.version}",color=Deep,fontWeight=FontWeight.Bold);Text("Автор: ${m.author} · ★ ${m.rating}",color=Muted);Text(m.description,color=Ink);Text("Демо-страница. Реальные файлы, версии загрузок и комментарии появятся после подключения backend.",fontSize=12.sp,color=Muted)}},confirmButton={TextButton(onClick={selected=null}){Text("Закрыть",color=Green)}})}
 }
}
@Composable private fun HomeScreen(padding:PaddingValues,onBrowse:()->Unit,onSelect:(ModItem)->Unit){
 LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
  item{Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Deep,Green,Color(0xFF73D99C))),RoundedCornerShape(24.dp)).padding(20.dp)){Column(verticalArrangement=Arrangement.spacedBy(10.dp)){Text("МОДЫ • АДДОНЫ • РЕСУРСПАКИ",fontSize=10.sp,color=Color.White.copy(alpha=.85f),fontWeight=FontWeight.Bold);Text("Твой Minecraft.\nТвои возможности.",fontSize=29.sp,lineHeight=32.sp,fontWeight=FontWeight.Black,color=Color.White);Text("Открывай дополнения для Java и Bedrock и находи авторов.",fontSize=13.sp,color=Color.White.copy(alpha=.9f));Button(onClick=onBrowse,colors=ButtonDefaults.buttonColors(containerColor=Color.White,contentColor=Deep),shape=RoundedCornerShape(12.dp)){Text("Открыть каталог →",fontWeight=FontWeight.Bold)}}}}
  item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){StatCard("Java + Bedrock","две версии",Modifier.weight(1f));StatCard("Сообщество","авторы и игроки",Modifier.weight(1f));StatCard("Модерация","проверка работ",Modifier.weight(1f))}}
  item{SectionTitle("Популярное сейчас","Все моды",onBrowse)}
  items(mods.take(3)){ModCard(it,onSelect)}
  item{SectionTitle("Недавно добавлено","Открыть каталог",onBrowse)}
  items(mods.drop(3)){ModCard(it,onSelect)}
 }
}
@Composable private fun CatalogScreen(padding:PaddingValues,filter:String,onFilter:(String)->Unit,query:String,onQuery:(String)->Unit,onSelect:(ModItem)->Unit){
 val shown=mods.filter{(filter=="Все"||it.edition==filter||it.loader==filter)&&(query.isBlank()||it.name.contains(query,true)||it.author.contains(query,true))}
 Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp)){
  Text("Каталог дополнений",fontSize=24.sp,fontWeight=FontWeight.Black,color=Ink,modifier=Modifier.padding(top=16.dp,bottom=12.dp))
  OutlinedTextField(value=query,onValueChange=onQuery,modifier=Modifier.fillMaxWidth(),placeholder={Text("Поиск модов и авторов...")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true,shape=RoundedCornerShape(15.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Green,unfocusedBorderColor=Color(0xFFDCE8DF),focusedContainerColor=Color.White,unfocusedContainerColor=Color.White))
  Row(horizontalArrangement=Arrangement.spacedBy(7.dp),modifier=Modifier.padding(vertical=12.dp)){listOf("Все","Java","Bedrock","Fabric","Forge").forEach{FilterChip(selected=filter==it,onClick={onFilter(it)},label={Text(it)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Mint,selectedLabelColor=Deep))}}
  LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=20.dp)){items(shown){ModCard(it,onSelect)};if(shown.isEmpty())item{Text("Ничего не найдено. Попробуй изменить запрос.",color=Muted,modifier=Modifier.padding(20.dp))}}
 }
}
@Composable private fun ModCard(m:ModItem,onClick:(ModItem)->Unit){
 Card(Modifier.fillMaxWidth().clickable{onClick(m)},shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(1.dp)){
  Column{
   Box(Modifier.fillMaxWidth().height(75.dp).background(Brush.linearGradient(listOf(m.color,m.color.copy(alpha=.65f)))).padding(14.dp),contentAlignment=Alignment.CenterStart){Row(verticalAlignment=Alignment.CenterVertically){Surface(color=Color.White.copy(alpha=.8f),shape=RoundedCornerShape(12.dp)){Text("✦",Modifier.padding(horizontal=13.dp,vertical=7.dp),fontSize=23.sp,color=Deep)};Spacer(Modifier.width(10.dp));Column{Text(m.name,fontWeight=FontWeight.Bold,fontSize=17.sp,color=Ink);Text("${m.edition} · ${m.loader}",fontSize=11.sp,color=Deep)};Spacer(Modifier.weight(1f));Text("★ ${m.rating}",fontWeight=FontWeight.Bold,color=Color(0xFFB77A08),fontSize=12.sp)}}
   Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(m.description,fontSize=12.sp,color=Muted);Spacer(Modifier.height(8.dp));Text("${m.author} · Minecraft ${m.version}",fontSize=11.sp,color=Muted)};Column(horizontalAlignment=Alignment.End){Text("↓ ${m.downloads}",fontWeight=FontWeight.Bold,color=Deep,fontSize=12.sp);Text("Подробнее →",fontSize=11.sp,color=Green)}}
  }
 }
}
@Composable private fun StatCard(title:String,subtitle:String,modifier:Modifier=Modifier){Surface(modifier,color=Color.White,shape=RoundedCornerShape(13.dp),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFE6ECE8))){Column(Modifier.padding(9.dp)){Text(title,fontSize=11.sp,fontWeight=FontWeight.Bold,color=Deep);Text(subtitle,fontSize=9.sp,color=Muted)}}}
@Composable private fun SectionTitle(title:String,action:String,onClick:()->Unit){Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(title,fontSize=19.sp,fontWeight=FontWeight.Bold,color=Ink,modifier=Modifier.weight(1f));Text(action,fontSize=11.sp,color=Green,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{onClick()})}}
@Composable private fun InfoScreen(padding:PaddingValues,title:String,body:String,note:String){Column(Modifier.fillMaxSize().padding(padding).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Text(title,fontSize=26.sp,fontWeight=FontWeight.Black,color=Ink);Text(body,fontSize=15.sp,color=Muted);Surface(color=Color.White,shape=RoundedCornerShape(16.dp)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Info,null,tint=Green);Spacer(Modifier.width(10.dp));Text(note,fontSize=12.sp,color=Deep)}}}}
