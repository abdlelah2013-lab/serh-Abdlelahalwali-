package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.InvoiceEntity
import com.example.ui.MainUiState

@Composable
fun InvoicesScreen(
    uiState: MainUiState,
    onSearchChange: (String) -> Unit,
    onAddInvoice: (String, Double, Double, String, String) -> Unit,
    onDeleteInvoice: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedStatusFilter by remember { mutableStateOf("الكل") }
    var printingInvoice by remember { mutableStateOf<InvoiceEntity?>(null) }

    val statusOptions = listOf("الكل", "مدفوع", "جزئي", "غير مدفوع")

    val filteredInvoices = uiState.invoices.filter { inv ->
        val matchesSearch = inv.patientName.contains(uiState.searchQuery, ignoreCase = true) ||
                inv.id.toString().contains(uiState.searchQuery)
        val matchesStatus = selectedStatusFilter == "الكل" || inv.status == selectedStatusFilter
        matchesSearch && matchesStatus
    }

    val totalRevenue = uiState.invoices.sumOf { it.paidAmount }
    val totalPending = uiState.invoices.sumOf { it.totalAmount - it.paidAmount }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Text(
                text = "إدارة الفواتير والمحاسبة المالية 🧾",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            // Financial Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("financial_summary_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "إجمالي التحصيل المالي",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
                        )
                        Text(
                            text = "${totalRevenue.toInt()} ر.س",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "المبالغ المتبقية / الآجلة",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
                        )
                        Text(
                            text = "${totalPending.toInt()} ر.س",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (totalPending > 0) Color(0xFFB91C1C) else Color(0xFF15803D)
                            )
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("invoice_search_input"),
                placeholder = { Text("بحث باسم المريض أو رقم الفاتورة...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Status Filters
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statusOptions) { status ->
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = { selectedStatusFilter = status },
                        label = { Text(status) }
                    )
                }
            }

            Text(
                text = "عدد الفواتير المعروضة: ${filteredInvoices.size}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )

            if (filteredInvoices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد فواتير مطابقة للشروط",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredInvoices) { invoice ->
                        InvoiceCard(
                            invoice = invoice,
                            onPrintClick = { printingInvoice = invoice },
                            onDeleteClick = { onDeleteInvoice(invoice.id) }
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_invoice_fab"),
            containerColor = MaterialTheme.colorScheme.secondary
        ) {
            Icon(Icons.Default.Add, contentDescription = "إصدار فاتورة جديدة", tint = Color.White)
        }

        // Add Invoice Dialog
        if (showAddDialog) {
            AddInvoiceDialog(
                patients = uiState.patients.map { it.fullName },
                onDismiss = { showAddDialog = false },
                onConfirm = { patientName, total, paid, status, items ->
                    onAddInvoice(patientName, total, paid, status, items)
                    showAddDialog = false
                }
            )
        }

        // Receipt Printing Simulator Dialog
        printingInvoice?.let { inv ->
            ReceiptPrintDialog(
                invoice = inv,
                onDismiss = { printingInvoice = null }
            )
        }
    }
}

@Composable
fun InvoiceCard(
    invoice: InvoiceEntity,
    onPrintClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val statusColor = when (invoice.status) {
        "مدفوع" -> Color(0xFFDCFCE7)
        "جزئي" -> Color(0xFFFEF08A)
        else -> Color(0xFFFEE2E2)
    }

    val statusTextColor = when (invoice.status) {
        "مدفوع" -> Color(0xFF15803D)
        "جزئي" -> Color(0xFFA16207)
        else -> Color(0xFFB91C1C)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("invoice_card_${invoice.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "فاتورة رقم #${invoice.id}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "المريض: ${invoice.patientName}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.DarkGray)
                        )
                    }
                }

                Surface(
                    color = statusColor,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = invoice.status,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = statusTextColor
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "تفاصيل الخدمة: ${invoice.itemsJson}",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "المبلغ الإجمالي: ${invoice.totalAmount} ر.س | المدفوع: ${invoice.paidAmount} ر.س",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "التاريخ: ${invoice.date}",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
                    )
                }

                Row {
                    OutlinedButton(
                        onClick = onPrintClick,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("print_invoice_btn_${invoice.id}")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "طباعة", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("طباعة", fontSize = 12.sp)
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@Composable
fun AddInvoiceDialog(
    patients: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (patientName: String, total: Double, paid: Double, status: String, items: String) -> Unit
) {
    var patientName by remember { mutableStateOf(if (patients.isNotEmpty()) patients.first() else "") }
    var itemsSummary by remember { mutableStateOf("كشف طبي عام + فحوصات مخبرية") }
    var totalText by remember { mutableStateOf("250.0") }
    var paidText by remember { mutableStateOf("250.0") }
    var status by remember { mutableStateOf("مدفوع") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إصدار فاتورة خدمة جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("اسم المريض *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_invoice_patient")
                )
                OutlinedTextField(
                    value = itemsSummary,
                    onValueChange = { itemsSummary = it },
                    label = { Text("الخدمات والأدوية المقدمة") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = totalText,
                        onValueChange = { totalText = it },
                        label = { Text("الإجمالي (ر.س)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it },
                        label = { Text("المدفوع (ر.س)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = status,
                    onValueChange = { status = it },
                    label = { Text("الحالة (مدفوع / جزئي / غير مدفوع)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElevatedButton(
                onClick = {
                    val total = totalText.toDoubleOrNull() ?: 0.0
                    val paid = paidText.toDoubleOrNull() ?: 0.0
                    onConfirm(patientName, total, paid, status, itemsSummary)
                },
                modifier = Modifier.testTag("btn_save_invoice")
            ) {
                Text("إصدار وطباعة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun ReceiptPrintDialog(
    invoice: InvoiceEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Print, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("معاينة الفاتورة والطباعة", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "المركز الطبي المتكامل 🏥",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(text = "رقم الفاتورة: #${invoice.id}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "التاريخ: ${invoice.date}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "اسم المريض: ${invoice.patientName}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Text(text = "الخدمات: ${invoice.itemsJson}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("الإجمالي:", fontWeight = FontWeight.Bold)
                        Text("${invoice.totalAmount} ر.س", fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("المدفوع:")
                        Text("${invoice.paidAmount} ر.س")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("المتبقي:")
                        Text("${invoice.totalAmount - invoice.paidAmount} ر.س", color = Color.Red)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "شيك المحاسبة / التوقيع: ________________", style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            ElevatedButton(onClick = onDismiss) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("إرسال للطابعة المحمولة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
