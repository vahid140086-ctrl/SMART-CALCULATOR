package com.smartcalculator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculatorApp() }
    }
}

@Composable
fun CalculatorApp() {
    var dark by remember { mutableStateOf(true) }
    var scientific by remember { mutableStateOf(false) }
    var expression by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("") }

    val bg = if (dark) Color(0xFF090B10) else Color(0xFFF4F5F8)
    val fg = if (dark) Color.White else Color(0xFF171923)
    val orange = Color(0xFFFF9F0A)

    val basic = listOf(
        listOf("AC", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("⌫", "0", ".", "=")
    )

    val extra = listOf(
        listOf("sin", "cos", "tan", "√"),
        listOf("ln", "log", "π", "e"),
        listOf("x²", "xʸ", "(", ")")
    )

    MaterialTheme {
        Column(
            Modifier.fillMaxSize().background(bg).padding(18.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SMART CALCULATOR", color = fg,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("ماشین حساب هوشمند", color = fg.copy(alpha = .6f),
                        fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("☼", color = fg, fontSize = 24.sp,
                        modifier = Modifier.clickable { dark = !dark })
                    Text("⚙", color = fg, fontSize = 23.sp)
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeButton("ساده", !scientific, fg, orange) {
                    scientific = false
                }
                ModeButton("مهندسی", scientific, fg, orange) {
                    scientific = true
                }
                ModeButton("AI", false, fg, orange) {
                    result = "دستیار هوشمند به زودی"
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                expression,
                modifier = Modifier.fillMaxWidth(),
                color = fg.copy(alpha = .7f),
                fontSize = 25.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                result.ifEmpty { "0" },
                modifier = Modifier.fillMaxWidth(),
                color = fg,
                fontSize = 48.sp,
                fontWeight = FontWeight.Light,
                maxLines = 1
            )
            Spacer(Modifier.height(25.dp))

            if (scientific) {
                extra.forEach { row ->
                    CalculatorRow(row, fg, orange, bg) { key ->
                        expression += key
                    }
                }
            }

            basic.forEach { row ->
                CalculatorRow(row, fg, orange, bg) { key ->
                    when (key) {
                        "AC" -> {
                            expression = "0"
                            result = ""
                        }
                        "⌫" -> expression =
                            expression.dropLast(1).ifEmpty { "0" }
                        "=" -> result = "محاسبه‌گر در مرحله بعد فعال می‌شود"
                        else -> expression =
                            if (expression == "0") key else expression + key
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun ModeButton(
    title: String, selected: Boolean, fg: Color,
    accent: Color, onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accent else fg.copy(alpha = .08f)
    ) {
        Text(title, modifier = Modifier.padding(
            horizontal = 20.dp, vertical = 11.dp
        ), color = if (selected) Color.Black else fg,
            fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CalculatorRow(
    keys: List<String>, fg: Color, orange: Color,
    bg: Color, onKey: (String) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        keys.forEach { key ->
            val special = key in listOf("÷", "×", "−", "+", "=")
            val neutral = key in listOf("AC", "±", "%")
            val color = when {
                special -> orange
                neutral -> if (fg == Color.White)
                    Color(0xFF555A64) else Color(0xFFD8DBE2)
                else -> if (fg == Color.White)
                    Color(0xFF242832) else Color.White
            }
            Box(
                Modifier.weight(1f).aspectRatio(1f)
                    .background(color, CircleShape)
                    .clickable { onKey(key) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    key,
                    color = if (special || neutral && fg == Color.White)
                        Color.White else fg,
                    fontSize = if (key.length > 2) 17.sp else 23.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
