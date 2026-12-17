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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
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

// Green palette matching Calculator.html data-pal="green"
private val Accent = Color(0xFF90D5C2)
private val OnAccent = Color(0xFF00382D)
private val DarkBg = Color(0xFF0D120D)
private val DarkPanel = Color(0xFF171D17)
private val DarkKey = Color(0xFF303830)
private val DarkLine = Color(0xFF2A332A)
private val DarkText = Color(0xFFD4E6D7)
private val DarkDim = Color(0xFF9EAA9F)
private val DarkOp = Color(0xFF2E4D35)
private val DarkOpText = Color(0xFFD4E6D7)
private val AcBg = Color(0xFF763038)
private val AcText = Color(0xFFFFDBDD)

private val LightAccent = Color(0xFF2E7D5B)
private val LightBg = Color(0xFFF2F7F1)
private val LightPanel = Color(0xFFFFFFFF)
private val LightKey = Color(0xFFFFFFFF)
private val LightLine = Color(0xFFD6E0D4)
private val LightText = Color(0xFF181F17)
private val LightDim = Color(0xFF5C6A59)
private val LightOp = Color(0xFFCFE8D3)
private val LightOpText = Color(0xFF1B3A24)
private val LightAcBg = Color(0xFFF4C7CC)
private val LightAcText = Color(0xFF6B1D27)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MyCalculatorApp() }
    }
}

@Composable
fun MyCalculatorApp() {
    var dark by remember { mutableStateOf(true) }
    val colors = if (dark) {
        darkColorScheme(
            primary = Accent,
            onPrimary = OnAccent,
            background = DarkBg,
            onBackground = DarkText,
            surface = DarkPanel,
            onSurface = DarkText,
            surfaceVariant = DarkKey,
            onSurfaceVariant = DarkDim,
            outlineVariant = DarkLine,
            primaryContainer = DarkOp,
            onPrimaryContainer = DarkOpText,
            errorContainer = AcBg,
            onErrorContainer = AcText
        )
    } else {
        lightColorScheme(
            primary = LightAccent,
            onPrimary = Color.White,
            background = LightBg,
            onBackground = LightText,
            surface = LightPanel,
            onSurface = LightText,
            surfaceVariant = LightKey,
            onSurfaceVariant = LightDim,
            outlineVariant = LightLine,
            primaryContainer = LightOp,
            onPrimaryContainer = LightOpText,
            errorContainer = LightAcBg,
            onErrorContainer = LightAcText
        )
    }
    MaterialTheme(colorScheme = colors) {
        CalculatorShell(onDark = { dark = !dark })
    }
}

@Composable
fun CalculatorShell(onDark: () -> Unit) {
    var screen by remember { mutableStateOf("calc") }
    var drawer by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var vatResetKey by remember { mutableIntStateOf(0) }
    var pendingResult by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        Column(
            Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
        ) {
            Header(
                screen = screen,
                showHistory = showHistory,
                historyEmpty = history.isEmpty(),
                onMenu = { drawer = true },
                onHistory = { showHistory = !showHistory },
                onClearHistory = { history = emptyList() },
                onVatReset = { vatResetKey++ }
            )
            when (screen) {
                "calc" -> {
                    if (showHistory) {
                        HistoryPanel(
                            history = history,
                            onSelectResult = { r ->
                                pendingResult = r.replace(",", "").replace("−", "-")
                                showHistory = false
                            }
                        )
                    } else {
                        CalcScreen(
                            history = history,
                            onHistoryUpdate = { history = it },
                            injectResult = pendingResult,
                            onInjectConsumed = { pendingResult = null }
                        )
                    }
                }
                "age" -> AgeScreen()
                "vat" -> key(vatResetKey) { VatScreen() }
            }
        }
        if (drawer) {
            Drawer(
                screen = screen,
                select = { screen = it; drawer = false; showHistory = false },
                close = { drawer = false },
                onDark = onDark
            )
        }
    }
}

@Composable
fun Header(
    screen: String,
    showHistory: Boolean,
    historyEmpty: Boolean,
    onMenu: () -> Unit,
    onHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onVatReset: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenu) {
            Icon(Icons.Default.Menu, "Menu", tint = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            when (screen) {
                "calc" -> if (showHistory) "History" else ""
                "age" -> "Age"
                "vat" -> "VAT"
                else -> ""
            },
            Modifier.weight(1f).padding(start = 8.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (screen == "calc") {
            IconButton(
                onClick = onHistory,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (showHistory) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else Color.Transparent
                )
            ) {
                Icon(
                    Icons.Default.History,
                    "History",
                    tint = if (showHistory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onClearHistory, enabled = !historyEmpty) {
                Icon(
                    Icons.Default.Delete,
                    "Clear history",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (historyEmpty) 0.35f else 1f)
                )
            }
        } else if (screen == "vat") {
            IconButton(onClick = onVatReset) {
                Icon(Icons.Default.Refresh, "Reset", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun Drawer(screen: String, select: (String) -> Unit, close: () -> Unit, onDark: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { close() }) {
        Surface(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.67f)
                .widthIn(max = 340.dp)
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column {
                Row(
                    Modifier.height(64.dp).fillMaxWidth().padding(start = 20.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Calculate, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                    }
                    Text("MyCalculator", Modifier.padding(start = 12.dp), fontSize = 19.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = close) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Close", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Column(Modifier.background(MaterialTheme.colorScheme.background).padding(vertical = 8.dp)) {
                    listOf(
                        "age" to ("Age" to Icons.Default.DateRange),
                        "calc" to ("Calculator" to Icons.Default.Calculate),
                        "vat" to ("VAT" to Icons.Default.Receipt)
                    ).forEach { (id, pair) ->
                        val (label, icon) = pair
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .background(if (id == screen) MaterialTheme.colorScheme.primary.copy(0.24f) else Color.Transparent)
                                .clickable { select(id) }
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(label, Modifier.padding(start = 18.dp), fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    "System theme",
                    Modifier.padding(start = 20.dp, top = 18.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onDark, modifier = Modifier.padding(12.dp)) {
                    Text("Toggle light / dark")
                }
            }
        }
    }
}

@Composable
fun Key(
    label: String,
    modifier: Modifier = Modifier,
    kind: String = "normal",
    onClick: () -> Unit
) {
    val bg = when (kind) {
        "op" -> MaterialTheme.colorScheme.primaryContainer
        "ac" -> MaterialTheme.colorScheme.errorContainer
        "eq" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when (kind) {
        "op" -> MaterialTheme.colorScheme.onPrimaryContainer
        "ac" -> MaterialTheme.colorScheme.onErrorContainer
        "eq" -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        contentPadding = PaddingValues(0.dp)
    ) {
        if (label == "⌫") {
            Icon(Icons.AutoMirrored.Filled.Backspace, "Backspace", tint = fg, modifier = Modifier.size(26.dp))
        } else {
            Text(
                label,
                fontSize = if (label.length > 2) 18.sp else 28.sp,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HistoryPanel(
    history: List<Pair<String, String>>,
    onSelectResult: (String) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(history.size) {
        if (history.isNotEmpty()) listState.animateScrollToItem(history.size - 1)
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (history.isEmpty()) {
            Text(
                "No history yet",
                Modifier.align(Alignment.TopEnd).padding(20.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item { Spacer(Modifier.height(8.dp)) }
                items(history) { (e, r) ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onSelectResult(r) }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(pretty(e), fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(r, fontSize = 30.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
fun CalcScreen(
    history: List<Pair<String, String>>,
    onHistoryUpdate: (List<Pair<String, String>>) -> Unit,
    injectResult: String?,
    onInjectConsumed: () -> Unit
) {
    var expr by remember { mutableStateOf("") }
    var justEq by remember { mutableStateOf(false) }
    var sci by remember { mutableStateOf(false) }
    var degrees by remember { mutableStateOf(true) }
    var inverse by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf("") }
    var lastFrac by remember { mutableStateOf("") }

    LaunchedEffect(injectResult) {
        if (injectResult != null) {
            if (justEq) expr = ""
            expr += injectResult
            justEq = false
            lastFrac = ""
            onInjectConsumed()
            if (expr.isNotEmpty() && Regex("""[+\-×÷^!%√]|\(|[a-zπ]""").containsMatchIn(expr)) {
                preview = runCatching { fmt(eval(expr, degrees)) }.getOrDefault("")
            }
        }
    }

    fun updatePreview() {
        if (expr.isNotEmpty() && !justEq && Regex("""[+\-×÷^!%√]|\(|[a-zπ]""").containsMatchIn(expr)) {
            preview = runCatching { fmt(eval(expr, degrees)) }.getOrDefault("")
        } else {
            preview = ""
        }
    }

    fun press(k: String) {
        val last = expr.lastOrNull()?.toString() ?: ""
        when (k) {
            "AC" -> { expr = ""; justEq = false; lastFrac = ""; preview = "" }
            "⌫" -> {
                val funcs = listOf("sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sin(", "cos(", "tan(", "log(", "ln(", "√(", "e^(", "10^(")
                val matched = funcs.firstOrNull { expr.endsWith(it) }
                expr = if (matched != null) expr.dropLast(matched.length) else expr.dropLast(1)
                justEq = false
                lastFrac = ""
                updatePreview()
            }
            "=" -> {
                if (expr.isEmpty()) return
                runCatching { eval(expr, degrees) }
                    .onSuccess { v ->
                        val r = fmt(v)
                        lastFrac = fracOf(v)
                        onHistoryUpdate(history + (expr to r))
                        expr = r.replace(",", "")
                        justEq = true
                        preview = ""
                    }
                    .onFailure { preview = "Invalid expression" }
            }
            "( )" -> {
                val opens = expr.count { it == '(' }
                val closes = expr.count { it == ')' }
                expr += if (opens > closes && last.matches(Regex("""[\d)!%πe]"""))) ")" else "("
                justEq = false
                updatePreview()
            }
            else -> {
                val isOp = k in listOf("+", "−", "×", "÷", "^")
                val isPost = k == "!" || k == "%"
                val isNum = k.length == 1 && (k[0].isDigit() || k == ".")
                if (justEq && isNum) expr = ""
                justEq = false
                lastFrac = ""
                when {
                    isOp && expr.isNotEmpty() && expr.last() in "+−×÷^" -> {
                        expr = expr.dropLast(1) + k
                    }
                    isOp && expr.isEmpty() && k != "−" -> return
                    isPost && (expr.isEmpty() || !expr.last().toString().matches(Regex("""[\d)!%πe]"""))) -> return
                    k == "." && Regex("""\.\d*$""").containsMatchIn(expr) -> return
                    else -> expr += k
                }
                updatePreview()
            }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(bottom = 10.dp)) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                pretty(expr),
                fontSize = 44.sp,
                color = if (justEq) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                textAlign = TextAlign.End
            )
            if (justEq && lastFrac.isNotEmpty()) {
                Text(
                    lastFrac,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else if (preview.isNotEmpty()) {
                Text(
                    preview,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Row(Modifier.padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { sci = !sci }) {
                Icon(
                    if (sci) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    "Scientific functions",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (sci) {
            val sciKeys = listOf(
                listOf("√" to "√(", "π" to "π", "^" to "^", "!" to "!"),
                listOf(
                    (if (degrees) "Rad" else "Deg") to "Deg",
                    "sin" to if (inverse) "sin⁻¹(" else "sin(",
                    "cos" to if (inverse) "cos⁻¹(" else "cos(",
                    "tan" to if (inverse) "tan⁻¹(" else "tan("
                ),
                listOf(
                    "Inv" to "Inv",
                    "e" to "e",
                    "ln" to if (inverse) "e^(" else "ln(",
                    "log" to if (inverse) "10^(" else "log("
                )
            )
            Column(Modifier.padding(horizontal = 6.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sciKeys.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (label, token) ->
                            val displayLabel = when (label) {
                                "sin" -> if (inverse) "sin⁻¹" else "sin"
                                "cos" -> if (inverse) "cos⁻¹" else "cos"
                                "tan" -> if (inverse) "tan⁻¹" else "tan"
                                "ln" -> if (inverse) "eˣ" else "ln"
                                "log" -> if (inverse) "10ˣ" else "log"
                                "Rad", "Deg" -> if (degrees) "Rad" else "Deg"
                                else -> label
                            }
                            Button(
                                onClick = {
                                    when (token) {
                                        "Inv" -> inverse = !inverse
                                        "Deg" -> { degrees = !degrees; updatePreview() }
                                        else -> {
                                            if (justEq) { expr = ""; justEq = false }
                                            expr += token
                                            updatePreview()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                contentPadding = PaddingValues(0.dp),
                                border = if (token == "Inv" && inverse)
                                    androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                else null
                            ) {
                                Text(displayLabel, fontSize = 16.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        val pad = listOf(
            listOf("AC" to "ac", "( )" to "op", "%" to "op", "÷" to "op"),
            listOf("7" to "n", "8" to "n", "9" to "n", "×" to "op"),
            listOf("4" to "n", "5" to "n", "6" to "n", "−" to "op"),
            listOf("1" to "n", "2" to "n", "3" to "n", "+" to "op"),
            listOf("0" to "n", "." to "n", "⌫" to "n", "=" to "eq")
        )
        Column(Modifier.padding(horizontal = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pad.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (label, kind) ->
                        Key(label, Modifier.weight(1f), kind) { press(label) }
                    }
                }
            }
        }
    }
}

@Composable
fun AgeScreen() {
    val today = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    var dob by remember { mutableStateOf<Calendar?>(null) }
    var asof by remember { mutableStateOf(today.clone() as Calendar) }
    var target by remember { mutableStateOf("dob") }
    var showDialog by remember { mutableStateOf(false) }
    var sel by remember { mutableStateOf(today.clone() as Calendar) }

    fun fmtDate(c: Calendar, withYear: Boolean = true): String {
        val fmt = if (withYear) SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)
        else SimpleDateFormat("EEE, MMM d", Locale.US)
        return fmt.format(c.time)
    }

    fun sameDay(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.MONTH) == b.get(Calendar.MONTH) &&
            a.get(Calendar.DAY_OF_MONTH) == b.get(Calendar.DAY_OF_MONTH)

    fun pl(n: Int, w: String) = "$n $w${if (n == 1) "" else "s"}"

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 17.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Date of Birth", Modifier.width(86.dp), fontSize = 16.sp)
            Surface(
                onClick = { target = "dob"; sel = (dob ?: today).clone() as Calendar; showDialog = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                border = androidx.compose.foundation.BorderStroke(
                    if (target == "dob" && showDialog) 2.dp else 1.dp,
                    if (target == "dob" && showDialog) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.weight(1f).height(37.dp)
            ) {
                Box(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
                    Text(
                        dob?.let { fmtDate(it) } ?: "Select date",
                        fontSize = 16.sp,
                        color = if (dob == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 17.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Base date", Modifier.width(86.dp), fontSize = 16.sp)
            Surface(
                onClick = { target = "asof"; sel = asof.clone() as Calendar; showDialog = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                border = androidx.compose.foundation.BorderStroke(
                    if (target == "asof" && showDialog) 2.dp else 1.dp,
                    if (target == "asof" && showDialog) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.weight(1f).height(37.dp)
            ) {
                Row(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(fmtDate(asof), fontSize = 16.sp, modifier = Modifier.weight(1f))
                    if (sameDay(asof, today)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        ) {
                            Text(
                                "Today",
                                Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().padding(top = 11.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                val d = dob
                if (d == null) {
                    Text("Select a date of birth to see the age.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (asof.timeInMillis < d.timeInMillis) {
                    Text("The date of birth is after the base date.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    var y = asof.get(Calendar.YEAR) - d.get(Calendar.YEAR)
                    var m = asof.get(Calendar.MONTH) - d.get(Calendar.MONTH)
                    var day = asof.get(Calendar.DAY_OF_MONTH) - d.get(Calendar.DAY_OF_MONTH)
                    if (day < 0) {
                        m--
                        val prev = (asof.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                        day += prev.getActualMaximum(Calendar.DAY_OF_MONTH)
                    }
                    if (m < 0) { y--; m += 12 }
                    val totalDays = ((asof.timeInMillis - d.timeInMillis) / 86400000L).toInt()
                    val nextBday = (asof.clone() as Calendar).apply {
                        set(Calendar.MONTH, d.get(Calendar.MONTH))
                        set(Calendar.DAY_OF_MONTH, minOf(d.get(Calendar.DAY_OF_MONTH), getActualMaximum(Calendar.DAY_OF_MONTH)))
                        if (before(asof)) add(Calendar.YEAR, 1)
                    }
                    val isBirthdayToday = sameDay(
                        asof,
                        (d.clone() as Calendar).apply { set(Calendar.YEAR, asof.get(Calendar.YEAR)) }
                    )
                    val nextDays = if (isBirthdayToday) 0
                    else ((nextBday.timeInMillis - asof.timeInMillis) / 86400000L).toInt()

                    AgeRow("Age", "${pl(y, "year")}\n(${pl(y, "year")} ${pl(m, "month")} ${pl(day, "day")})")
                    AgeRow("Days", pl(totalDays, "day"))
                    AgeRow("Months", pl(y * 12 + m, "month"))
                    AgeRow(
                        "Birthday",
                        if (nextDays == 0) "Today" else "${fmtDate(nextBday)} (D-$nextDays)"
                    )
                }
            }
        }

        Box(Modifier.fillMaxWidth().padding(top = 22.dp), contentAlignment = Alignment.Center) {
            OutlinedButton(
                onClick = { },
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("Save", Modifier.padding(horizontal = 16.dp))
            }
        }
    }

    if (showDialog) {
        DatePickerDialog(
            initial = sel,
            onDismiss = { showDialog = false },
            onConfirm = { picked ->
                if (target == "dob") dob = picked else asof = picked
                showDialog = false
            }
        )
    }
}

@Composable
fun AgeRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, Modifier.width(80.dp), color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp, lineHeight = 22.sp)
    }
}

@Composable
fun DatePickerDialog(initial: Calendar, onDismiss: () -> Unit, onConfirm: (Calendar) -> Unit) {
    var viewYear by remember { mutableIntStateOf(initial.get(Calendar.YEAR)) }
    var viewMonth by remember { mutableIntStateOf(initial.get(Calendar.MONTH)) }
    var selected by remember { mutableStateOf(initial.clone() as Calendar) }
    val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val today = Calendar.getInstance()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.widthIn(max = 400.dp).padding(16.dp)
        ) {
            Column {
                Column(Modifier.padding(18.dp, 18.dp, 24.dp, 26.dp)) {
                    Text("Select Date", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text(
                        SimpleDateFormat("EEE, MMM d", Locale.US).format(selected.time),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 18.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = {
                                viewMonth--
                                if (viewMonth < 0) { viewMonth = 11; viewYear-- }
                            }) {
                                Icon(Icons.Default.ChevronLeft, "Previous month", tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                "${months[viewMonth].take(3)} $viewYear",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                            IconButton(onClick = {
                                viewMonth++
                                if (viewMonth > 11) { viewMonth = 0; viewYear++ }
                            }) {
                                Icon(Icons.Default.ChevronRight, "Next month", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                                Text(
                                    it,
                                    Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        val cal = Calendar.getInstance().apply { set(viewYear, viewMonth, 1) }
                        val firstDow = cal.get(Calendar.DAY_OF_WEEK) - 1
                        val dim = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                        val cells = List(firstDow) { 0 } + (1..dim).toList()
                        cells.chunked(7).forEach { week ->
                            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                                week.forEach { day ->
                                    Box(Modifier.weight(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                                        if (day > 0) {
                                            val isSelected = selected.get(Calendar.YEAR) == viewYear &&
                                                selected.get(Calendar.MONTH) == viewMonth &&
                                                selected.get(Calendar.DAY_OF_MONTH) == day
                                            val isToday = today.get(Calendar.YEAR) == viewYear &&
                                                today.get(Calendar.MONTH) == viewMonth &&
                                                today.get(Calendar.DAY_OF_MONTH) == day
                                            Surface(
                                                onClick = {
                                                    selected = Calendar.getInstance().apply {
                                                        set(viewYear, viewMonth, day)
                                                        set(Calendar.HOUR_OF_DAY, 0)
                                                        set(Calendar.MINUTE, 0)
                                                        set(Calendar.SECOND, 0)
                                                        set(Calendar.MILLISECOND, 0)
                                                    }
                                                },
                                                shape = CircleShape,
                                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                                border = if (isToday && !isSelected)
                                                    androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                                else null,
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Text("$day", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                        }
                                    }
                                }
                                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp, 14.dp, 26.dp, 22.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(16.dp))
                            TextButton(onClick = { onConfirm(selected) }) {
                                Text("Ok", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VatScreen() {
    var rate by remember { mutableStateOf("18") }
    var amount by remember { mutableStateOf("") }
    var vat by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("") }
    var active by remember { mutableStateOf("A") }
    var fresh by remember { mutableStateOf(true) }
    var ord by remember { mutableStateOf(listOf<String>()) }
    var sheetOpen by remember { mutableStateOf(true) }

    fun num(x: String): Double? = x.toDoubleOrNull()
    fun r2(x: Double): String {
        val rounded = kotlin.math.round(x * 100) / 100.0
        return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
    }
    fun fmtT(x: String): String {
        if (x.isEmpty()) return "0"
        val parts = x.split('.')
        val whole = parts[0].reversed().chunked(3).joinToString(",").reversed()
        return if (parts.size > 1) "$whole.${parts[1]}" else whole
    }

    fun recalc() {
        val r = num(rate)
        val given = ord.filter { f ->
            when (f) {
                "A" -> num(amount) != null
                "V" -> num(vat) != null
                "T" -> num(total) != null
                else -> false
            }
        }.takeLast(2)
        var a = num(amount)
        var v = num(vat)
        var t = num(total)

        if (given.size == 2) {
            when {
                "A" in given && "V" in given && a != null && v != null -> {
                    t = a + v; total = r2(t)
                }
                "A" in given && "T" in given && a != null && t != null -> {
                    v = t - a; vat = r2(v)
                }
                "V" in given && "T" in given && v != null && t != null -> {
                    a = t - v; amount = r2(a)
                }
            }
            if (a != null && a != 0.0 && v != null) rate = r2(v / a * 100)
        } else if (given.size == 1 && r != null) {
            when {
                "A" in given && a != null -> {
                    vat = r2(a * r / 100)
                    total = r2(a + a * r / 100)
                }
                "V" in given && v != null && r > 0 -> {
                    a = v * 100 / r
                    amount = r2(a)
                    total = r2(a + v)
                }
                "T" in given && t != null -> {
                    a = t / (1 + r / 100)
                    amount = r2(a)
                    vat = r2(t - a)
                }
            }
        }
    }

    fun onKey(k: String) {
        var cur = when (active) {
            "rate" -> rate
            "A" -> amount
            "V" -> vat
            "T" -> total
            else -> ""
        }
        when (k) {
            "next" -> {
                val order = listOf("rate", "A", "V", "T")
                active = order[(order.indexOf(active) + 1) % 4]
                fresh = true
                sheetOpen = true
            }
            "done" -> sheetOpen = false
            "c" -> cur = ""
            "del" -> cur = cur.dropLast(1)
            else -> {
                if (fresh) cur = ""
                if (k == "." && cur.contains('.')) return
                if (cur.length >= 12) return
                cur = when {
                    cur == "0" && k != "." -> k
                    cur.isEmpty() && k == "." -> "0."
                    else -> cur + k
                }
            }
        }
        if (k !in listOf("next", "done")) {
            fresh = false
            when (active) {
                "rate" -> {
                    rate = cur
                    ord = ord.takeLast(1)
                }
                "A" -> {
                    amount = cur
                    ord = (ord.filter { it != "A" } + if (cur.isNotEmpty()) listOf("A") else emptyList()).takeLast(2)
                }
                "V" -> {
                    vat = cur
                    ord = (ord.filter { it != "V" } + if (cur.isNotEmpty()) listOf("V") else emptyList()).takeLast(2)
                }
                "T" -> {
                    total = cur
                    ord = (ord.filter { it != "T" } + if (cur.isNotEmpty()) listOf("T") else emptyList()).takeLast(2)
                }
            }
            val given = ord.filter { f ->
                when (f) {
                    "A" -> amount.isNotEmpty()
                    "V" -> vat.isNotEmpty()
                    "T" -> total.isNotEmpty()
                    else -> false
                }
            }.takeLast(2)
            if ("A" !in given && active != "A") amount = ""
            if ("V" !in given && active != "V") vat = ""
            if ("T" !in given && active != "T") total = ""
            recalc()
        }
    }

    fun fieldValue(f: String) = when (f) {
        "rate" -> rate
        "A" -> amount
        "V" -> vat
        "T" -> total
        else -> ""
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            listOf("rate" to "Tax Rate", "A" to "Amount", "V" to "VAT", "T" to "Total").forEach { (f, label) ->
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, Modifier.width(76.dp), fontSize = 16.sp)
                    Surface(
                        onClick = { active = f; fresh = true; sheetOpen = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(
                            if (active == f) 2.dp else 1.dp,
                            if (active == f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.weight(1f).height(37.dp)
                    ) {
                        Row(
                            Modifier.fillMaxSize().padding(horizontal = 17.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            val v = fieldValue(f)
                            Text(
                                if (v.isEmpty()) "0" else fmtT(v),
                                fontSize = 16.sp,
                                color = if (v.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                            if (f == "rate") {
                                Text(" %", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(Modifier.padding(horizontal = 10.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clickable { sheetOpen = !sheetOpen }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .width(64.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                    )
                }
                if (sheetOpen) {
                    val keys = listOf(
                        listOf("7", "8", "9", "del"),
                        listOf("4", "5", "6", "c"),
                        listOf("1", "2", "3", "next"),
                        listOf("", "0", ".", "done")
                    )
                    Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        keys.forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { k ->
                                    if (k.isEmpty()) {
                                        Spacer(Modifier.weight(1f))
                                    } else {
                                        val kind = when (k) {
                                            "del", "c", "next" -> "op"
                                            "done" -> "eq"
                                            else -> "normal"
                                        }
                                        val label = when (k) {
                                            "del" -> "⌫"
                                            "c" -> "C"
                                            "next" -> "→"
                                            "done" -> "✓"
                                            else -> k
                                        }
                                        Key(label, Modifier.weight(1f).height(56.dp), kind) { onKey(k) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun pretty(s: String) = s
    .replace(Regex("""\d+(\.\d*)?""")) { m ->
        val p = m.value.split('.')
        val whole = p[0].reversed().chunked(3).joinToString(",").reversed()
        if (p.size > 1) "$whole.${p[1]}" else whole
    }
    .replace('-', '−')

fun fmt(x: Double): String {
    if (abs(x) >= 1e15 || (x != 0.0 && abs(x) < 1e-9)) {
        return "%.8e".format(Locale.US, x).replace(Regex("""\.?0+e"""), "e")
    }
    return DecimalFormat("#,##0.##########").format(x)
}

fun fracOf(v: Double): String {
    if (!v.isFinite() || abs(v) >= 1e9 || abs(v - round(v)) < 1e-12) return ""
    val a = abs(v)
    val w = floor(a).toLong()
    var x = a - w
    var y = x
    var p0 = 0L; var q0 = 1L; var p1 = 1L; var q1 = 0L
    var n = 0L; var d = 0L
    for (i in 0 until 24) {
        val ai = floor(y).toLong()
        val p2 = ai * p1 + p0
        val q2 = ai * q1 + q0
        p0 = p1; q0 = q1; p1 = p2; q1 = q2
        if (q1 > 1000) return ""
        if (abs(x - p1.toDouble() / q1) < 1e-9 * max(1.0, a)) {
            n = p1; d = q1; break
        }
        val fr = y - ai
        if (fr < 1e-12) return ""
        y = 1.0 / fr
    }
    if (n == 0L || d == 0L || n >= d) return ""
    val sign = if (v < 0) "−" else ""
    val whole = if (w > 0) "$w " else ""
    return "$sign$whole$n/$d"
}

fun eval(s: String, degrees: Boolean = true): Double {
    val c = s.replace('×', '*').replace('÷', '/').replace('−', '-').replace(" ", "")
    var i = 0
    fun eat(x: String): Boolean = c.startsWith(x, i).also { if (it) i += x.length }
    fun rad(v: Double) = if (degrees) Math.toRadians(v) else v
    fun ang(v: Double) = if (degrees) Math.toDegrees(v) else v
    fun fact(v: Double): Double {
        require(v >= 0 && v <= 170 && v == floor(v))
        var r = 1.0
        for (n in 2..v.toInt()) r *= n
        return r
    }
    fun expr(): Double {
        fun unary(): Double {
            if (eat("-")) return -unary()
            fun group(): Double {
                val v = expr()
                if (!eat(")") && i < c.length) throw IllegalArgumentException()
                return v
            }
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
                eat("e^(") -> exp(group())
                eat("10^(") -> 10.0.pow(group())
                eat("π") -> PI
                eat("e") -> E
                else -> {
                    val st = i
                    while (i < c.length && (c[i].isDigit() || c[i] == '.')) i++
                    if (st == i) throw IllegalArgumentException()
                    c.substring(st, i).toDouble()
                }
            }
            while (true) {
                if (eat("!")) v = fact(v)
                else if (eat("%")) v /= 100
                else break
            }
            if (eat("^")) v = v.pow(unary())
            return v
        }
        fun term(): Double {
            var v = unary()
            while (i < c.length) {
                when {
                    eat("*") -> v *= unary()
                    eat("/") -> v /= unary()
                    c[i] !in "+-)" -> v *= unary()
                    else -> break
                }
            }
            return v
        }
        var v = term()
        while (true) {
            when {
                eat("+") -> v += term()
                eat("-") -> v -= term()
                else -> break
            }
        }
        return v
    }
    val v = expr()
    require(i == c.length && v.isFinite())
    return if (abs(v) < 1e-12) 0.0 else v
}
