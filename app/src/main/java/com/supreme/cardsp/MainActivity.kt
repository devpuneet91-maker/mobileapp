package com.supreme.cardsp

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.supreme.cardsp.audio.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary=Color(0xFFFF8A00), background=Color(0xFF090C11), surface=Color(0xFF141922))) { DspApp() } }
    }
}

@Composable fun DspApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember { DspStore(context) }
    var state by remember { mutableStateOf(store.load()) }
    val notify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    fun apply(s:DspState) {
        state=s; store.save(s)
        val i=Intent(context, AudioFxService::class.java).setAction(AudioFxService.ACTION_APPLY)
        if(s.enabled) ContextCompat.startForegroundService(context,i) else context.stopService(i)
    }
    LaunchedEffect(Unit) { if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) notify.launch(Manifest.permission.POST_NOTIFICATIONS) }

    Scaffold(containerColor=Color(0xFF090C11)) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
            Text("CAR DSP", fontSize=29.sp, fontWeight=FontWeight.Black, color=Color.White)
            Text("Non-root audio amplifier & sound processor", color=Color(0xFF9DA7B5))
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF141922)), shape=RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(20.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column { Text(if(state.enabled) "DSP ACTIVE" else "DSP OFF", color=if(state.enabled) Color(0xFF77E68A) else Color.Gray, fontWeight=FontWeight.Bold); Text("YouTube / Spotify compatibility varies by phone", color=Color(0xFF9DA7B5), fontSize=12.sp) }
                    Switch(state.enabled, { apply(state.copy(enabled=it)) })
                }
            }
            Section("Car audio presets") {
                Presets.values.keys.chunked(2).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) { row.forEach { name -> FilterChip(state.preset==name,{ val eq=Presets.values[name]!!; apply(state.copy(preset=name,eq=eq)) },{Text(name)},Modifier.weight(1f)) }; if(row.size==1) Spacer(Modifier.weight(1f)) } }
            }
            Section("10-band equalizer") {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                    state.eq.forEachIndexed { index, value -> Column(horizontalAlignment=Alignment.CenterHorizontally, modifier=Modifier.width(48.dp)) { Text("${value.toInt()}",fontSize=11.sp,color=Color(0xFFFFA640)); Slider(value,{ v -> val list=state.eq.toMutableList(); list[index]=v; apply(state.copy(eq=list,preset="Custom")) }, valueRange=-12f..12f, modifier=Modifier.height(170.dp).width(48.dp)); Text(Presets.frequencies[index],fontSize=11.sp,color=Color.White) } }
                }
            }
            Section("Sound enhancement") {
                Control("Bass boost",state.bass,0f..100f,"${state.bass.toInt()}%") { apply(state.copy(bass=it)) }
                Control("Virtualizer",state.virtualizer,0f..100f,"${state.virtualizer.toInt()}%") { apply(state.copy(virtualizer=it)) }
                Control("Output gain",state.gain,0f..15f,"+${"%.1f".format(state.gain)} dB") { apply(state.copy(gain=it)) }
                Toggle("Compressor",state.compressor){apply(state.copy(compressor=it))}
                Toggle("Limiter",state.limiter){apply(state.copy(limiter=it))}
            }
            Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF211B12))) { Text("Important: Android does not guarantee global audio effects for non-root apps. This MVP uses audio session 0, so support depends on the phone manufacturer and the playback app.", Modifier.padding(16.dp), color=Color(0xFFFFC778), fontSize=13.sp) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable fun Section(title:String, content:@Composable ColumnScope.()->Unit) { Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF141922)),shape=RoundedCornerShape(18.dp)){ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)){Text(title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp);content()} } }
@Composable fun Control(name:String,value:Float,range:ClosedFloatingPointRange<Float>,label:String,on:(Float)->Unit){Column{Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween){Text(name,color=Color.White);Text(label,color=Color(0xFFFFA640))};Slider(value,on,valueRange=range)}}
@Composable fun Toggle(name:String,on:Boolean,change:(Boolean)->Unit){Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween,Alignment.CenterVertically){Text(name,color=Color.White);Switch(on,change)}}
