package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PatientEntity

@Composable
fun PatientsScreen(
    patients: List<PatientEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddPatient: (String, String, String, String, String?) -> Unit,
    onDeletePatient: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedBloodFilter by remember { mutableStateOf("الكل") }
    var selectedPatientForDetail by remember { mutableStateOf<PatientEntity?>(null) }

    val bloodTypes = listOf("الكل", "A+", "O+", "B+", "B-", "AB+", "O-")

    val filteredPatients = if (selectedBloodFilter == "الكل") {
        patients
    } else {
        patients.filter { it.bloodType == selectedBloodFilter }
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
                text = "سجل المرضى وملفات الرعاية الصحية 📋",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("patient_search_input"),
                placeholder = { Text("بحث عن مريض باسم المريض أو رقم الهاتف...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )


            // Blood Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(bloodTypes) { bType ->
                    FilterChip(
                        selected = selectedBloodFilter == bType,
                        onClick = { selectedBloodFilter = bType },
                        label = { Text(bType) }
                    )
                }
            }

            Text(
                text = "إجمالي نتائج البحث: ${filteredPatients.size}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )

            if (filteredPatients.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_patients_empty_1785885476867),
                            contentDescription = null,
                            modifier = Modifier.size(180.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "لا يوجد مرضى مطابقين لشروط البحث",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.Gray),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "جرب البحث بكلمات مختلفة أو إضافة مريض جديد",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPatients) { patient ->
                        PatientCard(
                            patient = patient,
                            onDetailClick = { selectedPatientForDetail = patient },
                            onDeleteClick = { onDeletePatient(patient.id) }
                        )
                    }
                }
            }
        }

        // Floating Action Button to Add Patient
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_patient_fab"),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, contentDescription = "إضافة مريض جديد", tint = Color.White)
        }

        // Add Patient Dialog
        if (showAddDialog) {
            AddPatientDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, phone, birth, blood, allergies ->
                    onAddPatient(name, phone, birth, blood, allergies)
                    showAddDialog = false
                }
            )
        }

        // Patient Medical File Details Dialog
        selectedPatientForDetail?.let { patient ->
            PatientDetailModal(
                patient = patient,
                onDismiss = { selectedPatientForDetail = null }
            )
        }
    }
}

@Composable
fun PatientCard(
    patient: PatientEntity,
    onDetailClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("patient_card_${patient.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = patient.fullName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "رقم الهاتف: ${patient.phone}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = Color(0xFFE0F2FE),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "فصيلة الدم: ${patient.bloodType}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1)
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (!patient.allergies.isNull_or_blank()) {
                        Surface(
                            color = Color(0xFFFEE2E2),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "حساسية: ${patient.allergies}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB91C1C)
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onDetailClick, modifier = Modifier.testTag("patient_detail_btn_${patient.id}")) {
                Icon(Icons.Default.MedicalInformation, contentDescription = "الملف الطبي", tint = MaterialTheme.colorScheme.primary)
            }

            IconButton(onClick = onDeleteClick, modifier = Modifier.testTag("patient_delete_btn_${patient.id}")) {
                Icon(Icons.Default.Delete, contentDescription = "حذف المريض", tint = Color.Red.copy(alpha = 0.7f))
            }
        }
    }
}

private fun String?.isNull_or_blank(): Boolean {
    return this.isNullOrEmpty() || this.trim() == "لا يوجد"
}

@Composable
fun AddPatientDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, birthDate: String, bloodType: String, allergies: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("1990-01-01") }
    var bloodType by remember { mutableStateOf("O+") }
    var allergies by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل مريض جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم الكامل *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_patient_name")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_patient_phone")
                )
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it },
                    label = { Text("تاريخ الميلاد (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bloodType,
                    onValueChange = { bloodType = it },
                    label = { Text("فصيلة الدم (مثال: A+, O+)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("الحساسية الدوائية / الغذائية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElevatedButton(
                onClick = { onConfirm(name, phone, birthDate, bloodType, allergies) },
                modifier = Modifier.testTag("btn_save_patient")
            ) {
                Text("حفظ البيانات")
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
fun PatientDetailModal(
    patient: PatientEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MedicalInformation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("الملف الطبي للمريض", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow(label = "الاسم الكامل:", value = patient.fullName)
                DetailRow(label = "رقم الهاتف:", value = patient.phone)
                DetailRow(label = "تاريخ الميلاد:", value = patient.birthDate)
                DetailRow(label = "فصيلة الدم:", value = patient.bloodType)
                DetailRow(label = "ملاحظات الحساسية:", value = patient.allergies ?: "لا يوجد حساسية مسجلة")
                DetailRow(label = "تاريخ التسجيل بالمركز:", value = "2026-08-03")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق الملف")
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray))
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
    }
}
