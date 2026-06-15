package com.example.ui

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DeliveryRecord
import com.example.data.TradingPoint
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

enum class PeriodType { TODAY, WEEK, MONTH }

// Local Calendar range calculation helpers
fun getStartOfToday(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun getStartOfWeek(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, -7)
    return cal.timeInMillis
}

fun getStartOfMonth(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, -30)
    return cal.timeInMillis
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(viewModel: MainViewModel) {
    val activePoint by viewModel.activePoint.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = activePoint,
                transitionSpec = {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                },
                label = "ScreenTransition"
            ) { point ->
                if (point == null) {
                    PointsScreen(viewModel)
                } else {
                    PointDetailExcelScreen(point = point, viewModel = viewModel)
                }
            }
        }
    }
}

// === SCREEN 1: TRADING POINTS LOGS AND CARDS ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointsScreen(viewModel: MainViewModel) {
    val tradingPoints by viewModel.allTradingPoints.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var pointToDelete by remember { mutableStateOf<TradingPoint?>(null) }

    // Aggregate statistics across all points to show on simple dashboard
    val totalGlobalPaid = allRecords.sumOf { it.amountPaid }
    val totalGlobalDebt = allRecords.sumOf { it.debtRemaining }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // App header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Фатир Трекер",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SophisticatedGold
                )
                Text(
                    text = "Учёт поставок и взаиморасчётов",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }

            // Small glowing icon at top right
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SophisticatedDarkSurface)
                    .border(1.dp, SophisticatedGold, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageOfBakeryStore(),
                    contentDescription = "Fatir Tracker Logo",
                    tint = SophisticatedGold,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Small aggregate dashboard widget
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderNavy, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = SophisticatedDarkSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Оплачено (Всего)",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = String.format("%,.1f сум", totalGlobalPaid),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(35.dp)
                        .background(BorderNavy)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        text = "Общий долг",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = String.format("%,.1f сум", totalGlobalDebt),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (totalGlobalDebt > 0) RoseRed else EmeraldGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Points Title list
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Торговые точки",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextOnDark
            )

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SophisticatedGold,
                    contentColor = SophisticatedDarkBg
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("add_point_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Point", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Добавить", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (tradingPoints.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "No items",
                        tint = TextSecondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Нет добавленных торговых точек.",
                        color = TextSecondary,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Нажмите 'Добавить' выше чтобы начать.",
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tradingPoints.size) { index ->
                    val point = tradingPoints[index]
                    val pointRecords = allRecords.filter { it.pointId == point.id }
                    val pointDebt = pointRecords.sumOf { it.debtRemaining }
                    val pointPaid = pointRecords.sumOf { it.amountPaid }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setActivePoint(point) }
                            .testTag("point_card_${point.id}"),
                        colors = CardDefaults.cardColors(containerColor = SophisticatedDarkSurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = point.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (point.description.isNotBlank()) {
                                    Text(
                                        text = point.description,
                                        fontSize = 13.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "Оплачено: ${String.format("%,.0f", pointPaid)} сум",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Долг: ${String.format("%,.0f", pointDebt)} сум",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (pointDebt > 0) RoseRed else EmeraldGreen
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Arrow right icon
                                Icon(
                                    Icons.Default.Refresh, // Placeholder for arrow or detail but Refresh can act as navigation enter visual
                                    contentDescription = "Enter Point",
                                    tint = GoldLight.copy(alpha = 0.8f),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .padding(end = 8.dp)
                                )

                                IconButton(
                                    onClick = { pointToDelete = point },
                                    modifier = Modifier.testTag("delete_point_button_${point.id}")
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete Point",
                                        tint = RoseRed.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to add point
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SophisticatedDarkSurface,
            title = {
                Text(
                    "Добавить торговую точку",
                    color = SophisticatedGold,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (error != null) error = null
                        },
                        label = { Text("Название (рынок, базар, магазин)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("point_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SophisticatedGold,
                            unfocusedBorderColor = BorderNavy,
                            focusedLabelColor = SophisticatedGold
                        ),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Описание / Контактное лицо") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("point_desc_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SophisticatedGold,
                            unfocusedBorderColor = BorderNavy,
                            focusedLabelColor = SophisticatedGold
                        ),
                        singleLine = true
                    )

                    if (error != null) {
                        Text(error!!, color = RoseRed, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            error = "Введите название точки"
                        } else {
                            viewModel.addTradingPoint(name, description)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SophisticatedGold, contentColor = SophisticatedDarkBg),
                    modifier = Modifier.testTag("confirm_add_point_button")
                ) {
                    Text("Создать")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    // Modal dialog to confirm delete
    if (pointToDelete != null) {
        AlertDialog(
            onDismissRequest = { pointToDelete = null },
            containerColor = SophisticatedDarkSurface,
            title = { Text("Удалить точку?", color = RoseRed, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Вы действительно хотите удалить торговую точку \"${pointToDelete?.name}\"? Все связанные записи Excel и финансовые показатели будут стёрты безвозвратно.",
                    color = TextOnDark
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pointToDelete?.let { viewModel.deleteTradingPoint(it) }
                        pointToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseRed, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_delete_point_button")
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { pointToDelete = null }) {
                    Text("Отмена", color = TextSecondary)
                }
            }
        )
    }
}

// === SCREEN 2: EXCEL SPREADSHEET DETAIL FOR MULTIPLE SHIPMENTS ===
@Composable
fun PointDetailExcelScreen(point: TradingPoint, viewModel: MainViewModel) {
    val records by viewModel.activeRecords.collectAsStateWithLifecycle()

    var showAddRecordDialog by remember { mutableStateOf(false) }
    var recordToEdit by remember { mutableStateOf<DeliveryRecord?>(null) }
    var recordToDelete by remember { mutableStateOf<DeliveryRecord?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Point header toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = { viewModel.setActivePoint(null) },
                    modifier = Modifier.testTag("back_to_points_button")
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = GoldLight,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column {
                    Text(
                        text = point.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SophisticatedGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ведомость (Excel)",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Button(
                onClick = { showAddRecordDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SophisticatedGold,
                    contentColor = SophisticatedDarkBg
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("add_record_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add shipment", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Запись", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // PARODY OF EXCEL TABLE SCREEN GRID LAYOUT
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp, BorderNavy, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(SophisticatedDarkBg)
        ) {
            val horizontalScrollState = rememberScrollState()

            Column(modifier = Modifier.fillMaxSize()) {
                // EXCEL HEADER ROW (Horizontal Scroller)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(horizontalScrollState)
                        .background(SophisticatedDarkSurface)
                        .border(1.dp, BorderNavy)
                ) {
                    ExcelHeaderCell("Число", width = 85.dp)
                    ExcelHeaderCell("Кол-во", width = 75.dp)
                    ExcelHeaderCell("Цена", width = 85.dp)
                    ExcelHeaderCell("Сумма", width = 95.dp)
                    ExcelHeaderCell("Оплатил", width = 95.dp)
                    ExcelHeaderCell("Долг", width = 95.dp)
                    ExcelHeaderCell("Действия", width = 100.dp)
                }

                if (records.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(SophisticatedDarkSurface.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Таблица Excel пуста.",
                                color = TextSecondary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Нажмите '+ Запись' чтобы добавить.",
                                color = TextSecondary.copy(alpha = 0.7f),
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    // EXCEL SPREADSHEET ROWS
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(records.size) { index ->
                            val record = records[index]
                            val rowBg = if (index % 2 == 0) SophisticatedDarkSurface.copy(alpha = 0.5f) else SophisticatedDarkCard.copy(alpha = 0.4f)

                            val total = record.totalAmount
                            val paid = record.amountPaid
                            val paidColor = when {
                                paid == total -> EmeraldGreen
                                paid == 0.0 -> RoseRed
                                else -> AmberIndicator
                            }

                            val debt = record.debtRemaining
                            val debtColor = when {
                                debt == 0.0 -> EmeraldGreen
                                debt == total -> RoseRed
                                else -> AmberIndicator
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(horizontalScrollState)
                                    .background(rowBg)
                                    .border(0.5.dp, BorderNavy.copy(alpha = 0.7f))
                            ) {
                                ExcelDataCell(record.dateString, width = 85.dp, color = GoldLight)
                                ExcelDataCell(record.quantity.toString(), width = 75.dp, alignment = TextAlign.Center)
                                ExcelDataCell(String.format("%,.0f", record.pricePerUnit), width = 85.dp, alignment = TextAlign.End)
                                ExcelDataCell(String.format("%,.0f", record.totalAmount), width = 95.dp, alignment = TextAlign.End, fontWeight = FontWeight.Bold, color = SophisticatedGold)
                                ExcelDataCell(String.format("%,.0f", record.amountPaid), width = 95.dp, alignment = TextAlign.End, color = paidColor)

                                ExcelDataCell(
                                    text = String.format("%,.0f", debt),
                                    width = 95.dp,
                                    alignment = TextAlign.End,
                                    fontWeight = FontWeight.Bold,
                                    color = debtColor
                                )

                                // Action Cell
                                Row(
                                    modifier = Modifier
                                        .width(100.dp)
                                        .height(44.dp)
                                        .padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    IconButton(
                                        onClick = { recordToEdit = record },
                                        modifier = Modifier.size(32.dp).testTag("edit_rec_${record.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit record",
                                            tint = SophisticatedGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    IconButton(
                                        onClick = { recordToDelete = record },
                                        modifier = Modifier.size(32.dp).testTag("delete_rec_${record.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete record",
                                            tint = RoseRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // SMART FINANCIAL METRICS (Day, Week, Month summaries)
        FinancialTotalsWidget(records = records)
    }

    // Modal dialog to add a record
    if (showAddRecordDialog) {
        RecordFormDialog(
            title = "Добавить отгрузку хлеба",
            onDismiss = { showAddRecordDialog = false },
            onSave = { date, qty, price, paid ->
                viewModel.addDeliveryRecord(date, qty, price, paid)
                showAddRecordDialog = false
            }
        )
    }

    // Modal dialog to edit a record
    if (recordToEdit != null) {
        val editingRecord = recordToEdit!!
        RecordFormDialog(
            title = "Редактировать отгрузку",
            initialDate = editingRecord.dateString,
            initialQty = editingRecord.quantity.toString(),
            initialPrice = editingRecord.pricePerUnit.toString(),
            initialPaid = editingRecord.amountPaid.toString(),
            onDismiss = { recordToEdit = null },
            onSave = { date, qty, price, paid ->
                viewModel.updateDeliveryRecord(
                    recordId = editingRecord.id,
                    pointId = editingRecord.pointId,
                    dateString = date,
                    quantity = qty,
                    pricePerUnit = price,
                    amountPaid = paid,
                    originalTimestamp = editingRecord.timestamp
                )
                recordToEdit = null
            }
        )
    }

    // Modal dialog to delete a record
    if (recordToDelete != null) {
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            containerColor = SophisticatedDarkSurface,
            title = { Text("Удалить строку?", color = RoseRed, fontWeight = FontWeight.Bold) },
            text = { Text("Вы хотите безвозвратно удалить эту отгрузку из Excel ведомости?", color = TextOnDark) },
            confirmButton = {
                Button(
                    onClick = {
                        recordToDelete?.let { viewModel.deleteDeliveryRecord(it.id) }
                        recordToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseRed, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_delete_record")
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Отмена", color = TextSecondary)
                }
            }
        )
    }
}

// === EXCEL COMPONENTS ===
@Composable
fun ExcelHeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .height(40.dp)
            .border(0.5.dp, BorderNavy)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = SophisticatedGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ExcelDataCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    alignment: TextAlign = TextAlign.Start,
    color: Color = TextOnDark,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(44.dp)
            .border(0.5.dp, BorderNavy.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp),
        contentAlignment = when (alignment) {
            TextAlign.End -> Alignment.CenterEnd
            TextAlign.Center -> Alignment.Center
            else -> Alignment.CenterStart
        }
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 13.sp,
            fontWeight = fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = alignment
        )
    }
}

// === FORM DIALOG WITH CONTEXT PICKERS ===
@Composable
fun RecordFormDialog(
    title: String,
    initialDate: String = "",
    initialQty: String = "",
    initialPrice: String = "1500", // Standard default flatbread price som / rub
    initialPaid: String = "",
    onDismiss: () -> Unit,
    onSave: (dateStr: String, qty: Int, priceUnit: Double, paid: Double) -> Unit
) {
    var dateString by remember { mutableStateOf(initialDate.ifBlank {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        sdf.format(Date())
    }) }
    var quantityInput by remember { mutableStateOf(initialQty) }
    var priceInput by remember { mutableStateOf(initialPrice) }
    var paidInput by remember { mutableStateOf(initialPaid) }

    var errorMsg by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val parsedDate = try {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        sdf.parse(dateString) ?: Date()
    } catch (e: Exception) {
        Date()
    }
    val calendar = Calendar.getInstance().apply { time = parsedDate }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            // Format nice string
            dateString = String.format("%02d.%02d.%d", day, month + 1, year)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SophisticatedDarkSurface,
        title = { Text(title, color = SophisticatedGold, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Number 1: Date representation
                OutlinedTextField(
                    value = dateString,
                    onValueChange = { dateString = it },
                    label = { Text("Число (Дата)") },
                    trailingIcon = {
                        IconButton(onClick = { datePickerDialog.show() }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Pick Date", tint = SophisticatedGold)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("form_date_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SophisticatedGold,
                        unfocusedBorderColor = BorderNavy,
                        focusedLabelColor = SophisticatedGold
                    )
                )

                // Number 2: Quantity
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it },
                    label = { Text("Количество товара") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("form_qty_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SophisticatedGold,
                        unfocusedBorderColor = BorderNavy,
                        focusedLabelColor = SophisticatedGold
                    )
                )

                // Number 3: Price per Unit
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it },
                    label = { Text("Цена за 1 штуку") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("form_price_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SophisticatedGold,
                        unfocusedBorderColor = BorderNavy,
                        focusedLabelColor = SophisticatedGold
                    )
                )

                // Number 4: Paid Amount
                OutlinedTextField(
                    value = paidInput,
                    onValueChange = { paidInput = it },
                    label = { Text("Сколько дал денег этот базар") },
                    placeholder = { Text("Оставьте 0 или введите сумму") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("form_paid_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SophisticatedGold,
                        unfocusedBorderColor = BorderNavy,
                        focusedLabelColor = SophisticatedGold
                    )
                )

                // Live dynamic auto summation indicator to respect Excel visual formula feel
                val autoQty = quantityInput.toIntOrNull() ?: 0
                val autoPrice = priceInput.toDoubleOrNull() ?: 0.0
                val autoTotal = autoQty * autoPrice
                val autoPaid = paidInput.toDoubleOrNull() ?: 0.0
                val autoDebt = autoTotal - autoPaid

                Card(
                    colors = CardDefaults.cardColors(containerColor = SophisticatedDarkBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Сумма (авто):", fontSize = 12.sp, color = TextSecondary)
                            Text(String.format("%,.1f сум", autoTotal), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Остающийся долг:", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                text = String.format("%,.1f сум", autoDebt),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (autoDebt > 0) RoseRed else EmeraldGreen
                            )
                        }
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = RoseRed, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = quantityInput.toIntOrNull()
                    val p = priceInput.toDoubleOrNull()
                    val paidVal = if (paidInput.isBlank()) 0.0 else paidInput.toDoubleOrNull()

                    if (q == null || q <= 0) {
                        errorMsg = "Введите корректное количество товара (целое число > 0)"
                    } else if (p == null || p < 0.0) {
                        errorMsg = "Введите корректную цену за 1 штуку"
                    } else if (paidVal == null || paidVal < 0.0) {
                        errorMsg = "Введите корректную оплату базара (например, 0 или число)"
                    } else {
                        onSave(dateString, q, p, paidVal)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SophisticatedGold, contentColor = SophisticatedDarkBg),
                modifier = Modifier.testTag("form_confirm_button")
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = TextSecondary)
            }
        }
    )
}

// === FINANCIAL METRICS PANEL ===
@Composable
fun FinancialTotalsWidget(records: List<DeliveryRecord>) {
    var selectedPeriod by remember { mutableStateOf(PeriodType.TODAY) }

    // Start-time thresholds mapping
    val todayStart = getStartOfToday()
    val weekStart = getStartOfWeek()
    val monthStart = getStartOfMonth()

    val filteredRecords = records.filter {
        when (selectedPeriod) {
            PeriodType.TODAY -> it.timestamp >= todayStart
            PeriodType.WEEK -> it.timestamp >= weekStart
            PeriodType.MONTH -> it.timestamp >= monthStart
        }
    }

    val paidSum = filteredRecords.sumOf { it.amountPaid }
    val debtSum = filteredRecords.sumOf { it.debtRemaining }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderNavy, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SophisticatedDarkSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Финансовые итоги",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SophisticatedGold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tab toggler between Today, Week, Month
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SophisticatedDarkBg)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PeriodTabButton(
                    text = "Сегодня",
                    isSelected = selectedPeriod == PeriodType.TODAY,
                    onClick = { selectedPeriod = PeriodType.TODAY },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                PeriodTabButton(
                    text = "Неделя",
                    isSelected = selectedPeriod == PeriodType.WEEK,
                    onClick = { selectedPeriod = PeriodType.WEEK },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                PeriodTabButton(
                    text = "Месяц",
                    isSelected = selectedPeriod == PeriodType.MONTH,
                    onClick = { selectedPeriod = PeriodType.MONTH },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Results indicators row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Внесенная оплата", fontSize = 11.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format("%,.0fсум", paidSum),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreen
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(BorderNavy)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Остался долг", fontSize = 11.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format("%,.0fсум", debtSum),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (debtSum > 0) RoseRed else EmeraldGreen
                    )
                }
            }
        }
    }
}

@Composable
fun PeriodTabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isSelected) SophisticatedDarkSurface else Color.Transparent
    val textCol = if (isSelected) SophisticatedGold else TextSecondary

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textCol
        )
    }
}

// Vector asset icon drawer representing traditional bakery store
@Composable
fun imageOfBakeryStore(): androidx.compose.ui.graphics.vector.ImageVector {
    return Icons.Default.Home // Returning standard home icon which looks acts as nice building / stall icon
}
