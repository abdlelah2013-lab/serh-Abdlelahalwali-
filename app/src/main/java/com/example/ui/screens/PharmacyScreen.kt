package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.MedicationEntity

@Composable
fun PharmacyScreen(
    medications: List<MedicationEntity>,
    lowStockMedications: List<MedicationEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddMedication: (String, String, Int, String, Double, Int) -> Unit,
    onRestock: (MedicationEntity, Int) -> Unit,
    onDeleteMedication: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("الكل") }

    val categories = listOf("الكل", "مسكنات", "مضادات حيوية", "معدة وغدد", "مضاد التهاب", "فيتامينات")

    val filteredMeds = if (selectedCategory == "الكل") {
        medications
    } else {
        medications.filter { it.category == selectedCategory }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Text(
                text = "إدارة صيدلية المركز والمخزون 💊",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            // Low stock warning banner if any
            if (lowStockMedications.isNotEmpty()) {
                Surface(
                    color = Color(0xFFFFF1F2),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFE11D48))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ينبهك النظام وجود ${lowStockMedications.size} أدوية وصل مخزونها للحد الأدنى!",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF9F1239),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("medication_search_input"),
                placeholder = { Text("بحث عن اسم الدواء أو التصنيف...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )


            // Category Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            Text(
                text = "عدد الأدوية المسجلة: ${filteredMeds.size}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )

            if (filteredMeds.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pharmacy_empty_1785885490081),
                            contentDescription = null,
                            modifier = Modifier.size(180.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "لا توجد أدوية مطابقة في الصيدلية",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.Gray),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "تأكد من كتابة الاسم بشكل صحيح أو أضف دواءً جديداً",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredMeds) { med ->
                        MedicationCard(
                            medication = med,
                            onRestock = { onRestock(med, 10) },
                            onDelete = { onDeleteMedication(med.id) }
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
                .testTag("add_medication_fab"),
            containerColor = Color(0xFF0284C7)
        ) {
            Icon(Icons.Default.Add, contentDescription = "إضافة دواء جديد", tint = Color.White)
        }

        // Add Medication Dialog
        if (showAddDialog) {
            AddMedicationDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, category, quantity, expiry, price, threshold ->
                    onAddMedication(name, category, quantity, expiry, price, threshold)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun MedicationCard(
    medication: MedicationEntity,
    onRestock: () -> Unit,
    onDelete: () -> Unit
) {
    val isLowStock = medication.quantity <= medication.threshold

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("med_card_${medication.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLowStock) Color(0xFFFFF1F2) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalPharmacy,
                        contentDescription = null,
                        tint = if (isLowStock) Color(0xFFE11D48) else Color(0xFF0284C7)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = medication.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "التصنيف: ${medication.category} • السعر: ${medication.price} ر.س",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                        )
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف الدواء", tint = Color.Red.copy(alpha = 0.6f))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stock Bar & Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "الكمية المتاحة: ${medication.quantity} عبوة (الحد الأدنى: ${medication.threshold})",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (isLowStock) Color(0xFF9F1239) else Color.DarkGray,
                            fontWeight = if (isLowStock) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val progress = (medication.quantity.toFloat() / 100f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = if (isLowStock) Color(0xFFE11D48) else Color(0xFF0284C7),
                        trackColor = Color.LightGray.copy(alpha = 0.4f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                OutlinedButton(
                    onClick = onRestock,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("restock_btn_${medication.id}")
                ) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تزويد +10", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "تاريخ الانتهاء: ${medication.expiryDate}",
                style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
            )
        }
    }
}

@Composable
fun AddMedicationDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, quantity: Int, expiryDate: String, price: Double, threshold: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("مسكنات") }
    var quantityText by remember { mutableStateOf("50") }
    var priceText by remember { mutableStateOf("25.0") }
    var expiryDate by remember { mutableStateOf("2027-12-31") }
    var thresholdText by remember { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة دواء جديد للصيدلية", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الدواء والتكيز *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_med_name")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("التصنيف (مثال: مضادات حيوية)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("الكمية") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("السعر (ر.س)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text("تاريخ انتهاء الصلاحية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = thresholdText,
                    onValueChange = { thresholdText = it },
                    label = { Text("حد التنبيه عند النقص (مثال: 10)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElevatedButton(
                onClick = {
                    val qty = quantityText.toIntOrNull() ?: 10
                    val price = priceText.toDoubleOrNull() ?: 10.0
                    val thresh = thresholdText.toIntOrNull() ?: 10
                    onConfirm(name, category, qty, expiryDate, price, thresh)
                },
                modifier = Modifier.testTag("btn_save_medication")
            ) {
                Text("حفظ الدواء")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
