@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.example.ui

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import com.example.util.AppIcon
import com.example.util.AppIcons
import coil.compose.AsyncImage
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.R
import com.example.data.model.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt
import androidx.compose.foundation.ExperimentalFoundationApi
import java.io.File


// ------------------- MODAL: CONCILIAÇÃO DIÁRIA OBRIGATÓRIA (CONSOLIDADA) -------------------
@Composable
fun DailyClosureModal(
    wallets: List<Wallet>,
    settings: UserSettings,
    onIgnore: () -> Unit,
    onSubmit: (Int, Double) -> Unit
) {
    var realBalanceStr by remember { mutableStateOf("") }
    var showClosureCalculator by remember { mutableStateOf(false) }
    val idioma = settings.idioma
    val totalExpected = wallets.sumOf { it.saldoAtual }

    var showDenominationCounter by remember { mutableStateOf(false) }
    var count1000 by remember { mutableStateOf("") }
    var count500 by remember { mutableStateOf("") }
    var count200 by remember { mutableStateOf("") }
    var count100 by remember { mutableStateOf("") }
    var count50 by remember { mutableStateOf("") }
    var count20 by remember { mutableStateOf("") }
    var countCoins by remember { mutableStateOf("") }
    var discrepancyNote by remember { mutableStateOf("") }

    val totalFromDenominations = remember(count1000, count500, count200, count100, count50, count20, countCoins) {
        (count1000.toIntOrNull() ?: 0) * 1000.0 +
        (count500.toIntOrNull() ?: 0) * 500.0 +
        (count200.toIntOrNull() ?: 0) * 200.0 +
        (count100.toIntOrNull() ?: 0) * 100.0 +
        (count50.toIntOrNull() ?: 0) * 50.0 +
        (count20.toIntOrNull() ?: 0) * 20.0 +
        (countCoins.toDoubleOrNull() ?: 0.0)
    }

    Dialog(onDismissRequest = onIgnore) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (idioma == "PT") "Conciliação Consolidada" else "Consolidated Reconciliation",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (idioma == "PT") 
                        "Confirme o saldo real somado de todas as suas contas para conciliação diária:"
                        else 
                        "Confirm the total actual combined balance across all accounts for daily reconciliation:",
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Consolidated Details Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.AttachMoney, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        Text(
                            text = if (idioma == "PT") "Total de Todas as Contas" else "Total of All Accounts",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (idioma == "PT") 
                                "Saldo Esperado: ${String.format("%,.2f", totalExpected)} MZN"
                                else 
                                "Expected Balance: ${String.format("%,.2f", totalExpected)} MZN",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Denomination Counter Toggle Button
                OutlinedButton(
                    onClick = { showDenominationCounter = !showDenominationCounter },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (showDenominationCounter) 
                            (if (idioma == "PT") "Fechar Contador de Notas ▲" else "Hide Note Counter ▲")
                        else 
                            (if (idioma == "PT") "Contar Cédulas e Moedas ▼" else "Count Notes & Coins ▼"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (showDenominationCounter) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                if (idioma == "PT") "Contagem Física de Cédulas MZN:" else "Physical MZN Notes Count:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = count1000,
                                    onValueChange = { count1000 = it.filter { c -> c.isDigit() } },
                                    label = { Text("1000 MT") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = count500,
                                    onValueChange = { count500 = it.filter { c -> c.isDigit() } },
                                    label = { Text("500 MT") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = count200,
                                    onValueChange = { count200 = it.filter { c -> c.isDigit() } },
                                    label = { Text("200 MT") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = count100,
                                    onValueChange = { count100 = it.filter { c -> c.isDigit() } },
                                    label = { Text("100 MT") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = count50,
                                    onValueChange = { count50 = it.filter { c -> c.isDigit() } },
                                    label = { Text("50 MT") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = count20,
                                    onValueChange = { count20 = it.filter { c -> c.isDigit() } },
                                    label = { Text("20 MT") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            OutlinedTextField(
                                value = countCoins,
                                onValueChange = { countCoins = sanitizeDoubleInput(countCoins, it) },
                                label = { Text(if (idioma == "PT") "Moedas e Trocos (MZN)" else "Coins & Small Change (MZN)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    realBalanceStr = String.format(java.util.Locale.US, "%.2f", totalFromDenominations)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (idioma == "PT") "Aplicar Total das Cédulas (${String.format("%,.2f", totalFromDenominations)} MZN)" else "Apply Total Notes (${String.format("%,.2f", totalFromDenominations)} MZN)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = realBalanceStr,
                    onValueChange = { realBalanceStr = sanitizeDoubleInput(realBalanceStr, it) },
                    label = { Text(if (idioma == "PT") "Saldo Real Total (MZN)" else "Total Actual Balance (MZN)") },
                    placeholder = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("closure_real_input"),
                    trailingIcon = {
                        IconButton(onClick = { showClosureCalculator = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = if (idioma == "PT") "Calculadora" else "Calculator",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )

                // Motivos Frequentes de Discrepância / Quebra de Caixa
                val calculatedDiff = (realBalanceStr.toDoubleOrNull() ?: 0.0) - totalExpected
                if (Math.abs(calculatedDiff) > 0.01) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (idioma == "PT") "Justificação da Discrepância (${String.format("%+,.2f", calculatedDiff)} MZN):" else "Discrepancy Justification (${String.format("%+,.2f", calculatedDiff)} MZN):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(listOf("Taxa Agente M-Pesa", "Troco Esquecido", "Tarifa de Levantamento", "Diferença Arredondamento", "Sem Discrepância")) { reason ->
                                FilterChip(
                                    selected = discrepancyNote == reason,
                                    onClick = { discrepancyNote = reason },
                                    label = { Text(reason, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }

                if (showClosureCalculator) {
                    CalculatorDialog(
                        initialValue = realBalanceStr,
                        idioma = idioma,
                        onDismiss = { showClosureCalculator = false },
                        onConfirm = { result ->
                            realBalanceStr = result
                            showClosureCalculator = false
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onIgnore,
                        modifier = Modifier.weight(1f).testTag("closure_ignore_button")
                    ) {
                        Text(if (idioma == "PT") "Ignorar" else "Ignore")
                    }
                    Button(
                        onClick = {
                            val realVal = realBalanceStr.toDoubleOrNull() ?: 0.0
                            onSubmit(0, realVal) // 0 signals consolidated sum closure
                        },
                        modifier = Modifier.weight(1f).testTag("closure_submit_button")
                    ) {
                        Text(if (idioma == "PT") "Confirmar" else "Confirm")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditGoalDialog(
    goal: FinancialGoal,
    categories: List<Category>,
    settings: UserSettings,
    onDismiss: () -> Unit,
    onConfirm: (FinancialGoal) -> Unit
) {
    var nome by remember { mutableStateOf(goal.nome) }
    var valorObjetivoStr by remember { mutableStateOf(goal.valorObjetivo.toString()) }
    var selectedCategory by remember { mutableStateOf(categories.find { it.id == goal.categoriaId }) }
    var categoryDropdownOpen by remember { mutableStateOf(false) }
    var selectedGoalDateMs by remember { mutableStateOf(goal.dataLimite) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(if (settings.idioma == "PT") "Editar Meta" else "Edit Goal", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text(if (settings.idioma == "PT") "Nome da Meta" else "Goal Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = valorObjetivoStr,
                    onValueChange = { valorObjetivoStr = it },
                    label = { Text(if (settings.idioma == "PT") "Valor Objetivo" else "Target Value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category selector
                Box {
                    OutlinedButton(
                        onClick = { categoryDropdownOpen = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedCategory?.let { Translator.getLocalizedCategoryName(it.nome, settings.idioma) } ?: (if (settings.idioma == "PT") "Selecionar Categoria" else "Select Category"))
                    }
                    DropdownMenu(
                        expanded = categoryDropdownOpen,
                        onDismissRequest = { categoryDropdownOpen = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        AppIcon(iconKey = cat.icone, modifier = Modifier.size(16.dp))
                                        Text(Translator.getLocalizedCategoryName(cat.nome, settings.idioma))
                                    }
                                },
                                onClick = {
                                    selectedCategory = cat
                                    categoryDropdownOpen = false
                                }
                            )
                        }
                    }
                }

                // Date Picker for goal limit
                val context = LocalContext.current
                val isPt = settings.idioma == "PT"
                val pickerLocale = if (isPt) java.util.Locale.forLanguageTag("pt-PT") else java.util.Locale.US
                java.util.Locale.setDefault(pickerLocale)
                val pickerConfig = android.content.res.Configuration(context.resources.configuration).apply {
                    setLocale(pickerLocale)
                }
                val localizedContext = context.createConfigurationContext(pickerConfig)
                val calendar = java.util.Calendar.getInstance().apply {
                    timeInMillis = selectedGoalDateMs
                }
                val datePickerDialog = android.app.DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val selectedCal = java.util.Calendar.getInstance().apply {
                            set(java.util.Calendar.YEAR, year)
                            set(java.util.Calendar.MONTH, month)
                            set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                            set(java.util.Calendar.HOUR_OF_DAY, 23)
                            set(java.util.Calendar.MINUTE, 59)
                            set(java.util.Calendar.SECOND, 59)
                        }
                        selectedGoalDateMs = selectedCal.timeInMillis
                    },
                    calendar.get(java.util.Calendar.YEAR),
                    calendar.get(java.util.Calendar.MONTH),
                    calendar.get(java.util.Calendar.DAY_OF_MONTH)
                )

                val displayDateStr = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(selectedGoalDateMs))

                OutlinedButton(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Rounded.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (settings.idioma == "PT") "Prazo: $displayDateStr" else "Due Date: $displayDateStr")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (settings.idioma == "PT") "Cancelar" else "Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val valor = valorObjetivoStr.toDoubleOrNull() ?: goal.valorObjetivo
                            if (nome.isNotBlank()) {
                                val updated = goal.copy(
                                    nome = nome,
                                    valorObjetivo = valor,
                                    categoriaId = selectedCategory?.id ?: goal.categoriaId,
                                    dataLimite = selectedGoalDateMs
                                )
                                onConfirm(updated)
                                onDismiss()
                            }
                        }
                    ) {
                        Text(if (settings.idioma == "PT") "Guardar" else "Save")
                    }
                }
            }
        }
    }
}

@Composable
fun FinancialMetricsPillarsCard(
    idioma: String,
    incomes: Double,
    expenses: Double,
    formatter: java.text.DecimalFormat
) {
    val net = incomes + expenses
    val isPositive = net >= 0.0
    var showExplanationDialog by remember { mutableStateOf<String?>(null) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Pillar 1: Incomes
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    showExplanationDialog = if (idioma == "PT")
                        "Receitas Previstas: Soma de todas as entradas fixas recorrentes, receitas pontuais agendadas e recebimentos no período selecionado."
                    else
                        "Projected Incomes: Sum of recurring fixed income, scheduled one-time incomes, and receipts for the selected period."
                },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            border = BorderStroke(1.dp, Color(0xFFA5D6A7)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (idioma == "PT") "Receitas" else "Income",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                }
                Text(
                    text = "+${formatter.format(incomes)} MT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = if (idioma == "PT") "Previsto/Recebido" else "Expected/Paid",
                    fontSize = 9.sp,
                    color = Color(0xFF388E3C)
                )
            }
        }

        // Pillar 2: Expenses
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    showExplanationDialog = if (idioma == "PT")
                        "Despesas Previstas: Soma das despesas recorrentes, faturas de assinaturas, obrigações de empréstimos e saídas agendadas."
                    else
                        "Projected Expenses: Sum of recurring expenses, subscription bills, loan installments, and scheduled payouts."
                },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
            border = BorderStroke(1.dp, Color(0xFFEF9A9A)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingDown,
                        contentDescription = null,
                        tint = Color(0xFFC62828),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (idioma == "PT") "Despesas" else "Expense",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB71C1C)
                    )
                }
                Text(
                    text = "-${formatter.format(Math.abs(expenses))} MT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFC62828)
                )
                Text(
                    text = if (idioma == "PT") "Previsto/Pago" else "Expected/Paid",
                    fontSize = 9.sp,
                    color = Color(0xFFD32F2F)
                )
            }
        }

        // Pillar 3: Net Balance
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    showExplanationDialog = if (idioma == "PT")
                        "Saldo Líquido = Receitas Total - Despesas Total. Representa o fluxo de caixa esperado no período selecionado."
                    else
                        "Net Balance = Total Incomes - Total Expenses. Represents expected net cashflow in the selected period."
                },
            colors = CardDefaults.cardColors(containerColor = if (isPositive) Color(0xFFE0F2F1) else Color(0xFFFFF3E0)),
            border = BorderStroke(1.dp, if (isPositive) Color(0xFF80CBC4) else Color(0xFFFFCC80)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = if (isPositive) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = if (isPositive) Color(0xFF00695C) else Color(0xFFE65100),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (idioma == "PT") "Saldo Líq." else "Net Bal.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPositive) Color(0xFF004D40) else Color(0xFFE65100)
                    )
                }
                Text(
                    text = "${if (net > 0) "+" else ""}${formatter.format(net)} MT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isPositive) Color(0xFF00695C) else Color(0xFFD84315)
                )
                Text(
                    text = if (isPositive) (if (idioma == "PT") "Superávit" else "Surplus") else (if (idioma == "PT") "Atenção" else "Deficit"),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPositive) Color(0xFF00796B) else Color(0xFFEF6C00)
                )
            }
        }
    }

    if (showExplanationDialog != null) {
        AlertDialog(
            onDismissRequest = { showExplanationDialog = null },
            title = {
                Text(if (idioma == "PT") "Explicação do Cálculo" else "Calculation Explanation", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Text(showExplanationDialog ?: "", fontSize = 13.sp)
            },
            confirmButton = {
                TextButton(onClick = { showExplanationDialog = null }) {
                    Text(if (idioma == "PT") "Entendido" else "Got it")
                }
            }
        )
    }
}

// ------------------- TELA AUXILIAR: DIALOG DE PROJEÇÃO DE FLUXO FUTURO -------------------
enum class CalendarZoomLevel {
    WEEK, MONTH, YEAR, AGENDA
}

@Composable
fun FutureFlowCalendarDialog(
    idioma: String,
    currentBalance: Double,
    rawTransactions: List<Transaction>,
    groupedLoans: List<com.example.domain.usecases.GroupedLoan>,
    goals: List<com.example.data.model.FinancialGoal>,
    viewModel: MainViewModel? = null,
    wallets: List<Wallet> = emptyList(),
    categories: List<Category> = emptyList(),
    subscriptions: List<com.example.data.model.Subscription> = emptyList(),
    onDismiss: () -> Unit
) {
    val subscriptionsState = viewModel?.subscriptions?.collectAsStateWithLifecycle(initialValue = subscriptions)
    val activeSubscriptions = remember(subscriptionsState?.value, subscriptions) {
        (subscriptionsState?.value ?: subscriptions).filter { it.ativa }
    }

    val todayCal = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    var zoomLevel by remember { mutableStateOf(CalendarZoomLevel.MONTH) }
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var viewedDate by remember { mutableStateOf(Calendar.getInstance()) }

    val formatter = remember { java.text.DecimalFormat("#,##0.00") }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val viewedYear = viewedDate.get(Calendar.YEAR)
    val viewedMonth = viewedDate.get(Calendar.MONTH)

    // Precalculate balances for the entire viewed year to make the UI ultra-responsive (O(1) lookups)
    val yearProjectionCache = remember(viewedYear, currentBalance, rawTransactions, groupedLoans) {
        val cache = mutableMapOf<String, Double>()
        val iter = Calendar.getInstance().apply {
            timeInMillis = todayCal.timeInMillis
        }
        val endOfYearCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, viewedYear)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 31)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }

        var tempBalance = currentBalance
        val keyToday = "${iter.get(Calendar.YEAR)}-${iter.get(Calendar.MONTH)}-${iter.get(Calendar.DAY_OF_MONTH)}"
        cache[keyToday] = tempBalance

        if (viewedYear < iter.get(Calendar.YEAR)) {
            // No simulation needed for past years
        } else {
            if (viewedYear == iter.get(Calendar.YEAR)) {
                val pastIter = Calendar.getInstance().apply {
                    set(Calendar.YEAR, viewedYear)
                    set(Calendar.MONTH, Calendar.JANUARY)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                while (pastIter.before(iter)) {
                    val k = "${pastIter.get(Calendar.YEAR)}-${pastIter.get(Calendar.MONTH)}-${pastIter.get(Calendar.DAY_OF_MONTH)}"
                    cache[k] = currentBalance
                    pastIter.add(Calendar.DAY_OF_MONTH, 1)
                }
            }

            // Active Subscriptions for recurring expense projections
            // And recurring income/injections from transactions
            val recurringIncomes = rawTransactions
                .filter { it.recorrente && it.tipo != "Despesa" }

            // Future one-off transactions
            val futureOneOffs = rawTransactions
                .filter { !it.recorrente && it.data >= todayCal.timeInMillis }

            var steps = 0
            while (iter.before(endOfYearCal) && steps < 1000) {
                iter.add(Calendar.DAY_OF_MONTH, 1)
                steps++

                val y = iter.get(Calendar.YEAR)
                val m = iter.get(Calendar.MONTH)
                val d = iter.get(Calendar.DAY_OF_MONTH)

                // 1. Active Subscriptions (Single source of truth for recurring expenses)
                activeSubscriptions.forEach { sub ->
                    if (sub.diaCobranca == d) {
                        tempBalance -= sub.valor
                    }
                }

                // 2. Recurring Income
                recurringIncomes.forEach { t ->
                    val tCal = Calendar.getInstance().apply { timeInMillis = t.data }
                    if (tCal.get(Calendar.DAY_OF_MONTH) == d) {
                        tempBalance += t.valor
                    }
                }

                // 3. Future One-off Transactions
                futureOneOffs.forEach { t ->
                    val tCal = Calendar.getInstance().apply { timeInMillis = t.data }
                    if (tCal.get(Calendar.YEAR) == y &&
                        tCal.get(Calendar.MONTH) == m &&
                        tCal.get(Calendar.DAY_OF_MONTH) == d
                    ) {
                        val amt = if (t.tipo == "Despesa") -t.valor else t.valor
                        tempBalance += amt
                    }
                }

                // 3. Loans
                groupedLoans.forEach { g ->
                    g.installments.forEach { inst ->
                        val instCal = Calendar.getInstance().apply { timeInMillis = inst.dueDate }
                        if (instCal.get(Calendar.YEAR) == y &&
                            instCal.get(Calendar.MONTH) == m &&
                            instCal.get(Calendar.DAY_OF_MONTH) == d
                        ) {
                            tempBalance -= inst.remainingBalance
                        }
                    }
                }

                if (y == viewedYear) {
                    val k = "$y-$m-$d"
                    cache[k] = tempBalance
                }
            }
        }
        cache
    }

    fun getBalanceForDate(year: Int, month: Int, day: Int): Double {
        val targetCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (targetCal.before(todayCal)) {
            return currentBalance
        }

        val key = "$year-$month-$day"
        return yearProjectionCache[key] ?: currentBalance
    }

    fun getDailyEvents(year: Int, month: Int, day: Int): List<Pair<String, Double>> {
        val dayCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (dayCal.before(todayCal)) {
            val pastEvents = mutableListOf<Pair<String, Double>>()
            rawTransactions.forEach { t ->
                val tCal = Calendar.getInstance().apply { timeInMillis = t.data }
                if (tCal.get(Calendar.YEAR) == year &&
                    tCal.get(Calendar.MONTH) == month &&
                    tCal.get(Calendar.DAY_OF_MONTH) == day
                ) {
                    val amt = if (t.tipo == "Despesa") -t.valor else t.valor
                    pastEvents.add(Pair(t.descricao, amt))
                }
            }
            return pastEvents
        }
        val events = mutableListOf<Pair<String, Double>>()
        val targetTime = dayCal.timeInMillis

        // Active Subscriptions
        activeSubscriptions.forEach { sub ->
            if (sub.diaCobranca == day) {
                events.add(Pair(sub.nome, -sub.valor))
            }
        }

        // Recurring Income
        rawTransactions.filter { it.recorrente && it.tipo != "Despesa" }.forEach { t ->
            val tCal = Calendar.getInstance().apply { timeInMillis = t.data }
            if (tCal.get(Calendar.DAY_OF_MONTH) == day) {
                events.add(Pair(t.descricao, t.valor))
            }
        }

        // Future one-offs
        rawTransactions.filter { !it.recorrente && it.data >= todayCal.timeInMillis }.forEach { t ->
            val tCal = Calendar.getInstance().apply { timeInMillis = t.data }
            if (tCal.get(Calendar.YEAR) == year &&
                tCal.get(Calendar.MONTH) == month &&
                tCal.get(Calendar.DAY_OF_MONTH) == day
            ) {
                val amt = if (t.tipo == "Despesa") -t.valor else t.valor
                events.add(Pair(t.descricao, amt))
            }
        }

        groupedLoans.forEach { g ->
            g.installments.forEach { inst ->
                val instCal = Calendar.getInstance().apply { timeInMillis = inst.dueDate }
                if (instCal.get(Calendar.YEAR) == year &&
                    instCal.get(Calendar.MONTH) == month &&
                    instCal.get(Calendar.DAY_OF_MONTH) == day
                ) {
                    events.add(Pair("${if (idioma == "PT") "Parc. Empréstimo" else "Loan Inst."}: ${g.loan.counterparty}", -inst.remainingBalance))
                }
            }
        }
        return events
    }

    // Precalculate yearly & monthly projection flows (optimized O(N) over days)
    val yearlyForecastIncomesAndExpenses = remember(viewedYear, rawTransactions, groupedLoans) {
        var incomes = 0.0
        var expenses = 0.0
        val yearIter = Calendar.getInstance().apply {
            set(Calendar.YEAR, viewedYear)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endOfYearIter = Calendar.getInstance().apply {
            set(Calendar.YEAR, viewedYear)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 31)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        while (!yearIter.after(endOfYearIter)) {
            val evs = getDailyEvents(yearIter.get(Calendar.YEAR), yearIter.get(Calendar.MONTH), yearIter.get(Calendar.DAY_OF_MONTH))
            evs.forEach { (_, amt) ->
                if (amt > 0) incomes += amt else expenses += amt
            }
            yearIter.add(Calendar.DAY_OF_MONTH, 1)
        }
        Pair(incomes, expenses)
    }
    val yearlyIncomes = yearlyForecastIncomesAndExpenses.first
    val yearlyExpenses = yearlyForecastIncomesAndExpenses.second

    val monthlyForecastIncomesAndExpenses = remember(viewedYear, viewedMonth, rawTransactions, groupedLoans) {
        var incomes = 0.0
        var expenses = 0.0
        val maxDays = viewedDate.getActualMaximum(Calendar.DAY_OF_MONTH)
        val monthIter = (viewedDate.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endOfMonthIter = (viewedDate.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, maxDays)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        while (!monthIter.after(endOfMonthIter)) {
            val evs = getDailyEvents(monthIter.get(Calendar.YEAR), monthIter.get(Calendar.MONTH), monthIter.get(Calendar.DAY_OF_MONTH))
            evs.forEach { (_, amt) ->
                if (amt > 0) incomes += amt else expenses += amt
            }
            monthIter.add(Calendar.DAY_OF_MONTH, 1)
        }
        Pair(incomes, expenses)
    }
    val monthlyIncomes = monthlyForecastIncomesAndExpenses.first
    val monthlyExpenses = monthlyForecastIncomesAndExpenses.second

    // Goals queries
    val goalsInYear = remember(goals, viewedYear) {
        goals.filter { g ->
            val gCal = Calendar.getInstance().apply { timeInMillis = g.dataLimite }
            gCal.get(Calendar.YEAR) == viewedYear
        }
    }

    val goalsInMonth = remember(goalsInYear, viewedMonth) {
        goalsInYear.filter { g ->
            val gCal = Calendar.getInstance().apply { timeInMillis = g.dataLimite }
            gCal.get(Calendar.MONTH) == viewedMonth
        }
    }

    val firstDayOfWeek = if (idioma == "PT") Calendar.MONDAY else Calendar.SUNDAY
    val weekDaysList = remember(viewedDate) {
        val list = mutableListOf<Calendar>()
        val startCal = (viewedDate.clone() as Calendar).apply {
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        }
        for (i in 0..6) {
            list.add(startCal.clone() as Calendar)
            startCal.add(Calendar.DAY_OF_MONTH, 1)
        }
        list
    }

    val goalsInWeek = remember(goalsInYear, weekDaysList) {
        val startMs = weekDaysList.first().timeInMillis
        val endMs = weekDaysList.last().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis
        goalsInYear.filter { g ->
            g.dataLimite in startMs..endMs
        }
    }

    val scope = rememberCoroutineScope()
    var isGestureCooldown by remember { mutableStateOf(false) }

    val zoomGestureModifier = Modifier.pointerInput(Unit) {
        detectTransformGestures { _, pan, zoom, _ ->
            if (isGestureCooldown) return@detectTransformGestures

            val isPinch = Math.abs(zoom - 1f) > 0.01f
            if (isPinch) {
                if (zoom > 1.05f) { // Pinch out -> Zoom in (YEAR -> MONTH -> WEEK)
                    val oldLevel = zoomLevel
                    zoomLevel = when (zoomLevel) {
                        CalendarZoomLevel.YEAR -> CalendarZoomLevel.MONTH
                        CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> CalendarZoomLevel.WEEK
                        CalendarZoomLevel.WEEK -> CalendarZoomLevel.WEEK
                    }
                    if (oldLevel != zoomLevel) {
                        isGestureCooldown = true
                        scope.launch {
                            delay(400)
                            isGestureCooldown = false
                        }
                    }
                } else if (zoom < 0.95f) { // Pinch in -> Zoom out (WEEK -> MONTH -> YEAR)
                    val oldLevel = zoomLevel
                    zoomLevel = when (zoomLevel) {
                        CalendarZoomLevel.WEEK -> CalendarZoomLevel.MONTH
                        CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> CalendarZoomLevel.YEAR
                        CalendarZoomLevel.YEAR -> CalendarZoomLevel.YEAR
                    }
                    if (oldLevel != zoomLevel) {
                        isGestureCooldown = true
                        scope.launch {
                            delay(400)
                            isGestureCooldown = false
                        }
                    }
                }
            } else {
                // Check horizontal swipe gesture (Swiping left advances time, Swiping right goes back)
                if (Math.abs(pan.x) > 35f) {
                    if (pan.x > 35f) { // Swipe Right -> Go to Previous Period
                        viewedDate = when (zoomLevel) {
                            CalendarZoomLevel.WEEK -> (viewedDate.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -1) }
                            CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> (viewedDate.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                            CalendarZoomLevel.YEAR -> (viewedDate.clone() as Calendar).apply { add(Calendar.YEAR, -1) }
                        }
                    } else { // Swipe Left -> Go to Next Period
                        viewedDate = when (zoomLevel) {
                            CalendarZoomLevel.WEEK -> (viewedDate.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, 1) }
                            CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> (viewedDate.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                            CalendarZoomLevel.YEAR -> (viewedDate.clone() as Calendar).apply { add(Calendar.YEAR, 1) }
                        }
                    }
                    isGestureCooldown = true
                    scope.launch {
                        delay(400)
                        isGestureCooldown = false
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .then(zoomGestureModifier),
            shape = androidx.compose.ui.graphics.RectangleShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with custom title, navigation arrows, & close button
                val historyMonths = remember(rawTransactions) {
                    if (rawTransactions.isEmpty()) 0
                    else {
                        val minTime = rawTransactions.minOf { it.data }
                        val diffMs = (System.currentTimeMillis() - minTime).coerceAtLeast(0L)
                        (diffMs / (30L * 24 * 60 * 60 * 1000)).toInt()
                    }
                }
                val confidenceText = if (historyMonths < 2) {
                    if (idioma == "PT") "Confiança: Moderada (< 2 meses histórico)" else "Confidence: Moderate (< 2 mos history)"
                } else {
                    if (idioma == "PT") "Confiança: Alta ($historyMonths meses histórico)" else "Confidence: High ($historyMonths mos history)"
                }
                val confidenceColor = if (historyMonths < 2) Color(0xFFF59E0B) else Color(0xFF10B981)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (idioma == "PT") "Calendário de Projeções" else "Projection Calendar",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = confidenceColor.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, confidenceColor.copy(alpha = 0.3f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(confidenceColor))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(confidenceText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = confidenceColor)
                            }
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    viewedDate = when (zoomLevel) {
                                        CalendarZoomLevel.WEEK -> (viewedDate.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -1) }
                                        CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> (viewedDate.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                                        CalendarZoomLevel.YEAR -> (viewedDate.clone() as Calendar).apply { add(Calendar.YEAR, -1) }
                                    }
                                },
                                modifier = Modifier.size(28.dp).testTag("cal_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack, 
                                    contentDescription = "Prev", 
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Text(
                                text = when (zoomLevel) {
                                    CalendarZoomLevel.YEAR -> "$viewedYear"
                                    CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> {
                                        val monthName = viewedDate.getDisplayName(Calendar.MONTH, Calendar.LONG, java.util.Locale.forLanguageTag("pt-MZ")) ?: ""
                                        "${monthName.uppercase()} $viewedYear"
                                    }
                                    CalendarZoomLevel.WEEK -> {
                                        val startStr = SimpleDateFormat("dd/MM", Locale.getDefault()).format(weekDaysList.first().time)
                                        val endStr = SimpleDateFormat("dd/MM", Locale.getDefault()).format(weekDaysList.last().time)
                                        "$startStr - $endStr ($viewedYear)"
                                    }
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            
                            IconButton(
                                onClick = {
                                    viewedDate = when (zoomLevel) {
                                        CalendarZoomLevel.WEEK -> (viewedDate.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, 1) }
                                        CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> (viewedDate.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                                        CalendarZoomLevel.YEAR -> (viewedDate.clone() as Calendar).apply { add(Calendar.YEAR, 1) }
                                    }
                                },
                                modifier = Modifier.size(28.dp).testTag("cal_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward, 
                                    contentDescription = "Next", 
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    IconButton(
                        modifier = Modifier.testTag("close_calendar_button"),
                        onClick = onDismiss
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // Modern indicator badge for active zoom & explanatory hint
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Hint",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (idioma == "PT") "Toque nas abas • Deslize lateralmente para navegar" else "Tap tabs • Swipe sideways to navigate",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    // Clickable Zoom Level select Chips for dual control (gestures + tap)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            CalendarZoomLevel.WEEK to (if (idioma == "PT") "Semana" else "Week"),
                            CalendarZoomLevel.MONTH to (if (idioma == "PT") "Mês" else "Month"),
                            CalendarZoomLevel.AGENDA to (if (idioma == "PT") "Agenda" else "Agenda"),
                            CalendarZoomLevel.YEAR to (if (idioma == "PT") "Ano" else "Year")
                        ).forEach { (level, label) ->
                            val isSelected = zoomLevel == level
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                    )
                                    .clickable { zoomLevel = level }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                // 1. Quick Jump Date Filters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (idioma == "PT") "Atalhos:" else "Jumps:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    
                    // Jump to Today
                    AssistChip(
                        onClick = {
                            viewedDate = Calendar.getInstance()
                            selectedDate = Calendar.getInstance()
                        },
                        label = { Text(if (idioma == "PT") "Hoje" else "Today") },
                        shape = RoundedCornerShape(8.dp),
                        leadingIcon = {
                            Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(12.dp))
                        }
                    )

                    // Jump to Next Month
                    AssistChip(
                        onClick = {
                            viewedDate = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }
                            selectedDate = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }
                        },
                        label = { Text(if (idioma == "PT") "Próx. Mês" else "Next Month") },
                        shape = RoundedCornerShape(8.dp)
                    )

                    // Jump to End of Year
                    AssistChip(
                        onClick = {
                            viewedDate = Calendar.getInstance().apply { set(Calendar.MONTH, Calendar.DECEMBER); set(Calendar.DAY_OF_MONTH, 31) }
                            selectedDate = Calendar.getInstance().apply { set(Calendar.MONTH, Calendar.DECEMBER); set(Calendar.DAY_OF_MONTH, 31) }
                        },
                        label = { Text(if (idioma == "PT") "Fim do Ano" else "Year-End") },
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // 2. Interactive & Comprehensive Legend Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF00E676)))
                        Text(text = if (idioma == "PT") "Entrada" else "Income", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFF5252)))
                        Text(text = if (idioma == "PT") "Saída" else "Expense", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF9C27B0)))
                        Text(text = if (idioma == "PT") "Empréstimo" else "Loan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Rounded.Repeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(11.dp))
                        Text(text = if (idioma == "PT") "Recorrente" else "Recurring", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(11.dp))
                        Text(text = if (idioma == "PT") "Metas" else "Goals", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)).border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp)))
                        Text(text = if (idioma == "PT") "Hoje" else "Today", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // 3 Pilar Cards Dashboard (Receitas, Despesas, Saldo Líquido do Período)
                val periodIncomes = when (zoomLevel) {
                    CalendarZoomLevel.YEAR -> yearlyIncomes
                    CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> monthlyIncomes
                    CalendarZoomLevel.WEEK -> {
                        var inc = 0.0
                        weekDaysList.forEach { cItem ->
                            getDailyEvents(cItem.get(Calendar.YEAR), cItem.get(Calendar.MONTH), cItem.get(Calendar.DAY_OF_MONTH)).forEach { (_, amt) ->
                                if (amt > 0) inc += amt
                            }
                        }
                        inc
                    }
                }
                val periodExpenses = when (zoomLevel) {
                    CalendarZoomLevel.YEAR -> yearlyExpenses
                    CalendarZoomLevel.MONTH, CalendarZoomLevel.AGENDA -> monthlyExpenses
                    CalendarZoomLevel.WEEK -> {
                        var exp = 0.0
                        weekDaysList.forEach { cItem ->
                            getDailyEvents(cItem.get(Calendar.YEAR), cItem.get(Calendar.MONTH), cItem.get(Calendar.DAY_OF_MONTH)).forEach { (_, amt) ->
                                if (amt < 0) exp += amt
                            }
                        }
                        exp
                    }
                }

                FinancialMetricsPillarsCard(
                    idioma = idioma,
                    incomes = periodIncomes,
                    expenses = periodExpenses,
                    formatter = formatter
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                // Smooth Crossfade transition for each zoom level layout
                Crossfade(
                    targetState = zoomLevel,
                    label = "CalendarZoomTransition"
                ) { currentZoom ->
                    when (currentZoom) {
                        CalendarZoomLevel.YEAR -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Spacer(modifier = Modifier.height(4.dp))

                                // 3x4 grid of months
                                val monthsList = if (idioma == "PT") {
                                    listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")
                                } else {
                                    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (row in 0..3) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            for (col in 0..2) {
                                                val monthIdx = row * 3 + col
                                                val monthName = monthsList[monthIdx]
                                                val isCurrentMonth = Calendar.getInstance().get(Calendar.MONTH) == monthIdx && Calendar.getInstance().get(Calendar.YEAR) == viewedYear

                                                // Check goals for this specific month
                                                val monthGoals = goalsInYear.filter { g ->
                                                    val gCal = Calendar.getInstance().apply { timeInMillis = g.dataLimite }
                                                    gCal.get(Calendar.MONTH) == monthIdx
                                                }

                                                Card(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(68.dp)
                                                        .clickable {
                                                            viewedDate = (viewedDate.clone() as Calendar).apply { set(Calendar.MONTH, monthIdx) }
                                                            zoomLevel = CalendarZoomLevel.MONTH
                                                        },
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (isCurrentMonth) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                    ),
                                                    border = if (isCurrentMonth) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Text(
                                                            text = monthName,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        if (monthGoals.isNotEmpty()) {
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Star,
                                                                    contentDescription = "Goals count",
                                                                    tint = Color(0xFFFFB300),
                                                                    modifier = Modifier.size(12.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(2.dp))
                                                                Text(
                                                                    text = monthGoals.size.toString(),
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFFFFB300)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Year Summary details (previsões anuais e metas)
                                val yearEndBalance = getBalanceForDate(viewedYear, Calendar.DECEMBER, 31)
                                val minProjectedBalanceInYear = yearProjectionCache.values.minOrNull() ?: currentBalance
                                val isYearHealthy = minProjectedBalanceInYear >= 0.0

                                // Health Status Header Badge for Year View
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isYearHealthy) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, (if (isYearHealthy) Color(0xFF2E7D32) else Color(0xFFC62828)).copy(alpha = 0.15f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isYearHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = if (isYearHealthy) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (isYearHealthy) {
                                                    if (idioma == "PT") "Previsão Anual Saudável" else "Healthy Annual Forecast"
                                                } else {
                                                    if (idioma == "PT") "Atenção ao Caixa Mínimo" else "Cash Flow Warning"
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (isYearHealthy) Color(0xFF2E7D32) else Color(0xFFC62828)
                                            )
                                            Text(
                                                text = if (isYearHealthy) {
                                                    if (idioma == "PT") "Nenhum saldo negativo previsto para o ano de $viewedYear." else "No negative balances projected for $viewedYear."
                                                } else {
                                                    if (idioma == "PT") "Saldo mínimo projetado de ${formatter.format(minProjectedBalanceInYear)} MZN detectado!" else "Minimum projected balance of ${formatter.format(minProjectedBalanceInYear)} MZN detected!"
                                                },
                                                fontSize = 10.5.sp,
                                                color = if (isYearHealthy) Color(0xFF2E7D32).copy(alpha = 0.8f) else Color(0xFFC62828).copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (idioma == "PT") "Resumo de Previsão Anual ($viewedYear)" else "Annual Forecast Summary ($viewedYear)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Saldo Previsto no Final do Ano:" else "Projected Balance at Year-End:", fontSize = 12.sp)
                                            Text(
                                                text = "${formatter.format(yearEndBalance)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (yearEndBalance >= 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Entradas Previstas no Ano:" else "Projected Yearly Incomes:", fontSize = 12.sp)
                                            Text(
                                                text = "+${formatter.format(yearlyIncomes)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF00E676)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Saídas Previstas no Ano:" else "Projected Yearly Expenses:", fontSize = 12.sp)
                                            Text(
                                                text = "-${formatter.format(Math.abs(yearlyExpenses))} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFFFF5252)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Metas para o Ano Inteiro:" else "Total Year Goals:", fontSize = 12.sp)
                                            Text(
                                                text = "${goalsInYear.size} ${if (idioma == "PT") "meta(s)" else "goal(s)"}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (goalsInYear.isNotEmpty()) {
                                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                            Text(if (idioma == "PT") "Metas Ativas do Ano:" else "Active Goals of the Year:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            goalsInYear.forEach { goal ->
                                                GoalProgressBar(goal = goal, idioma = idioma)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CalendarZoomLevel.MONTH -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Spacer(modifier = Modifier.height(4.dp))

                                // Weekday labels
                                val weekdays = if (idioma == "PT") {
                                    listOf("D", "S", "T", "Q", "Q", "S", "S")
                                } else {
                                    listOf("S", "M", "T", "W", "T", "F", "S")
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    weekdays.forEach { dayLabel ->
                                        Text(
                                            text = dayLabel,
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Center,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                        )
                                    }
                                }

                                // 35 or 42 day month grid
                                val firstDayOfMonthCal = Calendar.getInstance().apply {
                                    timeInMillis = viewedDate.timeInMillis
                                    set(Calendar.DAY_OF_MONTH, 1)
                                }
                                val startDayOfWeek = firstDayOfMonthCal.get(Calendar.DAY_OF_WEEK) - 1
                                val maxDays = viewedDate.getActualMaximum(Calendar.DAY_OF_MONTH)

                                var currentDayNum = 1
                                for (row in 0..5) {
                                    if (currentDayNum > maxDays) break
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        for (col in 0..6) {
                                            val isPlaceholder = (row == 0 && col < startDayOfWeek) || currentDayNum > maxDays
                                            if (isPlaceholder) {
                                                Box(modifier = Modifier.weight(1f))
                                            } else {
                                                val dayVal = currentDayNum
                                                val isSelected = selectedDate.get(Calendar.DAY_OF_MONTH) == dayVal && selectedDate.get(Calendar.MONTH) == viewedMonth && selectedDate.get(Calendar.YEAR) == viewedYear
                                                val isToday = dayVal == Calendar.getInstance().get(Calendar.DAY_OF_MONTH) && viewedMonth == Calendar.getInstance().get(Calendar.MONTH) && viewedYear == Calendar.getInstance().get(Calendar.YEAR)

                                                // Events & goals for this specific day
                                                val hasEvent = getDailyEvents(viewedYear, viewedMonth, dayVal).isNotEmpty()
                                                val dayGoals = goalsInMonth.filter { g ->
                                                    val gCal = Calendar.getInstance().apply { timeInMillis = g.dataLimite }
                                                    gCal.get(Calendar.DAY_OF_MONTH) == dayVal
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .padding(2.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            when {
                                                                isSelected -> MaterialTheme.colorScheme.primary
                                                                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                                                hasEvent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                                                else -> Color.Transparent
                                                            }
                                                        )
                                                        .border(
                                                            width = if (isToday && !isSelected) 1.5.dp else if (hasEvent && !isSelected) 0.5.dp else 0.dp,
                                                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable {
                                                            selectedDate = (viewedDate.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayVal) }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                                        Text(
                                                            text = dayVal.toString(),
                                                            fontSize = 12.sp,
                                                            fontWeight = if (isToday || isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                            color = when {
                                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                                isToday -> MaterialTheme.colorScheme.primary
                                                                else -> MaterialTheme.colorScheme.onSurface
                                                            }
                                                        )
                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            if (dayGoals.isNotEmpty()) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Star,
                                                                    contentDescription = "Goal Target",
                                                                    tint = if (isSelected) Color.White else Color(0xFFFFB300),
                                                                    modifier = Modifier.size(8.dp)
                                                                )
                                                            }
                                                            if (hasEvent) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(4.dp)
                                                                        .clip(CircleShape)
                                                                        .background(if (isSelected) Color.White else MaterialTheme.colorScheme.primary)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                currentDayNum++
                                            }
                                        }
                                    }
                                }

                                // Selected day forecasts and goals
                                val selectedDayNum = selectedDate.get(Calendar.DAY_OF_MONTH)
                                val selectedMonthNum = selectedDate.get(Calendar.MONTH)
                                val selectedYearNum = selectedDate.get(Calendar.YEAR)

                                val dayBalance = getBalanceForDate(selectedYearNum, selectedMonthNum, selectedDayNum)
                                val dayEvents = getDailyEvents(selectedYearNum, selectedMonthNum, selectedDayNum)
                                val dayGoals = goals.filter { g ->
                                    val gCal = Calendar.getInstance().apply { timeInMillis = g.dataLimite }
                                    gCal.get(Calendar.YEAR) == selectedYearNum && gCal.get(Calendar.MONTH) == selectedMonthNum && gCal.get(Calendar.DAY_OF_MONTH) == selectedDayNum
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${if (idioma == "PT") "Projeção Dia" else "Forecast for Day"} $selectedDayNum",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${formatter.format(dayBalance)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (dayBalance >= 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                            )
                                        }

                                        if (dayEvents.isEmpty() && dayGoals.isEmpty()) {
                                            Text(
                                                text = if (idioma == "PT") "Nenhum movimento ou meta para este dia." else "No events or goals for this day.",
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            )
                                        } else {
                                            dayEvents.forEach { (name, amt) ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        text = "${if (amt > 0) "+" else ""}${formatter.format(amt)} MZN",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (amt > 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                                    )
                                                }
                                            }

                                            if (dayGoals.isNotEmpty()) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                                                Text(
                                                    text = if (idioma == "PT") "Metas com Vencimento Hoje:" else "Goals Due Today:",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                dayGoals.forEach { goal ->
                                                    GoalProgressBar(goal = goal, idioma = idioma)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Month summary
                                val monthEndBalance = getBalanceForDate(viewedYear, viewedMonth, maxDays)
                                val monthBalances = (1..maxDays).map { d -> getBalanceForDate(viewedYear, viewedMonth, d) }
                                val minProjectedBalanceInMonth = monthBalances.minOrNull() ?: currentBalance
                                val isMonthHealthy = minProjectedBalanceInMonth >= 0.0

                                // Health Status Header Badge for Month View
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isMonthHealthy) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, (if (isMonthHealthy) Color(0xFF2E7D32) else Color(0xFFC62828)).copy(alpha = 0.15f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMonthHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = if (isMonthHealthy) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (isMonthHealthy) {
                                                    if (idioma == "PT") "Previsão Mensal Saudável" else "Healthy Monthly Forecast"
                                                } else {
                                                    if (idioma == "PT") "Atenção ao Caixa Mínimo" else "Cash Flow Warning"
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (isMonthHealthy) Color(0xFF2E7D32) else Color(0xFFC62828)
                                            )
                                            Text(
                                                text = if (isMonthHealthy) {
                                                    if (idioma == "PT") "Nenhum saldo negativo previsto para este mês." else "No negative balances projected for this month."
                                                } else {
                                                    if (idioma == "PT") "Saldo mínimo projetado de ${formatter.format(minProjectedBalanceInMonth)} MZN detectado!" else "Minimum projected balance of ${formatter.format(minProjectedBalanceInMonth)} MZN detected!"
                                                },
                                                fontSize = 10.5.sp,
                                                color = if (isMonthHealthy) Color(0xFF2E7D32).copy(alpha = 0.8f) else Color(0xFFC62828).copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = if (idioma == "PT") "Resumo Mensal Previsto" else "Monthly Expected Summary",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Saldo Projetado no Fim do Mês:" else "Projected Month-End Balance:", fontSize = 12.sp)
                                            Text(
                                                text = "${formatter.format(monthEndBalance)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (monthEndBalance >= 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Entradas Previstas no Mês:" else "Projected Monthly Incomes:", fontSize = 12.sp)
                                            Text(
                                                text = "+${formatter.format(monthlyIncomes)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF00E676)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Saídas Previstas no Mês:" else "Projected Monthly Expenses:", fontSize = 12.sp)
                                            Text(
                                                text = "-${formatter.format(Math.abs(monthlyExpenses))} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFFFF5252)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Metas neste Mês:" else "Goals this Month:", fontSize = 12.sp)
                                            Text(
                                                text = "${goalsInMonth.size} ${if (idioma == "PT") "meta(s)" else "goal(s)"}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (goalsInMonth.isNotEmpty()) {
                                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                            goalsInMonth.forEach { goal ->
                                                GoalProgressBar(goal = goal, idioma = idioma)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CalendarZoomLevel.WEEK -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Spacer(modifier = Modifier.height(4.dp))

                                // Row of 7 days
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val weekDayLabels = if (idioma == "PT") {
                                        listOf("Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb")
                                    } else {
                                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                                    }

                                    weekDaysList.forEach { calItem ->
                                        val dNum = calItem.get(Calendar.DAY_OF_MONTH)
                                        val mNum = calItem.get(Calendar.MONTH)
                                        val yNum = calItem.get(Calendar.YEAR)
                                        val wDayLabel = weekDayLabels[calItem.get(Calendar.DAY_OF_WEEK) - 1]

                                        val isSelected = selectedDate.get(Calendar.DAY_OF_MONTH) == dNum && selectedDate.get(Calendar.MONTH) == mNum && selectedDate.get(Calendar.YEAR) == yNum
                                        val isToday = dNum == Calendar.getInstance().get(Calendar.DAY_OF_MONTH) && mNum == Calendar.getInstance().get(Calendar.MONTH) && yNum == Calendar.getInstance().get(Calendar.YEAR)

                                        val hasGoals = goals.any { g ->
                                            val gCal = Calendar.getInstance().apply { timeInMillis = g.dataLimite }
                                            gCal.get(Calendar.YEAR) == yNum && gCal.get(Calendar.MONTH) == mNum && gCal.get(Calendar.DAY_OF_MONTH) == dNum
                                        }

                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    selectedDate = calItem.clone() as Calendar
                                                },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                                                else if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                            ),
                                            border = if (isToday && !isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = wDayLabel,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = dNum.toString(),
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                if (hasGoals) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Icon(
                                                        imageVector = Icons.Rounded.Star,
                                                        contentDescription = "Goal Due",
                                                        tint = if (isSelected) Color.White else Color(0xFFFFB300),
                                                        modifier = Modifier.size(8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Weekly Forecast Resumos de Valores
                                val endOfWeekCal = weekDaysList.last()
                                val weekEndBalance = getBalanceForDate(endOfWeekCal.get(Calendar.YEAR), endOfWeekCal.get(Calendar.MONTH), endOfWeekCal.get(Calendar.DAY_OF_MONTH))
                                val weekBalances = weekDaysList.map { cal -> getBalanceForDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)) }
                                val minProjectedBalanceInWeek = weekBalances.minOrNull() ?: currentBalance
                                val isWeekHealthy = minProjectedBalanceInWeek >= 0.0

                                // Health Status Header Badge for Week View
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isWeekHealthy) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, (if (isWeekHealthy) Color(0xFF2E7D32) else Color(0xFFC62828)).copy(alpha = 0.15f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isWeekHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = if (isWeekHealthy) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (isWeekHealthy) {
                                                    if (idioma == "PT") "Previsão Semanal Saudável" else "Healthy Weekly Forecast"
                                                } else {
                                                    if (idioma == "PT") "Atenção ao Caixa Mínimo" else "Cash Flow Warning"
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (isWeekHealthy) Color(0xFF2E7D32) else Color(0xFFC62828)
                                            )
                                            Text(
                                                text = if (isWeekHealthy) {
                                                    if (idioma == "PT") "Nenhum saldo negativo previsto para esta semana." else "No negative balances projected for this week."
                                                } else {
                                                    if (idioma == "PT") "Saldo mínimo projetado de ${formatter.format(minProjectedBalanceInWeek)} MZN detectado!" else "Minimum projected balance of ${formatter.format(minProjectedBalanceInWeek)} MZN detected!"
                                                },
                                                fontSize = 10.5.sp,
                                                color = if (isWeekHealthy) Color(0xFF2E7D32).copy(alpha = 0.8f) else Color(0xFFC62828).copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }

                                // Sum of weekly movements
                                var weeklyIncomes = 0.0
                                var weeklyExpenses = 0.0
                                weekDaysList.forEach { cItem ->
                                    val evs = getDailyEvents(cItem.get(Calendar.YEAR), cItem.get(Calendar.MONTH), cItem.get(Calendar.DAY_OF_MONTH))
                                    evs.forEach { (_, amt) ->
                                        if (amt > 0) weeklyIncomes += amt else weeklyExpenses += amt
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = if (idioma == "PT") "Previsão e Valores Semanais" else "Weekly Forecast & Values",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Saldo Projetado Fim de Semana:" else "Projected Week-End Balance:", fontSize = 12.sp)
                                            Text(
                                                text = "${formatter.format(weekEndBalance)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (weekEndBalance >= 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Entradas Previstas na Semana:" else "Expected Weekly Incomes:", fontSize = 12.sp)
                                            Text(
                                                text = "+${formatter.format(weeklyIncomes)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF00E676)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Saídas Previstas na Semana:" else "Expected Weekly Expenses:", fontSize = 12.sp)
                                            Text(
                                                text = "${formatter.format(weeklyExpenses)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFFFF5252)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Metas para esta Semana:" else "Goals this Week:", fontSize = 12.sp)
                                            Text(
                                                text = "${goalsInWeek.size} ${if (idioma == "PT") "meta(s)" else "goal(s)"}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (goalsInWeek.isNotEmpty()) {
                                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                            goalsInWeek.forEach { goal ->
                                                GoalProgressBar(goal = goal, idioma = idioma)
                                            }
                                        }
                                    }
                                }

                                // Selected day details in week view
                                val sDay = selectedDate.get(Calendar.DAY_OF_MONTH)
                                val sMonth = selectedDate.get(Calendar.MONTH)
                                val sYear = selectedDate.get(Calendar.YEAR)
                                val sBalance = getBalanceForDate(sYear, sMonth, sDay)
                                val sEvents = getDailyEvents(sYear, sMonth, sDay)

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "${if (idioma == "PT") "Detalhes do Dia Selecionado" else "Selected Day Details"}: $sDay/${sMonth + 1}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (idioma == "PT") "Saldo Projetado:" else "Projected Balance:", fontSize = 11.sp)
                                            Text(
                                                text = "${formatter.format(sBalance)} MZN",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (sBalance >= 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                            )
                                        }
                                        if (sEvents.isNotEmpty()) {
                                            sEvents.forEach { (name, amt) ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(name, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                                                    Text(
                                                        text = "${if (amt > 0) "+" else ""}${formatter.format(amt)} MZN",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (amt > 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CalendarZoomLevel.AGENDA -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (idioma == "PT") "Agenda Contínua de Lançamentos" else "Agenda Timeline Feed",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                val maxDaysInMonth = viewedDate.getActualMaximum(Calendar.DAY_OF_MONTH)
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    for (dayNum in 1..maxDaysInMonth) {
                                        val dayEvents = getDailyEvents(viewedYear, viewedMonth, dayNum)
                                        val dayGoals = goalsInMonth.filter { g ->
                                            val gCal = Calendar.getInstance().apply { timeInMillis = g.dataLimite }
                                            gCal.get(Calendar.DAY_OF_MONTH) == dayNum
                                        }
                                        val dayBalance = getBalanceForDate(viewedYear, viewedMonth, dayNum)
                                        val isToday = dayNum == Calendar.getInstance().get(Calendar.DAY_OF_MONTH) && viewedMonth == Calendar.getInstance().get(Calendar.MONTH) && viewedYear == Calendar.getInstance().get(Calendar.YEAR)

                                        if (dayEvents.isNotEmpty() || dayGoals.isNotEmpty() || isToday) {
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        selectedDate = (viewedDate.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                                                    },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                                ),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(28.dp)
                                                                    .clip(CircleShape)
                                                                    .background(if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = "$dayNum",
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    fontSize = 12.sp,
                                                                    color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }
                                                            val dayCal = (viewedDate.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                                                            val dateStr = dayCal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, java.util.Locale.forLanguageTag("pt-MZ")) ?: ""
                                                            Text(
                                                                text = "${dateStr.replaceFirstChar { it.uppercase() }}, $dayNum/${viewedMonth + 1}",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 13.sp,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            if (isToday) {
                                                                AssistChip(
                                                                    onClick = {},
                                                                    label = { Text(if (idioma == "PT") "Hoje" else "Today", fontSize = 9.sp) },
                                                                    modifier = Modifier.height(22.dp)
                                                                )
                                                            }
                                                        }

                                                        Text(
                                                            text = "${formatter.format(dayBalance)} MZN",
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 12.sp,
                                                            color = if (dayBalance >= 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                                        )
                                                    }

                                                    if (dayEvents.isEmpty() && dayGoals.isEmpty()) {
                                                        Text(
                                                            text = if (idioma == "PT") "Sem lançamentos programados para hoje." else "No events scheduled for today.",
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                        )
                                                    } else {
                                                        dayEvents.forEach { (title, amt) ->
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(6.dp)
                                                                            .clip(CircleShape)
                                                                            .background(if (amt > 0) Color(0xFF00E676) else Color(0xFFFF5252))
                                                                    )
                                                                    Text(
                                                                        text = title,
                                                                        fontSize = 11.5.sp,
                                                                        fontWeight = FontWeight.Medium,
                                                                        color = MaterialTheme.colorScheme.onSurface
                                                                    )
                                                                }
                                                                Text(
                                                                    text = "${if (amt > 0) "+" else ""}${formatter.format(amt)} MZN",
                                                                    fontSize = 11.5.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (amt > 0) Color(0xFF00E676) else Color(0xFFFF5252)
                                                                )
                                                            }
                                                        }

                                                        dayGoals.forEach { g ->
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.Star,
                                                                        contentDescription = null,
                                                                        tint = Color(0xFFFFB300),
                                                                        modifier = Modifier.size(12.dp)
                                                                    )
                                                                    Text(
                                                                        text = "${if (idioma == "PT") "Meta" else "Goal"}: ${g.nome}",
                                                                        fontSize = 11.5.sp,
                                                                        fontWeight = FontWeight.Medium,
                                                                        color = MaterialTheme.colorScheme.onSurface
                                                                    )
                                                                }
                                                                Text(
                                                                    text = "${formatter.format(g.valorObjetivo)} MZN",
                                                                    fontSize = 11.5.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFFFFB300)
                                                                )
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
                    }
                }
            }
        }
    }
}

@Composable
fun GoalProgressBar(goal: com.example.data.model.FinancialGoal, idioma: String) {
    val progress = if (goal.valorObjetivo > 0) (goal.valorAtual / goal.valorObjetivo).coerceIn(0.0, 1.0) else 0.0
    val pct = (progress * 100).roundToInt()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = goal.nome,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$pct%",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { progress.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val labelSub = if (idioma == "PT") "Progresso: " else "Progress: "
            Text(
                text = "$labelSub${String.format("%,.2f", goal.valorAtual)} / ${String.format("%,.2f", goal.valorObjetivo)} MZN",
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

// ------------------- AUXILIARY: ACTIVITY TIMELINE ITEM -------------------
@Composable
fun ActivityItem(
    title: String,
    subtitle: String,
    time: String,
    isLast: Boolean,
    isSuccess: Boolean = false,
    isDark: Boolean
) {
    val textPrimary = if (isDark) Color(0xFFE2EAF4) else Color(0xFF172033)
    val textSecondary = if (isDark) Color(0xFF8895A7) else Color(0xFF667085)
    val circleColor = if (isSuccess) Color(0xFF087A35) else if (isDark) Color(0xFF2C312E) else Color(0xFFE2E8F0)
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                if (isSuccess) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
            
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp)
                        .background(if (isDark) Color(0xFF2C312E) else Color(0xFFE2E8F0))
                )
            }
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = textSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = time,
                fontSize = 11.sp,
                color = textSecondary,
                fontWeight = FontWeight.Light
            )
        }
    }
}

@Composable
fun FormatPremiumAmount(
    amountText: String,
    currency: String,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit = 16.sp
) {
    val annotatedString = remember(amountText, currency, color, fontSize) {
        val parts = amountText.split(",")
        val mainPart = parts[0]
        val decimalPart = if (parts.size > 1) ",${parts[1]}" else ",00"
        
        androidx.compose.ui.text.buildAnnotatedString {
            withStyle(style = androidx.compose.ui.text.SpanStyle(fontSize = fontSize, fontWeight = FontWeight.Bold, color = color)) {
                append(mainPart)
            }
            withStyle(style = androidx.compose.ui.text.SpanStyle(fontSize = (fontSize.value * 0.75f).sp, fontWeight = FontWeight.Medium, color = color)) {
                append(decimalPart)
            }
            append("\u00A0")
            withStyle(style = androidx.compose.ui.text.SpanStyle(fontSize = (fontSize.value * 0.65f).sp, fontWeight = FontWeight.Medium, color = if (color == Color.White) Color(0xFF98A2B3) else color)) {
                append(currency)
            }
        }
    }

    Text(
        text = annotatedString,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

// Basic Calculator helper structures for mathematical operations
fun evaluateExpression(expr: String): Double? {
    return try {
        val sanitized = expr.replace(" ", "").replace(",", ".")
        if (sanitized.isEmpty()) return null
        val parser = SimpleParser(sanitized)
        val result = parser.parse()
        if (result.isInfinite() || result.isNaN()) null else result
    } catch (e: Exception) {
        null
    }
}

class SimpleParser(val input: String) {
    private var pos = 0

    fun parse(): Double {
        if (input.isEmpty()) return 0.0
        val res = parseExpression()
        if (pos < input.length) {
            throw IllegalArgumentException("Unexpected character: " + input[pos])
        }
        return res
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            when {
                eat('+') -> x += parseTerm()
                eat('-') -> x -= parseTerm()
                else -> return x
            }
        }
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            when {
                eat('*') -> x *= parseFactor()
                eat('/') -> {
                    val factor = parseFactor()
                    if (factor == 0.0) throw ArithmeticException("Division by zero")
                    x /= factor
                }
                else -> return x
            }
        }
    }

    private fun parseFactor(): Double {
        if (eat('+')) return parseFactor() // unary plus
        if (eat('-')) return -parseFactor() // unary minus

        val startPos = this.pos
        if (eat('(')) { // parentheses
            val x = parseExpression()
            eat(')')
            return x
        }

        // Parse number
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
            pos++
        }
        val sub = input.substring(startPos, pos)
        if (sub.isEmpty()) return 0.0
        return sub.toDouble()
    }

    private fun eat(charToEat: Char): Boolean {
        while (pos < input.length && input[pos] == ' ') pos++
        if (pos < input.length && input[pos] == charToEat) {
            pos++
            return true
        }
        return false
    }
}

@Composable
fun CalculatorDialog(
    initialValue: String,
    idioma: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var expression by remember { mutableStateOf(if (initialValue.toDoubleOrNull() != null) initialValue else "") }
    var resultText by remember { mutableStateOf("") }

    // Auto-evaluate expression on change
    LaunchedEffect(expression) {
        if (expression.isBlank()) {
            resultText = ""
        } else {
            // Find if there is any arithmetic operator
            val hasOperator = expression.any { it == '+' || it == '-' || it == '*' || it == '/' }
            if (hasOperator) {
                val evaluated = evaluateExpression(expression)
                if (evaluated != null) {
                    resultText = String.format(java.util.Locale.US, "%.2f", evaluated).replace(Regex("\\.00$"), "")
                } else {
                    resultText = ""
                }
            } else {
                resultText = ""
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val finalVal = if (resultText.isNotEmpty() && resultText != "Error") resultText else {
                        val evaluated = evaluateExpression(expression)
                        if (evaluated != null) {
                            String.format(java.util.Locale.US, "%.2f", evaluated).replace(Regex("\\.00$"), "")
                        } else {
                            expression
                        }
                    }
                    onConfirm(finalVal)
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (idioma == "PT") "Confirmar" else "Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (idioma == "PT") "Cancelar" else "Cancel")
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Calculate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = if (idioma == "PT") "Calculadora Básica" else "Basic Calculator",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Screen/Display
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        // Expression
                        Text(
                            text = expression.ifEmpty { "0" },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        // Live Result
                        Text(
                            text = if (resultText.isNotEmpty()) "= $resultText" else "",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }

                // Keyboard Grid
                val buttonRows = listOf(
                    listOf("7", "8", "9", "/"),
                    listOf("4", "5", "6", "*"),
                    listOf("1", "2", "3", "-"),
                    listOf("0", ".", "+", "C"),
                    listOf("⌫", "=")
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    buttonRows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { char ->
                                val isOperator = char in listOf("+", "-", "*", "/", "=")
                                val isClear = char == "C" || char == "⌫"
                                val weight = if (char == "=") 3f else 1f
                                
                                Button(
                                    onClick = {
                                        when (char) {
                                            "C" -> {
                                                expression = ""
                                                resultText = ""
                                            }
                                            "⌫" -> {
                                                if (expression.isNotEmpty()) {
                                                    expression = expression.substring(0, expression.length - 1)
                                                }
                                            }
                                            "=" -> {
                                                val evaluated = evaluateExpression(expression)
                                                if (evaluated != null) {
                                                    expression = String.format(java.util.Locale.US, "%.2f", evaluated).replace(Regex("\\.00$"), "")
                                                    resultText = ""
                                                } else {
                                                    resultText = "Error"
                                                }
                                            }
                                            else -> {
                                                // Append safely
                                                if (char in listOf("+", "-", "*", "/")) {
                                                    // Avoid double operators
                                                    if (expression.isNotEmpty() && expression.last() in listOf('+', '-', '*', '/')) {
                                                        expression = expression.dropLast(1) + char
                                                    } else {
                                                        expression += char
                                                    }
                                                } else {
                                                    expression += char
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(weight).height(44.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            isClear -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                                            isOperator -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                        },
                                        contentColor = when {
                                            isClear -> MaterialTheme.colorScheme.onErrorContainer
                                            isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
                                            else -> MaterialTheme.colorScheme.onSecondaryContainer
                                        }
                                    ),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = char,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

// ------------------- NOTIFICATION CENTRAL SHEET -------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCentralSheet(
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onNavigate: ((String) -> Unit)? = null
) {
    val settings by viewModel.userSettings.collectAsStateWithLifecycle(UserSettings())
    val idioma = settings?.idioma ?: "PT"
    val creditCards by viewModel.creditCards.collectAsStateWithLifecycle(emptyList())
    val loans by viewModel.groupedLoans.collectAsStateWithLifecycle(emptyList())
    val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle(emptyList())
    val spendingLimits by viewModel.spendingLimits.collectAsStateWithLifecycle(emptyList())
    val categories by viewModel.categories.collectAsStateWithLifecycle(emptyList())
    val transactions by viewModel.filteredTransactions.collectAsStateWithLifecycle(emptyList())

    var selectedTab by remember { mutableStateOf("TODAS") } // "TODAS", "VENCIMENTOS", "ORCAMENTOS", "SISTEMA"

    data class NotificationItem(
        val id: String,
        val titulo: String,
        val descricao: String,
        val valor: Double?,
        val dataStr: String,
        val tipo: String, // "VENCIMENTO", "ORCAMENTO", "SISTEMA"
        val urgencia: String, // "URGENTE", "ATENCAO", "INFO"
        val acaoTexto: String?,
        val destinationScreen: String? = null,
        val onAcao: (() -> Unit)? = null
    )

    val notifications = remember(creditCards, loans, subscriptions, spendingLimits, categories, transactions, idioma) {
        val list = mutableListOf<NotificationItem>()
        val cal = Calendar.getInstance()
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)

        // 1. Credit Card Notifications
        creditCards.filter { it.ativa }.forEach { card ->
            val faturaAtual = card.limiteTotal - card.limiteDisponivel
            if (faturaAtual > 0) {
                val diasParaVencimento = calculateDaysUntilDayOfMonth(card.diaVencimento)
                val statusStr = when {
                    diasParaVencimento in 0..3 -> if (idioma == "PT") "Vence em $diasParaVencimento dia(s)!" else "Due in $diasParaVencimento day(s)!"
                    diasParaVencimento < 0 -> if (idioma == "PT") "Fatura Vencida!" else "Overdue Invoice!"
                    else -> if (idioma == "PT") "Vence no dia ${card.diaVencimento}" else "Due on day ${card.diaVencimento}"
                }
                list.add(
                    NotificationItem(
                        id = "card_${card.id}",
                        titulo = if (idioma == "PT") "Fatura: ${card.nome}" else "Invoice: ${card.nome}",
                        descricao = "$statusStr (${card.tipo} •••• ${card.ultimos4Digitos})",
                        valor = faturaAtual,
                        dataStr = "Dia ${card.diaVencimento}",
                        tipo = "VENCIMENTO",
                        urgencia = if (diasParaVencimento <= 3) "URGENTE" else "ATENCAO",
                        acaoTexto = if (idioma == "PT") "Pagar Fatura" else "Pay Invoice",
                        destinationScreen = "contas"
                    )
                )
            }
        }

        // 2. Loans Notifications
        loans.filter { it.loan.status == "PENDING" }.forEach { gLoan ->
            val l = gLoan.loan
            val now = System.currentTimeMillis()
            val diffDays = ((l.dueDate - now) / (1000 * 60 * 60 * 24)).toInt()
            if (diffDays <= 7) {
                list.add(
                    NotificationItem(
                        id = "loan_${l.id}",
                        titulo = if (idioma == "PT") "Empréstimo: ${l.counterparty}" else "Loan: ${l.counterparty}",
                        descricao = if (diffDays < 0) {
                            if (idioma == "PT") "Pagamento em atraso há ${-diffDays} dias!" else "Overdue by ${-diffDays} days!"
                        } else {
                            if (idioma == "PT") "Vencimento em $diffDays dias" else "Due in $diffDays days"
                        },
                        valor = l.principalAmount,
                        dataStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(l.dueDate)),
                        tipo = "VENCIMENTO",
                        urgencia = if (diffDays <= 2) "URGENTE" else "ATENCAO",
                        acaoTexto = if (idioma == "PT") "Ver Detalhes" else "View Details",
                        destinationScreen = "relatorios"
                    )
                )
            }
        }

        // 3. Subscriptions Notifications
        subscriptions.filter { it.ativa }.forEach { sub ->
            val daysDiff = calculateDaysUntilDayOfMonth(sub.diaCobranca)
            if (daysDiff in 0..5) {
                list.add(
                    NotificationItem(
                        id = "sub_${sub.id}",
                        titulo = if (idioma == "PT") "Assinatura: ${sub.nome}" else "Subscription: ${sub.nome}",
                        descricao = if (idioma == "PT") "Cobrança automática no dia ${sub.diaCobranca}" else "Auto-charge on day ${sub.diaCobranca}",
                        valor = sub.valor,
                        dataStr = "Dia ${sub.diaCobranca}",
                        tipo = "VENCIMENTO",
                        urgencia = "INFO",
                        acaoTexto = if (idioma == "PT") "Ver Assinaturas" else "View Subscriptions",
                        destinationScreen = "contas"
                    )
                )
            }
        }

        // 4. Budget / Spending Limits Notifications
        val catsMap = categories.associateBy { it.id }
        spendingLimits.forEach { limit ->
            val categoryName = catsMap[limit.categoryId]?.nome ?: "Geral"
            val spent = transactions.filter { it.categoriaId == limit.categoryId && it.tipo == "Despesa" }.sumOf { it.valor }
            val pct = if (limit.monthlyLimit > 0) (spent / limit.monthlyLimit) * 100 else 0.0
            if (pct >= 80.0) {
                list.add(
                    NotificationItem(
                        id = "limit_${limit.id}",
                        titulo = if (idioma == "PT") "Limite de Categoria: $categoryName" else "Category Limit: $categoryName",
                        descricao = if (pct >= 100.0) {
                            if (idioma == "PT") "Orçamento excedido (${String.format("%.0f", pct)}%)!" else "Budget exceeded (${String.format("%.0f", pct)}%)!"
                        } else {
                            if (idioma == "PT") "Atingiu ${String.format("%.0f", pct)}% do limite definido" else "Reached ${String.format("%.0f", pct)}% of set budget"
                        },
                        valor = spent,
                        dataStr = "Este Mês",
                        tipo = "ORCAMENTO",
                        urgencia = if (pct >= 100.0) "URGENTE" else "ATENCAO",
                        acaoTexto = if (idioma == "PT") "Ajustar Limite" else "Adjust Limit",
                        destinationScreen = "contas"
                    )
                )
            }
        }

        // 5. System General Notifications
        list.add(
            NotificationItem(
                id = "sys_backup",
                titulo = if (idioma == "PT") "Backup Automático Activo" else "Auto Backup Active",
                descricao = if (idioma == "PT") "Os seus dados estão protegidos localmente com encriptação AES." else "Your financial records are locally secured with AES encryption.",
                valor = null,
                dataStr = "Hoje",
                tipo = "SISTEMA",
                urgencia = "INFO",
                acaoTexto = if (idioma == "PT") "Ver Dashboard" else "View Dashboard",
                destinationScreen = "dashboard"
            )
        )

        list
    }

    val filteredNotifications = remember(notifications, selectedTab) {
        when (selectedTab) {
            "VENCIMENTOS" -> notifications.filter { it.tipo == "VENCIMENTO" }
            "ORCAMENTOS" -> notifications.filter { it.tipo == "ORCAMENTO" }
            "SISTEMA" -> notifications.filter { it.tipo == "SISTEMA" }
            else -> notifications
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = Color(0xFF00E676)
                        )
                    }
                    Column {
                        Text(
                            text = if (idioma == "PT") "Central de Notificações" else "Notification Hub",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (idioma == "PT") "${notifications.size} alertas e lembretes activos" else "${notifications.size} active alerts & reminders",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar")
                }
            }

            // Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    "TODAS" to (if (idioma == "PT") "Todas" else "All"),
                    "VENCIMENTOS" to (if (idioma == "PT") "Vencimentos" else "Due Dates"),
                    "ORCAMENTOS" to (if (idioma == "PT") "Orçamentos" else "Budgets"),
                    "SISTEMA" to (if (idioma == "PT") "Sistema" else "System")
                )
                tabs.forEach { (key, label) ->
                    val isSel = selectedTab == key
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedTab = key },
                        label = { Text(label, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E676).copy(alpha = 0.2f),
                            selectedLabelColor = Color(0xFF00E676)
                        )
                    )
                }
            }

            // List of Notifications
            if (filteredNotifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (idioma == "PT") "Nenhuma notificação nesta categoria." else "No notifications in this category.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredNotifications, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    item.destinationScreen?.let { dest ->
                                        onDismiss()
                                        onNavigate?.invoke(dest)
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = when (item.urgencia) {
                                    "URGENTE" -> Color(0xFFFF5252).copy(alpha = 0.4f)
                                    "ATENCAO" -> Color(0xFFFFB74D).copy(alpha = 0.4f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (item.urgencia) {
                                                "URGENTE" -> Color(0xFFFF5252).copy(alpha = 0.15f)
                                                "ATENCAO" -> Color(0xFFFFB74D).copy(alpha = 0.15f)
                                                else -> Color(0xFF1A73E8).copy(alpha = 0.15f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (item.tipo) {
                                            "VENCIMENTO" -> Icons.Outlined.CreditCard
                                            "ORCAMENTO" -> Icons.Outlined.PieChart
                                            else -> Icons.Outlined.Info
                                        },
                                        contentDescription = null,
                                        tint = when (item.urgencia) {
                                            "URGENTE" -> Color(0xFFFF5252)
                                            "ATENCAO" -> Color(0xFFFFB74D)
                                            else -> Color(0xFF1A73E8)
                                        }
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.titulo,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = item.dataStr,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.descricao,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (item.valor != null) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${String.format("%,.2f", item.valor)} ${settings?.moedaPadrao ?: "MZN"}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF00E676)
                                        )
                                    }
                                }

                                if (item.acaoTexto != null) {
                                    TextButton(
                                        onClick = {
                                            item.destinationScreen?.let { dest ->
                                                onDismiss()
                                                onNavigate?.invoke(dest)
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = item.acaoTexto,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00E676)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
