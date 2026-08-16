package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VijraCodeScreen(
    initialCode: String? = null,
    initialLanguage: String? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val defaultSnippets = mapOf(
        "Kotlin" to """// VijraCode Engine v2.4 (JVM JIT Optimized)
fun main() {
    val items = listOf("Aganivatra", "VijraCode", "Neural-Matrix")
    println("Initializing high-throughput stream pipeline:")
    items.forEachIndexed { i, item ->
        println("  [" + i + "] Optimized Node: " + item)
    }
    val latencyMs = calculateP99Latency(records = 150000)
    println("Execution completed with P99 latency: " + latencyMs + " ms")
}

fun calculateP99Latency(records: Int): Double {
    return (records * 0.000032).coerceAtLeast(0.85)
}""",
        "Python" to """# VijraCode Python Runtime v3.11
import time

def execute_neural_pass(vectors):
    print("Processing " + str(len(vectors)) + " multidimensional tensor vectors...")
    time.sleep(0.05)
    return sum(vectors) / len(vectors)

if __name__ == "__main__":
    data = [0.82, 0.94, 0.88, 0.99, 0.91]
    result = execute_neural_pass(data)
    print("Neural alignment score: " + str(result))
""",
        "JavaScript" to """// VijraCode V8 Ultra-Fast Worker
async function processAsyncStream() {
    console.log("Connecting to Aganivatra edge network...");
    const payload = { model: "Aganivatra-3.5", timestamp: Date.now() };
    console.log("Dispatched payload: " + JSON.stringify(payload));
    return { status: 200, latency: "14ms" };
}

processAsyncStream().then(res => console.log("Stream status: " + res.status));
"""
    )

    var selectedLanguage by remember { mutableStateOf(initialLanguage?.replaceFirstChar { it.uppercase() } ?: "Kotlin") }
    var codeContent by remember { mutableStateOf(initialCode ?: (defaultSnippets[selectedLanguage] ?: defaultSnippets["Kotlin"]!!)) }
    var consoleOutput by remember { mutableStateOf<String?>(null) }
    var isRunning by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("vijracode_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "VijraCode™",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF00D2FF).copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Engine", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0083A4))
                        }
                    }
                    Text(
                        text = "Integrated syntax & execution sandbox",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Run Button
            Button(
                onClick = {
                    isRunning = true
                    consoleOutput = "Compiling & executing in VijraCode isolated container...\n"
                    // Simulated run output
                    val simulatedLog = when (selectedLanguage) {
                        "Python" -> "Processing 5 multidimensional tensor vectors...\nNeural alignment score: 0.9080\n\nProcess finished with exit code 0"
                        "JavaScript" -> "Connecting to Aganivatra edge network...\nDispatched payload: {\"model\":\"Aganivatra-3.5\",\"timestamp\":${System.currentTimeMillis()}}\nStream status: 200\n\nProcess finished with exit code 0"
                        else -> "Initializing high-throughput stream pipeline:\n  [0] Optimized Node: Aganivatra\n  [1] Optimized Node: VijraCode\n  [2] Optimized Node: Neural-Matrix\nExecution completed with P99 latency: 4.80 ms\n\nProcess finished with exit code 0"
                    }
                    consoleOutput = "$consoleOutput$simulatedLog"
                    isRunning = false
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF16A34A),
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("run_code_button")
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Run", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Language Selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Kotlin", "Python", "JavaScript").forEach { lang ->
                FilterChip(
                    selected = selectedLanguage == lang,
                    onClick = {
                        selectedLanguage = lang
                        codeContent = defaultSnippets[lang] ?: ""
                        consoleOutput = null
                    },
                    label = { Text(lang, fontSize = 12.sp) },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0F172A),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Code Editor Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0F172A))
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Editor Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "main.${if (selectedLanguage == "Kotlin") "kt" else if (selectedLanguage == "Python") "py" else "js"}",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF94A3B8)
                    )

                    Row {
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(codeContent))
                                Toast.makeText(context, "Code copied", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color(0xFF94A3B8), modifier = Modifier.size(15.dp))
                        }
                        IconButton(
                            onClick = { codeContent = "" },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear", tint = Color(0xFF94A3B8), modifier = Modifier.size(15.dp))
                        }
                    }
                }

                // Editor Text Area
                OutlinedTextField(
                    value = codeContent,
                    onValueChange = { codeContent = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("code_editor_input"),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = Color(0xFFE2E8F0),
                        lineHeight = 20.sp
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF00D2FF)
                    )
                )
            }
        }

        // Terminal Output Console (if executed)
        if (consoleOutput != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF020617))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Execution Console", fontSize = 11.5.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Clear",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.clickable { consoleOutput = null }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = consoleOutput!!,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = Color(0xFF22C55E),
                        lineHeight = 17.sp,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}
