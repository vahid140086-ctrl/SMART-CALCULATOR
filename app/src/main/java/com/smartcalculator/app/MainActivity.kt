package com.smartcalculator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartCalculator() }
    }
}

@Composable
fun SmartCalculator() {
    var dark by remember { mutableStateOf(true) }
    var scientific by remember { mutableStateOf(false) }
    var degree by remember { mutableStateOf(true) }
    var expression by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(false) }
    var showAssistant by remember { mutableStateOf(false) }

    val history = remember { mutableStateListOf<String>() }

    val bg = if (dark) Color(0xFF090B10) else Color(0xFFF3F4F7)
    val fg = if (dark) Color.White else Color(0xFF171923)
    val orange = Color(0xFFFF9F0A)
    val keyBg = if (dark) Color(0xFF222630) else Color.White
    val gray = if (dark) Color(0xFF454B57) else Color(0xFFDDE0E7)

    fun calculate() {
        try {
            val value = ExpressionParser(expression, degree).parse()
            if (!value.isFinite()) throw ArithmeticException("نتیجه نامعتبر است")
            result = formatNumber(value)
            error = ""
            history.add(0, "$expression = $result")
            if (history.size > 50) history.removeAt(history.lastIndex)
        } catch (e: Exception) {
            error = when (e) {
                is ArithmeticException -> e.message ?: "خطای محاسباتی"
                else -> "عبارت ریاضی نامعتبر است"
            }
        }
    }

    fun press(key: String) {
        error = ""
        when (key) {
            "AC" -> {
                expression = "0"
                result = "0"
            }
            "DEL" -> {
                expression = expression.dropLast(1).ifEmpty { "0" }
            }
            "=" -> calculate()
            "±" -> {
                expression = if (expression.startsWith("-"))
                    expression.drop(1) else "-$expression"
            }
            "Ans" -> {
                expression = if (expression == "0") result else expression + result
            }
            else -> {
                expression = if (expression == "0" &&
                    key.firstOrNull()?.isDigit() == true
                ) key else expression + key
            }
        }
    }

    MaterialTheme {
        Column(
            Modifier.fillMaxSize()
                .background(bg)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SMART CALCULATOR", color = fg,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("ماشین حساب هوشمند",
                        color = fg.copy(alpha = .55f), fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        if (dark) "☀" else "☾",
                        color = fg, fontSize = 25.sp,
                        modifier = Modifier.clickable { dark = !dark }
                    )
                    Text(
                        "◷", color = fg, fontSize = 25.sp,
                        modifier = Modifier.clickable { showHistory = true }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeChip("ساده", !scientific, fg, orange) {
                    scientific = false
                }
                ModeChip("مهندسی", scientific, fg, orange) {
                    scientific = true
                }
                ModeChip("AI", false, fg, orange) {
                    showAssistant = true
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { degree = !degree }) {
                    Text(if (degree) "DEG" else "RAD",
                        color = orange, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                expression,
                modifier = Modifier.fillMaxWidth(),
                color = fg.copy(alpha = .65f),
                fontSize = 25.sp,
                textAlign = TextAlign.End,
                maxLines = 3
            )

            Spacer(Modifier.height(8.dp))

            Text(
                result,
                modifier = Modifier.fillMaxWidth(),
                color = fg,
                fontSize = 43.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.End,
                maxLines = 2
            )

            if (error.isNotEmpty()) {
                Text(error, color = Color(0xFFFF5252),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End, fontSize = 13.sp)
            }

            Spacer(Modifier.height(20.dp))

            if (scientific) {
                val scientificRows = listOf(
                    listOf("sin(", "cos(", "tan(", "sqrt("),
                    listOf("ln(", "log(", "π", "e"),
                    listOf("asin(", "acos(", "atan(", "^"),
                    listOf("(", ")", "x²", "!")
                )
                scientificRows.forEach { row ->
                    KeyRow(row, fg, orange, keyBg, gray, true) {
                        when (it) {
                            "x²" -> press("^2")
                            else -> press(it)
                        }
                    }
                }
                Spacer(Modifier.height(7.dp))
            }

            val rows = listOf(
                listOf("AC", "%", "DEL", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("±", "0", ".", "=")
            )

            rows.forEach { row ->
                KeyRow(row, fg, orange, keyBg, gray, false) {
                    press(it)
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { press("Ans") }) {
                    Text("ANS", color = orange)
                }
                TextButton(onClick = {
                    expression = "0"
                    result = "0"
                    error = ""
                }) {
                    Text("پاک کردن", color = fg.copy(alpha = .6f))
                }
            }

            Text(
                "SMART CALCULATOR • 1.0",
                color = fg.copy(alpha = .35f),
                fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }

    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            containerColor = bg,
            title = { Text("تاریخچه محاسبات", color = fg) },
            text = {
                Column(Modifier.heightIn(max = 350.dp).verticalScroll(
                    rememberScrollState()
                )) {
                    if (history.isEmpty()) {
                        Text("هنوز محاسبه‌ای ثبت نشده است.", color = fg)
                    }
                    history.forEach {
                        Text(it, color = fg, modifier = Modifier
                            .fillMaxWidth().padding(vertical = 7.dp)
                            .clickable {
                                expression = it.substringBefore(" = ")
                                showHistory = false
                            })
                        HorizontalDivider(color = fg.copy(alpha = .12f))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    history.clear()
                    showHistory = false
                }) { Text("پاک کردن تاریخچه", color = orange) }
            },
            dismissButton = {
                TextButton(onClick = { showHistory = false }) {
                    Text("بستن", color = fg)
                }
            }
        )
    }

    if (showAssistant) {
        AlertDialog(
            onDismissRequest = { showAssistant = false },
            containerColor = bg,
            title = { Text("دستیار ریاضی", color = fg) },
            text = {
                Column {
                    Text("عبارت: $expression", color = fg)
                    Spacer(Modifier.height(8.dp))
                    Text("نتیجه: $result", color = orange)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "دستیار داخلی می‌تواند نتیجه محاسبات را نمایش دهد. برای توضیح هوشمند و گفت‌وگویی کامل، اتصال امن به سرویس هوش مصنوعی لازم است.",
                        color = fg.copy(alpha = .7f)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAssistant = false }) {
                    Text("متوجه شدم", color = orange)
                }
            }
        )
    }
}

@Composable
fun ModeChip(
    title: String, selected: Boolean, fg: Color,
    accent: Color, onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accent else fg.copy(alpha = .09f)
    ) {
        Text(
            title,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            color = if (selected) Color.Black else fg,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun KeyRow(
    keys: List<String>, fg: Color, orange: Color,
    keyBg: Color, gray: Color, scientific: Boolean,
    onKey: (String) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        keys.forEachIndexed { index, key ->
            val isOperator = key in listOf("÷", "×", "−", "+", "=")
            val isUtility = key in listOf("AC", "DEL", "%", "±")
            val color = when {
                isOperator -> orange
                isUtility -> gray
                else -> keyBg
            }
            Box(
                Modifier.weight(1f).height(if (scientific) 48.dp else 61.dp)
                    .background(color, RoundedCornerShape(18.dp))
                    .clickable { onKey(key) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    key,
                    color = if (isOperator) Color.Black else fg,
                    fontSize = if (key.length > 3) 14.sp else 21.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

fun formatNumber(value: Double): String {
    if (value == 0.0) return "0"
    if (value % 1.0 == 0.0 && abs(value) < 1e15)
        return String.format(Locale.US, "%.0f", value)
    return String.format(Locale.US, "%.10f", value)
        .trimEnd('0').trimEnd('.')
}

class ExpressionParser(
    private val source: String,
    private val degree: Boolean
) {
    private val input = source.replace("×", "*")
        .replace("÷", "/").replace("−", "-")
        .replace(" ", "")
    private var pos = 0

    fun parse(): Double {
        val value = addSub()
        if (pos != input.length) fail()
        if (!value.isFinite()) throw ArithmeticException("نتیجه نامعتبر است")
        return value
    }

    private fun addSub(): Double {
        var value = multiply()
        while (pos < input.length) {
            when (input[pos]) {
                '+' -> { pos++; value += multiply() }
                '-' -> { pos++; value -= multiply() }
                else -> return value
            }
        }
        return value
    }

    private fun multiply(): Double {
        var value = unary()
        while (pos < input.length) {
            when (input[pos]) {
                '*' -> { pos++; value *= unary() }
                '/' -> {
                    pos++
                    val divisor = unary()
                    if (divisor == 0.0)
                        throw ArithmeticException("تقسیم بر صفر امکان‌پذیر نیست")
                    value /= divisor
                }
                '%' -> { pos++; value %= unary() }
                else -> return value
            }
        }
        return value
    }

    private fun unary(): Double {
        skip()
        if (take('+')) return unary()
        if (take('-')) return -unary()
        return power()
    }

    private fun power(): Double {
        val base = postfix()
        return if (take('^')) base.pow(unary()) else base
    }

    private fun postfix(): Double {
        var value = primary()
        while (pos < input.length) {
            when (input[pos]) {
                '!' -> {
                    pos++
                    value = factorial(value)
                }
                '%' -> {
                    pos++
                    value /= 100.0
                }
                else -> return value
            }
        }
        return value
    }

    private fun primary(): Double {
        skip()
        if (take('(')) {
            val value = addSub()
            if (!take(')')) fail()
            return value
        }

        if (pos < input.length &&
            (input[pos].isDigit() || input[pos] == '.')) {
            val start = pos
            var dots = 0
            while (pos < input.length &&
                (input[pos].isDigit() || input[pos] == '.')) {
                if (input[pos] == '.') dots++
                if (dots > 1) fail()
                pos++
            }
            return input.substring(start, pos).toDouble()
        }

        if (pos < input.length && input[pos].isLetter()) {
            val start = pos
            while (pos < input.length && input[pos].isLetter()) pos++
            val name = input.substring(start, pos).lowercase()

            if (name == "pi") return PI
            if (name == "e") return E

            if (!take('(')) fail()
            val x = addSub()
            if (!take(')')) fail()

            val angle = if (degree) Math.toRadians(x) else x
            return when (name) {
                "sin" -> sin(angle)
                "cos" -> cos(angle)
                "tan" -> tan(angle)
                "asin" -> angleResult(asin(x))
                "acos" -> angleResult(acos(x))
                "atan" -> angleResult(atan(x))
                "sqrt" -> if (x >= 0) sqrt(x) else fail()
                "ln" -> if (x > 0) ln(x) else fail()
                "log" -> if (x > 0) log10(x) else fail()
                "abs" -> abs(x)
                "exp" -> exp(x)
                else -> fail()
            }
        }
        fail()
    }

    private fun angleResult(value: Double): Double =
        if (degree) Math.toDegrees(value) else value

    private fun factorial(value: Double): Double {
        if (value < 0 || value > 170 || value % 1.0 != 0.0) fail()
        var result = 1.0
        for (i in 2..value.toInt()) result *= i
        return result
    }

    private fun take(char: Char): Boolean {
        skip()
        if (pos < input.length && input[pos] == char) {
            pos++
            return true
        }
        return false
    }

    private fun skip() {
        while (pos < input.length && input[pos].isWhitespace()) pos++
    }

    private fun fail(): Nothing =
        throw IllegalArgumentException("Invalid expression")
}
