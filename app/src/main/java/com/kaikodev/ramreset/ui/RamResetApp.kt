package com.kaikodev.ramreset.ui
import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kaikodev.ramreset.data.*
import com.kaikodev.ramreset.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private enum class Page(val label:String,val icon:androidx.compose.ui.graphics.vector.ImageVector){
 HOME("Início",Icons.Default.Home), MEMORY("Memória",Icons.Default.Memory), RESET("Reset",Icons.Default.AutoFixHigh),
 DEVICE("Sistema",Icons.Default.SettingsSuggest), HISTORY("Histórico",Icons.Default.History)
}
@Composable fun RamResetApp(viewModel:RamViewModel){
 val context=LocalContext.current
 val s by viewModel.snapshot.collectAsStateWithLifecycle()
 val history by viewModel.history.collectAsStateWithLifecycle()
 val report by viewModel.result.collectAsStateWithLifecycle()
 val busy by viewModel.busy.collectAsStateWithLifecycle()
 val gameMode by viewModel.gameProfile.collectAsStateWithLifecycle()
 val message by viewModel.message.collectAsStateWithLifecycle()
 var page by remember{mutableStateOf(Page.HOME)}
 var settings by remember{mutableStateOf(false)}
 var resumed by remember{mutableStateOf(true)}
 val owner=LocalLifecycleOwner.current
 DisposableEffect(owner){val observer=LifecycleEventObserver{_,e->resumed=e==Lifecycle.Event.ON_RESUME};owner.lifecycle.addObserver(observer);onDispose{owner.lifecycle.removeObserver(observer)}}
 LaunchedEffect(page,resumed,gameMode){if(resumed&&(page==Page.HOME||page==Page.MEMORY)){while(true){viewModel.refresh();kotlinx.coroutines.delay(if(gameMode)15000 else 5000)}}}
 Scaffold(containerColor=Paper,bottomBar={NavigationBar(containerColor=CardWhite,tonalElevation=0.dp){
  Page.entries.forEach{p->NavigationBarItem(selected=page==p&&!settings,onClick={page=p;settings=false},icon={Icon(p.icon,null)},label={Text(p.label,fontSize=10.sp)},
   colors=NavigationBarItemDefaults.colors(selectedIconColor=Forest,selectedTextColor=Forest,indicatorColor=Sage,unselectedIconColor=Muted,unselectedTextColor=Muted))}
 }}){padding->
  LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
   item{Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
     Column{Text("KAIKODEV",color=Forest,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
      Text(if(settings)"Preferências" else when(page){Page.HOME->"Visão geral";Page.MEMORY->"Memória";Page.RESET->"Otimização";Page.DEVICE->"Dispositivo";Page.HISTORY->"Histórico"},color=Ink,fontSize=27.sp,fontWeight=FontWeight.Bold)}
     Surface(shape=CircleShape,color=Sage){IconButton(onClick={settings=!settings}){Icon(if(settings)Icons.Default.Close else Icons.Default.Tune,null,tint=Forest)}}
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
     repeat(5){index->Surface(Modifier.weight(if(index==0)2f else 1f).height(4.dp),shape=CircleShape,color=if(index%2==0)Forest else NavyStripe){}}
    }
   }}
   if(settings){
    item{InfoCard("Seus diagnósticos são processados localmente. Nenhuma métrica é enviada para servidores.")}
    item{ActionCard("Configurações deste aplicativo","Permissões, notificações e armazenamento.","Abrir"){openAppSettings(context)}}
    item{ActionCard("Configurações do Android","Controles gerais do dispositivo.","Abrir"){context.startActivity(Intent(Settings.ACTION_SETTINGS))}}
    item{InfoCard("Versão 2.0.0 • Android 8.0 ou superior • KAIKODEV")}
   }else when(page){
    Page.HOME->{
     item{HeroCard(s)}
     item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Disponível",bytes(s.availableRam),Modifier.weight(1f));Metric("RAM total",bytes(s.totalRam),Modifier.weight(1f))}}
     item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Armazenamento livre",bytes(s.storageAvailable),Modifier.weight(1f));Metric("Cache deste app",bytes(s.cacheBytes),Modifier.weight(1f))}}
     item{Heading("Estado do dispositivo","Leituras atuais fornecidas pelo Android")}
     item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Bateria",s.batteryPercent?.toString()?.plus("%")?:"—",Modifier.weight(1f));Metric("Temperatura",s.batteryTemperatureC?.let{String.format(Locale.getDefault(),"%.1f °C",it)}?:"—",Modifier.weight(1f))}}
     item{Detail("Alimentação",s.batteryStatus,"Estado informado pelo controlador de bateria.")}
     item{ActionCard("Análise de memória","Veja pressão, swap e uso do processo.","Abrir monitor"){page=Page.MEMORY}}
     item{Text("Atualizado "+clock(s.timeMillis)+" • atualiza enquanto esta tela está aberta",color=Muted,fontSize=11.sp)}
    }
    Page.MEMORY->{
     item{HeroCard(s)}
     item{Heading("Detalhes de memória","Métricas reais e estimativas identificadas")}
     item{Detail("RAM estimada em uso",bytes(s.estimatedUsed),"Total menos memória disponível. Não equivale a RAM exclusivamente ocupada por aplicativos.")}
     item{Detail("Limite de pouca memória",bytes(s.threshold),"Limite informado pelo ActivityManager.")}
     item{Detail("PSS deste aplicativo",s.processPssKb?.let{number(it.toLong())+" KB"}?:"Indisponível","Memória proporcional do processo RAM RESET, não de outros apps.")}
     item{Detail("Heap Java do aplicativo",bytes(s.javaHeapUsed)+" / "+bytes(s.javaHeapMax),"Heap alocado e limite do processo.")}
     item{InfoCard("O Android utiliza RAM livre como cache. A classificação combina o sinal lowMemory, o limite do sistema e uma faixa estimada de utilização.")}
     item{Button(onClick=viewModel::refresh,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Forest)){Icon(Icons.Default.Refresh,null);Spacer(Modifier.width(8.dp));Text("Atualizar agora")}}
    }
    Page.RESET->{
     item{Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=CardWhite)){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
      Text("Manutenção transparente",fontSize=19.sp,fontWeight=FontWeight.Bold,color=Ink)
      Text("Mede a memória, limpa somente o cache privado deste aplicativo e mede novamente. Não encerra apps externos.",color=Muted,fontSize=12.sp,lineHeight=18.sp)
      Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.VerifiedUser,null,tint=Forest);Spacer(Modifier.width(8.dp));Text("Sem ROOT • sem ADB • sem processos de terceiros",color=Forest,fontSize=11.sp,fontWeight=FontWeight.SemiBold)}
     }}}
     item{Button(onClick=viewModel::smartReset,enabled=!busy,modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=Forest)){
      if(busy)CircularProgressIndicator(Modifier.size(18.dp),strokeWidth=2.dp,color=Color.White) else Icon(Icons.Default.AutoFixHigh,null)
      Spacer(Modifier.width(8.dp));Text(if(busy)"Analisando..." else "Executar otimização segura",fontWeight=FontWeight.SemiBold)
     }}
     report?.let{r->
      item{Heading("Relatório da operação","Comparação observada antes e depois")}
      item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Antes",bytes(r.before.availableRam),Modifier.weight(1f));Metric("Depois",bytes(r.after.availableRam),Modifier.weight(1f))}}
      item{Detail("Variação observada",signed(r.after.availableRam-r.before.availableRam),"Diferença entre duas leituras; não prova causalidade.")}
      item{Detail("Cache próprio contabilizado",bytes(r.deletedCacheBytes),"Tamanho estimado dos arquivos na pasta de cache antes da limpeza.")}
      item{InfoCard(r.actions.joinToString(" • "))}
      item{InfoCard("Limitações: "+r.limitations.joinToString(" • "),true)}
     }
     message?.let{notice->item{InfoCard(notice,true)}}
     item{InfoCard("Não força coleta de lixo, não mata processos alheios, não altera ZRAM, swap, CPU ou kernel.")}
    }
    Page.DEVICE->{
     item{Heading("Identificação do aparelho","Informações reais lidas do Android")}
     item{Detail("Fabricante e modelo",s.deviceManufacturer+" "+s.deviceModel,"Identificação reportada pelo sistema; alguns fabricantes personalizam esses dados.")}
     item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Android",s.androidVersion,Modifier.weight(1f));Metric("API",s.apiLevel.toString(),Modifier.weight(1f))}}
     item{Detail("Patch de segurança",s.securityPatch,"Data reportada pelo sistema. Não representa uma análise antivírus.")}
     item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Núcleos visíveis",s.cpuCores.toString(),Modifier.weight(1f));Metric("Arquitetura",s.cpuAbi,Modifier.weight(1f))}}
     item{Heading("Condição do aparelho","Bateria, temperatura e armazenamento")}
     item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Bateria",s.batteryPercent?.toString()?.plus("%")?:"—",Modifier.weight(1f));Metric("Temp. bateria",s.batteryTemperatureC?.let{String.format(Locale.getDefault(),"%.1f °C",it)}?:"—",Modifier.weight(1f))}}
     item{Detail("Estado de carga",s.batteryStatus,"Situação atual reportada pelo hardware.")}
     item{Detail("Condição reportada da bateria",s.batteryHealth,"Não substitui um diagnóstico técnico ou teste de capacidade.")}
     item{Detail("Tecnologia da bateria",s.batteryTechnology,"Informação fornecida pelo controlador, quando disponível.")}
     item{Detail("Estado térmico do Android",s.thermalLabel,"Status oficial disponível a partir do Android 10; pode variar por fabricante.")}
     item{Detail("Armazenamento disponível",bytes(s.storageAvailable),"Espaço livre no volume que contém os arquivos privados do app.")}
     item{Detail("Armazenamento total do volume",bytes(s.storageTotal),"Não é uma varredura de todos os volumes do aparelho.")}
     item{Heading("Swap e memória comprimida","Diagnóstico somente leitura")}
     item{Detail("Swap total",s.swapTotal?.let(::bytes)?:"Não acessível","Leitura de /proc/meminfo quando permitida. Não confirma ZRAM.")}
     item{Detail("Swap em uso",s.swapUsed?.let(::bytes)?:"Não acessível","O Android não oferece confirmação universal de ZRAM para apps comuns.")}
     item{InfoCard("O aplicativo não altera swap, ZRAM, frequência da CPU nem parâmetros do kernel.")}
     item{Heading("Modo de jogo","Perfil econômico do próprio RAM RESET")}
     item{Card(shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=CardWhite)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
      Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Perfil de baixo consumo",color=Ink,fontWeight=FontWeight.SemiBold);Text("Reduz a frequência de atualização do painel.",color=Muted,fontSize=11.sp)}
       Switch(checked=gameMode,onCheckedChange=viewModel::setGameProfile)}
      Text("Não promete aumento de FPS nem altera jogos externos. Não mantém serviço em segundo plano.",color=Muted,fontSize=11.sp)
     }}}
     item{Heading("Rede","Conexão ativa reportada pelo Android")}
     item{Detail("Tipo de conexão",s.networkType,if(s.networkMetered)"Rede marcada como tarifada pelo sistema." else "O estado tarifado pode depender da operadora e da configuração de rede.")}
     item{Heading("Ferramentas oficiais do Android","Ações que abrem as telas de manutenção do sistema")}
     item{ActionCard("Armazenamento do aparelho","Revise espaço ocupado e opções de limpeza do próprio Android.","Abrir"){runCatching{context.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))}.onFailure{context.startActivity(Intent(Settings.ACTION_SETTINGS))}}}
     item{ActionCard("Gerenciar todos os aplicativos","Abra detalhes de apps e veja os controles de armazenamento.","Abrir"){context.startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS))}}
     item{ActionCard("Bateria e economia de energia","Veja consumo e opções oficiais de economia.","Abrir"){runCatching{context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))}.onFailure{context.startActivity(Intent(Settings.ACTION_SETTINGS))}}}
     item{ActionCard("Wi-Fi e rede","Abra as configurações de conectividade.","Abrir"){context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))}}
     item{ActionCard("Tela e brilho","Ajuste brilho e opções visuais pelo Android.","Abrir"){context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))}}
     item{ActionCard("Informações do telefone","Acesse os dados e atualizações disponíveis do dispositivo.","Abrir"){runCatching{context.startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))}.onFailure{context.startActivity(Intent(Settings.ACTION_SETTINGS))}}}
     item{ActionCard("Configurações deste app","Dados, permissões e armazenamento do RAM RESET.","Abrir"){openAppSettings(context)}}
     item{Heading("Análise de aplicativos","Transparência sobre limites do Android")}
     item{InfoCard("O Android não disponibiliza o consumo de RAM de todos os apps para aplicativos comuns. O RAM RESET não inventa números nem solicita acesso amplo à lista de apps. Use as configurações do sistema para consultar cada aplicativo.")}
    }
    Page.HISTORY->{
     item{Heading("Atividade recente","Até 50 operações salvas neste aparelho")}
     if(history.isEmpty())item{InfoCard("Nenhuma operação registrada. Execute uma otimização segura para criar o primeiro relatório.")}
     items(history){entry->Card(shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=CardWhite)){Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
      Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(date(entry.time),color=Ink,fontWeight=FontWeight.SemiBold,fontSize=13.sp);Text(entry.pressure,color=Forest,fontSize=10.sp,fontWeight=FontWeight.Bold)}
      Text("RAM disponível: "+bytes(entry.availableBefore)+" → "+bytes(entry.availableAfter),color=Muted,fontSize=12.sp)
      Text("Cache próprio: "+bytes(entry.cacheDeleted),color=Muted,fontSize=12.sp)
     }}}
     if(history.isNotEmpty())item{OutlinedButton(onClick=viewModel::clearHistory,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.DeleteOutline,null);Spacer(Modifier.width(8.dp));Text("Apagar histórico local")}}
    }
   }
   item{Spacer(Modifier.height(5.dp));Text("RAM RESET ULTIMATE  •  KAIKODEV  •  v2.0.0",color=Muted,fontSize=10.sp)}
  }
 }
}

@Composable private fun HeroCard(s:SystemSnapshot){
 Card(shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=Forest)){
  Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
    Text("MEMÓRIA DO SISTEMA",color=Color.White.copy(alpha=.8f),fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
    Surface(shape=CircleShape,color=Color.White.copy(alpha=.14f)){Text(pressure(s.pressure),Modifier.padding(horizontal=10.dp,vertical=6.dp),color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold)}
   }
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(20.dp)){
    Box(Modifier.size(108.dp),contentAlignment=Alignment.Center){
     CircularProgressIndicator(progress={s.usedPercent/100f},modifier=Modifier.fillMaxSize(),strokeWidth=9.dp,color=Color(0xFFB8CDE8),trackColor=Color.White.copy(alpha=.18f),strokeCap=StrokeCap.Round)
     Column(horizontalAlignment=Alignment.CenterHorizontally){Text(s.usedPercent.toString()+"%",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold);Text("estimado",color=Color.White.copy(alpha=.75f),fontSize=10.sp)}
    }
    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){
     Text(bytes(s.availableRam),color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold)
     Text("disponíveis",color=Color.White.copy(alpha=.78f),fontSize=12.sp)
     Text("de "+bytes(s.totalRam)+" no total",color=Color.White.copy(alpha=.72f),fontSize=11.sp)
    }
   }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
    repeat(4){index->Surface(Modifier.weight(if(index==0)2f else 1f).height(3.dp),shape=CircleShape,color=Color.White.copy(alpha=if(index%2==0).32f else .14f)){}}
   }
   HorizontalDivider(color=Color.White.copy(alpha=.2f))
   Text(if(s.lowMemory)"O Android sinalizou pouca memória." else "Leitura atual fornecida pelo Android.",color=Color.White.copy(alpha=.85f),fontSize=11.sp)
  }
 }
}
@Composable private fun Metric(title:String,value:String,modifier:Modifier=Modifier){
 Card(modifier,shape=RoundedCornerShape(17.dp),colors=CardDefaults.cardColors(containerColor=CardWhite)){
  Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){Text(title.uppercase(),color=Muted,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=.7.sp);Text(value,color=Ink,fontSize=18.sp,fontWeight=FontWeight.Bold)}
 }
}
@Composable private fun Detail(title:String,value:String,description:String){
 Card(shape=RoundedCornerShape(17.dp),colors=CardDefaults.cardColors(containerColor=CardWhite)){Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
  Text(title,color=Muted,fontSize=11.sp,fontWeight=FontWeight.SemiBold);Text(value,color=Ink,fontSize=19.sp,fontWeight=FontWeight.Bold);Text(description,color=Muted,fontSize=11.sp,lineHeight=16.sp)
 }}
}
@Composable private fun Heading(title:String,subtitle:String){Column(verticalArrangement=Arrangement.spacedBy(3.dp)){Text(title,color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold);Text(subtitle,color=Muted,fontSize=11.sp)}}
@Composable private fun InfoCard(text:String,accent:Boolean=false){Card(shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=if(accent)Sage else CardWhite)){Text(text,Modifier.fillMaxWidth().padding(15.dp),color=if(accent)Forest else Muted,fontSize=12.sp,lineHeight=18.sp)}}
@Composable private fun ActionCard(title:String,description:String,action:String,onClick:()->Unit){
 Card(shape=RoundedCornerShape(17.dp),colors=CardDefaults.cardColors(containerColor=CardWhite),onClick=onClick){Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
  Surface(shape=RoundedCornerShape(12.dp),color=Sage){Icon(Icons.Default.ArrowForward,null,Modifier.padding(10.dp),tint=Forest)}
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){Text(title,color=Ink,fontWeight=FontWeight.SemiBold,fontSize=14.sp);Text(description,color=Muted,fontSize=11.sp,lineHeight=15.sp)}
  Text(action,color=Forest,fontSize=10.sp,fontWeight=FontWeight.Bold)
 }}
}
private fun openAppSettings(c:android.content.Context){c.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+c.packageName)))}
private fun bytes(n:Long):String{if(n<0)return "—";var v=n.toDouble();val u=listOf("B","KB","MB","GB","TB");var i=0;while(v>=1024&&i<u.lastIndex){v/=1024;i++};return String.format(Locale.getDefault(),"%.1f %s",v,u[i])}
private fun number(n:Long)=String.format(Locale.getDefault(),"%,d",n)
private fun signed(n:Long)=(if(n>=0)"+" else "−")+bytes(abs(n))
private fun pressure(p:Pressure)=when(p){Pressure.NORMAL->"NORMAL";Pressure.MODERATE->"ATENÇÃO";Pressure.HIGH->"ALTA";Pressure.CRITICAL->"CRÍTICA"}
private fun date(t:Long)=SimpleDateFormat("dd/MM/yyyy • HH:mm",Locale.getDefault()).format(Date(t))
private fun clock(t:Long)=SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(Date(t))
