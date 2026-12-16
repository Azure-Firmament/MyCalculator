package com.example.mycalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

private val Blue = Color(0xff4a86e8)
private val DarkBg = Color(0xff0f1216)
private val DarkPanel = Color(0xff181b20)
private val DarkKey = Color(0xff2e3237)
private val DarkLine = Color(0xff2a2e34)
private val Op = Color(0xff2d4265)
private val Ac = Color(0xff7b2f39)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { installSplashScreen(); super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { MyCalculatorApp() } }
}

@Composable fun MyCalculatorApp() {
 var dark by remember { mutableStateOf(true) }; var accent by remember { mutableStateOf(Blue) }
 val colors = if (dark) darkColorScheme(primary=accent, onPrimary=Color.White, background=DarkBg, onBackground=Color(0xffe4e7ec), surface=DarkPanel, onSurface=Color(0xffe4e7ec), surfaceVariant=DarkKey, onSurfaceVariant=Color(0xff9aa0a8), outlineVariant=DarkLine, primaryContainer=Op, onPrimaryContainer=Color(0xffd7e4fa), errorContainer=Ac, onErrorContainer=Color(0xffffdfe2)) else lightColorScheme(primary=accent, onPrimary=Color.White, background=Color(0xfff6f6f6), onBackground=Color(0xff1b1b1b), surface=Color.White, onSurface=Color(0xff1b1b1b), surfaceVariant=Color.White, onSurfaceVariant=Color(0xff6b6b6b), outlineVariant=Color(0xffdcdcdc))
 MaterialTheme(colorScheme=colors) { CalculatorShell(onTheme={accent=it}, onDark={dark=!dark}) }
}

@Composable fun CalculatorShell(onTheme:(Color)->Unit, onDark:()->Unit) {
 var screen by remember { mutableStateOf("calc") }; var drawer by remember { mutableStateOf(false) }
 Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
  Column(Modifier.fillMaxSize().widthIn(max=520.dp).align(Alignment.Center)) {
   Header(screen, {drawer=true}, onReset={})
   when(screen){"calc"->CalcScreen();"age"->AgeScreen();"vat"->VatScreen();else->CurrencyScreen()}
  }
  if(drawer) Drawer(screen,{screen=it;drawer=false},{drawer=false},onTheme,onDark)
 }
}

@Composable fun Header(screen:String,onMenu:()->Unit,onReset:()->Unit){ Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal=20.dp),verticalAlignment=Alignment.CenterVertically){ IconButton(onClick=onMenu){Icon(Icons.Default.Menu,"Menu",tint=MaterialTheme.colorScheme.onSurface)}; Text(if(screen=="calc")"" else screen.replaceFirstChar{it.uppercase()},Modifier.weight(1f).padding(start=14.dp),fontSize=20.sp,fontWeight=FontWeight.Medium,color=MaterialTheme.colorScheme.onSurface); if(screen=="calc"){IconButton(onClick={}){Icon(Icons.Default.History,"History",tint=MaterialTheme.colorScheme.onSurface)};IconButton(onClick={}){Icon(Icons.Default.Delete,"Clear history",tint=MaterialTheme.colorScheme.onSurface)}} else if(screen=="vat") IconButton(onClick=onReset){Icon(Icons.Default.Refresh,"Reset",tint=MaterialTheme.colorScheme.onSurface)} else if(screen=="currency") IconButton(onClick={}){Icon(Icons.Default.Edit,"Edit list",tint=MaterialTheme.colorScheme.onSurface)} } }

@Composable
fun Drawer(screen:String, select:(String)->Unit, close:()->Unit, onTheme:(Color)->Unit, onDark:()->Unit) {
 Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.5f))) {
  Surface(Modifier.fillMaxHeight().fillMaxWidth(.67f).widthIn(max=340.dp), shape=RoundedCornerShape(topEnd=28.dp,bottomEnd=28.dp), color=MaterialTheme.colorScheme.surface) {
   Column {
    Row(Modifier.height(64.dp).fillMaxWidth().padding(start=20.dp,end=10.dp), verticalAlignment=Alignment.CenterVertically) {
     Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primary), contentAlignment=Alignment.Center) { Text("+", color=Color.White, fontSize=24.sp) }
     Text("MyCalculator", Modifier.padding(start=12.dp), fontSize=19.sp, fontWeight=FontWeight.Medium)
     androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
     IconButton(onClick=close) { Icon(Icons.Default.ArrowBack, "Close") }
    }
    Text("", Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.outlineVariant))
    Column(Modifier.background(MaterialTheme.colorScheme.background).padding(vertical=8.dp)) {
     listOf("age" to "Age", "calc" to "Calculator", "vat" to "VAT", "currency" to "Currency").forEach { pair ->
      val id=pair.first; val label=pair.second
      Row(Modifier.fillMaxWidth().height(46.dp).background(if(id==screen) MaterialTheme.colorScheme.primary.copy(.24f) else Color.Transparent).clickable { select(id) }.padding(horizontal=20.dp), verticalAlignment=Alignment.CenterVertically) {
       Icon(if(id=="age") Icons.Default.DateRange else if(id=="currency") Icons.Default.AttachMoney else Icons.Default.Calculate, label, tint=MaterialTheme.colorScheme.primary)
       Text(label, Modifier.padding(start=18.dp), fontSize=17.sp, fontWeight=FontWeight.Medium)
      }
     }
    }
    Text("", Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.outlineVariant))
    Text("Theme colour", Modifier.padding(start=20.dp,top=18.dp), fontSize=14.sp, color=MaterialTheme.colorScheme.onSurfaceVariant)
    Row(Modifier.padding(18.dp), horizontalArrangement=Arrangement.spacedBy(12.dp)) {
     listOf(Blue,Color(0xfff28fb0),Color(0xff6fbf5f),Color(0xff3fb8a8),Color(0xff9b7de8),Color(0xfff0954a)).forEach { c -> Box(Modifier.size(36.dp).clip(CircleShape).background(c).clickable { onTheme(c) }) }
    }
    Text("System theme", Modifier.padding(horizontal=20.dp), fontSize=14.sp, color=MaterialTheme.colorScheme.onSurfaceVariant)
    TextButton(onClick=onDark, modifier=Modifier.padding(12.dp)) { Text("Toggle light / dark") }
   }
  }
 }
}

@Composable fun Key(label:String,modifier:Modifier=Modifier,kind:String="normal",onClick:()->Unit){ val bg=when(kind){"op"->MaterialTheme.colorScheme.primaryContainer;"ac"->MaterialTheme.colorScheme.errorContainer;"eq"->MaterialTheme.colorScheme.primary;else->MaterialTheme.colorScheme.surfaceVariant}; val fg=when(kind){"op"->MaterialTheme.colorScheme.onPrimaryContainer;"ac"->MaterialTheme.colorScheme.onErrorContainer;"eq"->Color.White;else->MaterialTheme.colorScheme.onSurface}; Button(onClick=onClick,modifier=modifier.height(74.dp),shape=if(kind=="normal")CircleShape else RoundedCornerShape(50),colors=ButtonDefaults.buttonColors(containerColor=bg,contentColor=fg),contentPadding=PaddingValues(0.dp)){Text(label,fontSize=if(label.length>2)20.sp else 30.sp,color=fg,maxLines=1)} }

@Composable fun CalcScreen(){ var expr by remember{mutableStateOf("")};var result by remember{mutableStateOf("")};var sci by remember{mutableStateOf(false)};var history by remember{mutableStateOf(listOf<Pair<String,String>>())}; var degrees by remember{mutableStateOf(true)};var inverse by remember{mutableStateOf(false)}
 fun preview(){ result = runCatching{fmt(eval(expr,degrees))}.getOrDefault("") }
 fun press(k:String){when(k){
  "AC"->{expr="";result=""}
  "⌫"->{val f=listOf("sin⁻¹(","cos⁻¹(","tan⁻¹(","sin(","cos(","tan(","log(","ln(","√(").firstOrNull{expr.endsWith(it)};expr=expr.dropLast(f?.length?:1);preview()}
  "="->if(expr.isNotEmpty()){runCatching{eval(expr,degrees)}.onSuccess{r->result=fmt(r);history=history+(expr to result);expr=java.math.BigDecimal.valueOf(r).stripTrailingZeros().toPlainString()}.onFailure{result="Invalid expression"}}
  "Deg","Rad"->{degrees=!degrees;preview()}
  "Inv"->inverse=!inverse
  "( )"->{expr+=if(expr.count{it=='('}>expr.count{it==')'}&&!expr.endsWith("("))")" else "(";preview()}
  else->{expr+=k;preview()}
 }}; Column(Modifier.fillMaxSize().padding(start=0.dp, top=0.dp, end=0.dp, bottom=10.dp)){Column(Modifier.weight(1f).fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.Bottom){Text(expr.replace("-","−"),fontSize=44.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=1);Text(result,fontSize=28.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.height(36.dp))};Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),horizontalArrangement=Arrangement.Start){IconButton(onClick={sci=!sci}){Icon(if(sci)Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,"Scientific functions",tint=MaterialTheme.colorScheme.onSurfaceVariant)}};if(sci){val sk=listOf("√(" to "op","π" to "op","^" to "op","!" to "op",(if(degrees)"Deg" else "Rad") to "op",(if(inverse)"sin⁻¹(" else "sin(") to "op",(if(inverse)"cos⁻¹(" else "cos(") to "op",(if(inverse)"tan⁻¹(" else "tan(") to "op","Inv" to "op","e" to "op","ln(" to "op","log(" to "op");LazyVerticalGridCompat(sk){Key(it.first,modifier=Modifier.height(48.dp),kind=it.second){press(it.first)}}};val keys=listOf("AC" to "ac","( )" to "op","%" to "op","÷" to "op","7" to "normal","8" to "normal","9" to "normal","×" to "op","4" to "normal","5" to "normal","6" to "normal","−" to "op","1" to "normal","2" to "normal","3" to "normal","+" to "op","0" to "normal","." to "normal","⌫" to "normal","=" to "eq");LazyVerticalGridCompat(keys){Key(it.first,kind=it.second){press(it.first)}}} }

@Composable fun LazyVerticalGridCompat(items:List<Pair<String,String>>,content:@Composable (Pair<String,String>)->Unit){Column{items.chunked(4).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){for (item in row) { Box(Modifier.weight(1f), propagateMinConstraints=true) { content(item) } }; repeat(4-row.size) { Text("",Modifier.weight(1f)) }}}}}

fun fmt(x:Double)=if(abs(x)>=1e15||abs(x)<1e-9&&x!=0.0)"%.8e".format(Locale.US,x).replace("0+e".toRegex(),"e") else DecimalFormat("#,##0.##########").format(x)
fun eval(s: String, degrees: Boolean = true): Double {
 val c = s.replace('×','*').replace('÷','/').replace('−','-').replace(" ","")
 var i = 0
 fun eat(x: String): Boolean = c.startsWith(x, i).also { if (it) i += x.length }
 fun rad(v: Double) = if (degrees) Math.toRadians(v) else v
 fun ang(v: Double) = if (degrees) Math.toDegrees(v) else v
 fun fact(v: Double): Double { require(v >= 0 && v <= 170 && v == floor(v)); var r = 1.0; for (n in 2..v.toInt()) r *= n; return r }
 fun expr(): Double {
  fun unary(): Double {
   if (eat("-")) return -unary()
   fun group(): Double { val v = expr(); if (!eat(")") && i < c.length) throw IllegalArgumentException(); return v }
   var v = when {
    eat("(") -> group()
    eat("sin⁻¹(") -> ang(asin(group()))
    eat("cos⁻¹(") -> ang(acos(group()))
    eat("tan⁻¹(") -> ang(atan(group()))
    eat("sin(") -> sin(rad(group()))
    eat("cos(") -> cos(rad(group()))
    eat("tan(") -> tan(rad(group()))
    eat("ln(") -> ln(group())
    eat("log(") -> log10(group())
    eat("√(") -> sqrt(group())
    eat("π") -> PI
    eat("e") -> E
    else -> { val st = i; while (i < c.length && (c[i].isDigit() || c[i] == '.')) i++; c.substring(st, i).toDouble() }
   }
   while (true) { if (eat("!")) v = fact(v) else if (eat("%")) v /= 100 else break }
   if (eat("^")) v = v.pow(unary())
   return v
  }
  fun term(): Double {
   var v = unary()
   while (i < c.length) {
    if (eat("*")) v *= unary() else if (eat("/")) v /= unary()
    else if (c[i] !in "+-)") v *= unary() else break
   }
   return v
  }
  var v = term()
  while (true) { if (eat("+")) v += term() else if (eat("-")) v -= term() else break }
  return v
 }
 val v = expr()
 require(i == c.length && v.isFinite())
 return if (abs(v) < 1e-12) 0.0 else v
}

@Composable fun AgeScreen(){var dob by remember{mutableStateOf("")};Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)){OutlinedButton(onClick={dob="Thu, Nov 26, 1992"},modifier=Modifier.fillMaxWidth()){Text("Date of Birth     ${if(dob.isEmpty())"Select date" else dob}")};OutlinedButton(onClick={},modifier=Modifier.fillMaxWidth().padding(top=0.dp)){Text("Base date          ${SimpleDateFormat("EEE, MMM d, yyyy",Locale.US).format(Date())}")};Card(Modifier.padding(top=11.dp),shape=RoundedCornerShape(26.dp)){Column(Modifier.padding(26.dp)){if(dob.isEmpty())Text("Select a date of birth to see the age.",color=MaterialTheme.colorScheme.onSurfaceVariant) else listOf("Age" to "33 years\n(33 years 0 months 20 days)","Days" to "12,063 days","Months" to "396 months","Birthday" to "Thu, Nov 26, 2026 (D-345)").forEach{Row(Modifier.padding(vertical=5.dp)){Text(it.first,Modifier.width(90.dp),color=MaterialTheme.colorScheme.primary);Text(it.second,color=MaterialTheme.colorScheme.onSurfaceVariant)}}}};Button(onClick={},modifier=Modifier.align(Alignment.CenterHorizontally).padding(top=22.dp),shape=RoundedCornerShape(50)){Text("Save")}}}

@Composable fun VatScreen(){var rate by remember{mutableStateOf("18")};var amount by remember{mutableStateOf("")};Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)){listOf("Tax Rate" to rate,"Amount" to amount,"VAT" to "","Total" to "").forEach{Row(Modifier.padding(bottom=13.dp),verticalAlignment=Alignment.CenterVertically){Text(it.first,Modifier.width(76.dp));OutlinedButton(onClick={},modifier=Modifier.weight(1f),contentPadding=PaddingValues(horizontal=17.dp)){Text(if(it.second.isEmpty())"0" else it.second,Modifier.fillMaxWidth(),textAlign=TextAlign.End)}}};Text("",Modifier.weight(1f));Surface(shape=RoundedCornerShape(topStart=28.dp,topEnd=28.dp),color=MaterialTheme.colorScheme.surface){Column(Modifier.padding(10.dp)){Text("—",Modifier.fillMaxWidth(),textAlign=TextAlign.Center);LazyVerticalGridCompat(listOf("7","8","9","⌫","4","5","6","C","1","2","3","→","","0",".","✓").map{it to if(it in listOf("⌫","C","→"))"op" else if(it=="✓")"eq" else "normal"}){Key(it.first,kind=it.second){if(it.first.all{c->c.isDigit()||c=='.'})amount+=it.first}}}}}}

@Composable fun CurrencyScreen(){var amount by remember{mutableStateOf("1")};val rates=mapOf("INR" to (119.6 to "Indian Rupee"),"GBP" to (1.0 to "British Pound Sterling"),"USD" to (1.291 to "United States Dollar"),"EUR" to (1.197 to "Euro"));Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)){Column(Modifier.padding(14.dp,14.dp,16.dp,84.dp)){for((code,data) in rates){Card(Modifier.fillMaxWidth().padding(bottom=10.dp).clickable{amount=amount},shape=RoundedCornerShape(26.dp)){Row(Modifier.padding(8.dp,12.dp),verticalAlignment=Alignment.CenterVertically){Text(code,fontSize=18.sp,fontWeight=FontWeight.Medium);Column(Modifier.weight(1f),horizontalAlignment=Alignment.End){Text(if(code=="GBP")amount else fmt(amount.toDouble()*data.first),fontSize=22.sp,color=MaterialTheme.colorScheme.primary);Text(data.second,fontSize=14.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}}}};Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){Icon(Icons.Default.Refresh,"Refresh rates",tint=MaterialTheme.colorScheme.onSurfaceVariant);Text("Dec 14, 2026",color=MaterialTheme.colorScheme.onSurfaceVariant)}};FloatingActionButton(onClick={},modifier=Modifier.align(Alignment.End).padding(16.dp),containerColor=MaterialTheme.colorScheme.primaryContainer){Icon(Icons.Default.Add,"Add currency")}}}
