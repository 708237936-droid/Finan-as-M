import sys

with open("app/src/main/java/com/example/ui/FinancasScreens.kt", "r") as f:
    content = f.read()

target1 = """    var isFabExpanded by remember { mutableStateOf(false) }
    var isPeriodDropdownExpanded by remember { mutableStateOf(false) }
    var isAmountVisible by remember { mutableStateOf(true) }"""

replacement1 = """    var isFabExpanded by remember { mutableStateOf(false) }
    var isPeriodDropdownExpanded by remember { mutableStateOf(false) }
    var isAmountVisible by remember { mutableStateOf(true) }
    val customStartDate by viewModel.customStartDate.collectAsStateWithLifecycle()
    val customEndDate by viewModel.customEndDate.collectAsStateWithLifecycle()
    var showCustomDateRangeDialog by remember { mutableStateOf(false) }"""

target2 = """            "Mensal" -> {
                val end = sdf.format(cal.time)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val start = sdf.format(cal.time)
                "$start - $end"
            }
            else -> if (idioma == "PT") "Todo o tempo" else "All time""""

replacement2 = """            "Mensal" -> {
                val end = sdf.format(cal.time)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val start = sdf.format(cal.time)
                "$start - $end"
            }
            "Personalizado" -> {
                if (customStartDate != null && customEndDate != null) {
                    val startStr = sdf.format(Date(customStartDate!!))
                    val endStr = sdf.format(Date(customEndDate!!))
                    "$startStr - $endStr"
                } else {
                    if (idioma == "PT") "Período personalizado" else "Custom range"
                }
            }
            else -> if (idioma == "PT") "Todo o tempo" else "All time""""

target3 = """                                    val summaryTitle = when (filter) {
                                        "Diário" -> if (idioma == "PT") "Resumo de Hoje" else "Today's Summary"
                                        "Semanal" -> if (idioma == "PT") "Resumo da Semana" else "This Week's Summary"
                                        "Mensal" -> if (idioma == "PT") "Resumo do Mês" else "This Month's Summary"
                                        else -> if (idioma == "PT") "Resumo Geral" else "Overall Summary"
                                    }"""

replacement3 = """                                    val summaryTitle = when (filter) {
                                        "Diário" -> if (idioma == "PT") "Resumo de Hoje" else "Today's Summary"
                                        "Semanal" -> if (idioma == "PT") "Resumo da Semana" else "This Week's Summary"
                                        "Mensal" -> if (idioma == "PT") "Resumo do Mês" else "This Month's Summary"
                                        "Personalizado" -> if (idioma == "PT") "Resumo Personalizado" else "Custom Summary"
                                        else -> if (idioma == "PT") "Resumo Geral" else "Overall Summary"
                                    }"""

target4 = """                                    val periodLabel = when (filter) {
                                        "Diário" -> if (idioma == "PT") "Hoje" else "Today"
                                        "Semanal" -> if (idioma == "PT") "Esta semana" else "This week"
                                        "Mensal" -> if (idioma == "PT") "Este mês" else "This month"
                                        else -> if (idioma == "PT") "Histórico" else "Full History"
                                    }"""

replacement4 = """                                    val periodLabel = when (filter) {
                                        "Diário" -> if (idioma == "PT") "Hoje" else "Today"
                                        "Semanal" -> if (idioma == "PT") "Esta semana" else "This week"
                                        "Mensal" -> if (idioma == "PT") "Este mês" else "This month"
                                        "Personalizado" -> {
                                            if (customStartDate != null && customEndDate != null) {
                                                val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
                                                "${sdf.format(java.util.Date(customStartDate!!))} - ${sdf.format(java.util.Date(customEndDate!!))}"
                                            } else {
                                                if (idioma == "PT") "Personalizado" else "Custom"
                                            }
                                        }
                                        else -> if (idioma == "PT") "Histórico" else "Full History"
                                    }"""

target5 = """                                        listOf(
                                            "Todos" to (if (idioma == "PT") "Histórico completo" else "Full History"),
                                            "Diário" to (if (idioma == "PT") "Hoje" else "Today"),
                                            "Semanal" to (if (idioma == "PT") "Esta semana" else "This week"),
                                            "Mensal" to (if (idioma == "PT") "Este mês" else "This month")
                                        ).forEach { (value, labelText) ->
                                            DropdownMenuItem(
                                                text = { Text(labelText) },
                                                onClick = {
                                                    viewModel.setTransactionPeriodFilter(value)
                                                    isPeriodDropdownExpanded = false
                                                }
                                            )
                                        }"""

replacement5 = """                                        listOf(
                                            "Todos" to (if (idioma == "PT") "Histórico completo" else "Full History"),
                                            "Diário" to (if (idioma == "PT") "Hoje" else "Today"),
                                            "Semanal" to (if (idioma == "PT") "Esta semana" else "This week"),
                                            "Mensal" to (if (idioma == "PT") "Este mês" else "This month"),
                                            "Personalizado" to (if (idioma == "PT") "Personalizado" else "Custom")
                                        ).forEach { (value, labelText) ->
                                            DropdownMenuItem(
                                                text = { Text(labelText) },
                                                onClick = {
                                                    if (value == "Personalizado") {
                                                        isPeriodDropdownExpanded = false
                                                        showCustomDateRangeDialog = true
                                                    } else {
                                                        viewModel.setTransactionPeriodFilter(value)
                                                        isPeriodDropdownExpanded = false
                                                    }
                                                }
                                            )
                                        }"""

dialogCode = """    if (showCustomDateRangeDialog) {
        val defaultStart = customStartDate ?: System.currentTimeMillis()
        val defaultEnd = customEndDate ?: System.currentTimeMillis()
        var selStart by remember { mutableStateOf(defaultStart) }
        var selEnd by remember { mutableStateOf(defaultEnd) }
        val dateFormatter = remember { java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()) }

        AlertDialog(
            onDismissRequest = { showCustomDateRangeDialog = false },
            title = {
                Text(
                    if (idioma == "PT") "Intervalo de Datas Personalizado" else "Custom Date Range",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val cal = Calendar.getInstance().apply { timeInMillis = selStart }
                                android.app.DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val c = Calendar.getInstance().apply {
                                            set(y, m, d, 0, 0, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }
                                        selStart = c.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSystemInDarkTheme()) Color(0xFF1F2D42) else Color(0xFFF1F5F9)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (idioma == "PT") "Data Inicial" else "Start Date",
                                    fontSize = 11.sp,
                                    color = if (isSystemInDarkTheme()) Color(0xFF98A2B3) else Color(0xFF64748B)
                                )
                                Text(
                                    text = dateFormatter.format(java.util.Date(selStart)),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSystemInDarkTheme()) Color.White else Color(0xFF0F172A)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = themeColor
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val cal = Calendar.getInstance().apply { timeInMillis = selEnd }
                                android.app.DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val c = Calendar.getInstance().apply {
                                            set(y, m, d, 23, 59, 59)
                                            set(Calendar.MILLISECOND, 999)
                                        }
                                        selEnd = c.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSystemInDarkTheme()) Color(0xFF1F2D42) else Color(0xFFF1F5F9)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (idioma == "PT") "Data Final" else "End Date",
                                    fontSize = 11.sp,
                                    color = if (isSystemInDarkTheme()) Color(0xFF98A2B3) else Color(0xFF64748B)
                                )
                                Text(
                                    text = dateFormatter.format(java.util.Date(selEnd)),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSystemInDarkTheme()) Color.White else Color(0xFF0F172A)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = themeColor
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setCustomDateRange(selStart, selEnd)
                        showCustomDateRangeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor)
                ) {
                    Text(if (idioma == "PT") "Aplicar" else "Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDateRangeDialog = false }) {
                    Text(if (idioma == "PT") "Cancelar" else "Cancel")
                }
            }
        )
    }
}"""

target6 = """    // Duplicate alert warning dialog
    if (showDuplicateWarning) {"""

replacement6 = dialogCode + "\n\n    // Duplicate alert warning dialog\n    if (showDuplicateWarning) {"

all_targets = [target1, target2, target3, target4, target5, target6]
missing = [i+1 for i, t in enumerate(all_targets) if t not in content]
if not missing:
    content = content.replace(target1, replacement1).replace(target2, replacement2).replace(target3, replacement3).replace(target4, replacement4).replace(target5, replacement5).replace(target6, replacement6)
    with open("app/src/main/java/com/example/ui/FinancasScreens.kt", "w") as f:
        f.write(content)
    print("FinancasScreens updated successfully!")
else:
    print(f"Missing targets: {missing}")
