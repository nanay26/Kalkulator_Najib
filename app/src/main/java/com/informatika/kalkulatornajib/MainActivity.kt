package com.informatika.kalkulatornajib

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.informatika.kalkulatornajib.ui.theme.KalkulatornajibTheme
import net.objecthunter.exp4j.ExpressionBuilder
import kotlin.math.*
import net.objecthunter.exp4j.function.Function

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KalkulatornajibTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KalkulatorScreen()
                }
            }
        }
    }
}

@Composable
fun KalkulatorScreen() {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var shouldResetInput by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val operatorColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary
    val backgroundDisplay = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ===== Display Area =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundDisplay, RoundedCornerShape(16.dp))
                .padding(24.dp)
                .weight(if (isLandscape) 0.5f else 1f), // Kurangi height di landscape
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            // Indicator orientasi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLandscape) "LANDSCAPE MODE" else "PORTRAIT MODE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isLandscape) Color(0xFF2196F3) else Color(0xFF4CAF50)
                )

                // Icon rotasi
                Icon(
                    imageVector = Icons.Outlined.ScreenRotation,
                    contentDescription = "Screen Orientation",
                    tint = if (isLandscape) Color(0xFF2196F3) else Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = input.ifEmpty { "0" },
                fontSize = if (isLandscape) 36.sp else 42.sp, // Font lebih kecil di landscape
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = result,
                fontSize = if (isLandscape) 28.sp else 32.sp, // Font lebih kecil di landscape
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.End
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== Tombol Utama =====
        val basicButtons = listOf(
            listOf("C", "(", ")", "DEL"),
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("0", ".", "=", "+")
        )

        val scientificButtons = listOf(
            listOf("sin", "cos", "tan", "π"),
            listOf("√", "^", "log", "ln")
        )

        // TATA LETAK BERBEDA UNTUK LANDSCAPE
        if (isLandscape) {
            // LANDSCAPE LAYOUT: Scientific di kiri, Basic di kanan
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Kolom Scientific (kiri)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    scientificButtons.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { func ->
                                ScientificButton(
                                    symbol = func,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.2f) // Lebih tinggi daripada lebar
                                ) {
                                    // AUTO-RESET: Jika ada hasil sebelumnya, reset input
                                    if (shouldResetInput) {
                                        input = ""
                                        result = ""
                                        shouldResetInput = false
                                    }

                                    when (func) {
                                        "sin", "cos", "tan", "log", "ln" -> input += "$func("
                                        "√" -> input += "sqrt("
                                        "π" -> input += "3.14159265"
                                        "^" -> input += "^"
                                    }
                                }
                            }
                        }
                    }
                }

                // Kolom Basic (kanan)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    basicButtons.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { symbol ->
                                KalkulatorButton(
                                    symbol = symbol,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                    onClick = {
                                        handleButtonClick(
                                            symbol = symbol,
                                            input = { input },
                                            onInputChange = { input = it },
                                            onResultChange = { result = it },
                                            shouldResetInput = { shouldResetInput },
                                            onResetChange = { shouldResetInput = it }
                                        )
                                    },
                                    color = when (symbol) {
                                        "C" -> Color(0xFFEF5350)
                                        "DEL" -> Color(0xFFFFA726)
                                        "/", "*", "-", "+", "=" -> operatorColor
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    textColor = if (symbol in listOf("C", "DEL", "/", "*", "-", "+", "="))
                                        Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // PORTRAIT LAYOUT: Normal (hanya basic buttons)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                basicButtons.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { symbol ->
                            KalkulatorButton(
                                symbol = symbol,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                onClick = {
                                    handleButtonClick(
                                        symbol = symbol,
                                        input = { input },
                                        onInputChange = { input = it },
                                        onResultChange = { result = it },
                                        shouldResetInput = { shouldResetInput },
                                        onResetChange = { shouldResetInput = it }
                                    )
                                },
                                color = when (symbol) {
                                    "C" -> Color(0xFFEF5350)
                                    "DEL" -> Color(0xFFFFA726)
                                    "/", "*", "-", "+", "=" -> operatorColor
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                textColor = if (symbol in listOf("C", "DEL", "/", "*", "-", "+", "="))
                                    Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

// Fungsi terpisah untuk handle button click
fun handleButtonClick(
    symbol: String,
    input: () -> String,
    onInputChange: (String) -> Unit,
    onResultChange: (String) -> Unit,
    shouldResetInput: () -> Boolean,
    onResetChange: (Boolean) -> Unit
) {
    when (symbol) {
        "C" -> {
            onInputChange("")
            onResultChange("")
            onResetChange(false)
        }
        "DEL" -> {
            if (input().isNotEmpty()) onInputChange(input().dropLast(1))
            onResetChange(false)
        }
        "=" -> {
            try {
                val expr = input().replace("√", "sqrt").replace("x", "*")
                onResultChange(evalExpression(expr))
                onResetChange(true) // Set flag untuk reset selanjutnya
            } catch (e: Exception) {
                onResultChange("Error")
                onResetChange(true)
            }
        }
        else -> {
            // AUTO-RESET LOGIC: Reset jika user mulai input baru setelah hasil
            if (shouldResetInput()) {
                if (symbol in "0123456789.") {
                    // Jika angka, reset total dan mulai baru
                    onInputChange(symbol)
                    onResultChange("")
                } else if (symbol in "+-*/") {
                    // Jika operator, gunakan hasil sebelumnya sebagai input baru
                    val currentResult = evalExpression(input().replace("√", "sqrt").replace("x", "*"))
                    onInputChange(if (currentResult != "Error") currentResult + symbol else symbol)
                    onResultChange("")
                } else {
                    onInputChange(symbol)
                    onResultChange("")
                }
                onResetChange(false)
            } else {
                onInputChange(input() + symbol)
            }
        }
    }
}

@Composable
fun KalkulatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        modifier = modifier
            .shadow(elevation = 4.dp, shape = CircleShape)
            .height(72.dp)
    ) {
        if (symbol == "DEL") {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Delete",
                tint = Color.White
            )
        } else {
            Text(
                text = symbol,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun ScientificButton(
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
        modifier = modifier
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp))
    ) {
        Text(
            text = symbol,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

fun evalExpression(expression: String): String {
    val sqrtFunction = object : Function("sqrt", 1) {
        override fun apply(vararg args: Double): Double {
            return sqrt(args[0])
        }
    }

    val sinFunction = object : Function("sin", 1) {
        override fun apply(vararg args: Double): Double {
            return sin(Math.toRadians(args[0]))
        }
    }

    val cosFunction = object : Function("cos", 1) {
        override fun apply(vararg args: Double): Double {
            return cos(Math.toRadians(args[0]))
        }
    }

    val tanFunction = object : Function("tan", 1) {
        override fun apply(vararg args: Double): Double {
            return tan(Math.toRadians(args[0]))
        }
    }

    val logFunction = object : Function("log", 1) {
        override fun apply(vararg args: Double): Double {
            return log10(args[0])
        }
    }

    val lnFunction = object : Function("ln", 1) {
        override fun apply(vararg args: Double): Double {
            return ln(args[0])
        }
    }

    return try {
        val expr = ExpressionBuilder(expression)
            .function(sqrtFunction)
            .function(sinFunction)
            .function(cosFunction)
            .function(tanFunction)
            .function(logFunction)
            .function(lnFunction)
            .build()

        val resultValue = expr.evaluate()

        if (resultValue % 1.0 == 0.0)
            resultValue.toLong().toString()
        else
            String.format("%.8f", resultValue).trimEnd('0').trimEnd('.')
    } catch (e: Exception) {
        "Error"
    }
}