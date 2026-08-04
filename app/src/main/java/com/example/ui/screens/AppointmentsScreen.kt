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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Person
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
import com.example.data.local.AppointmentEntity

import com.example.data.local.EmployeeEntity
import com.example.data.local.PatientEntity

@Composable
fun AppointmentsScreen(
    appointments: List<AppointmentEntity>,
    patients: List<PatientEntity>,
    employees: List<EmployeeEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddAppointment: (String, String, String, String, String, String?) -> Unit,
    onUpdateStatus: (AppointmentEntity, String) -> Unit,
    onDeleteAppointment: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedStatusFilter by remember { mutableStateOf("الكل") }

    val statusOptions = listOf("الكل", "قيد الانتظار", "مؤكد", "مكتمل", "ملغى")

    val filteredAppointments = appointments.filter { appt ->
        val matchesSearch = appt.patientName.contains(searchQuery, ignoreCase = true) ||
                appt.doctorName.contains(searchQuery, ignoreCase = true) ||
                appt.department.contains(searchQuery, ignoreCase = true)
        val matchesStatus = selectedStatusFilter == "الكل" || appt.status == selectedStatusFilter
        matchesSearch && matchesStatus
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
                text = "جدول المواعيد والعيادات 📅",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("appointment_search_input"),
                placeholder = { Text("بحث بالمريض، الطبيب أو العيادة...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )


            // Status Filter Chips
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
                text = "عدد المواعيد المسجلة: ${filteredAppointments.size}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )

            if (filteredAppointments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد مواعيد مطابقة",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredAppointments) { appt ->
                        AppointmentCard(
                            appointment = appt,
                            onUpdateStatus = { newStatus -> onUpdateStatus(appt, newStatus) },
                            onDelete = { onDeleteAppointment(appt.id) }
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
                .testTag("add_appointment_fab"),
            containerColor = Color(0xFF006A60)
        ) {
            Icon(Icons.Default.Add, contentDescription = "حجز موعد جديد", tint = Color.White)
        }

        // Add Appointment Dialog
        if (showAddDialog) {
            AddAppointmentDialog(
                patients = patients.map { it.fullName },
                doctors = employees.filter { it.position == "طبيب" }.map { it.fullName },
                onDismiss = { showAddDialog = false },
                onConfirm = { patient, doctor, date, time, dept, notes ->
                    onAddAppointment(patient, doctor, date, time, dept, notes)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AppointmentCard(
    appointment: AppointmentEntity,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (appointment.status) {
        "مؤكد" -> Color(0xFFDCFCE7)
        "قيد الانتظار" -> Color(0xFFFEF08A)
        "مكتمل" -> Color(0xFFE0F2FE)
        else -> Color(0xFFFEE2E2)
    }

    val statusTextColor = when (appointment.status) {
        "مؤكد" -> Color(0xFF15803D)
        "قيد الانتظار" -> Color(0xFFA16207)
        "مكتمل" -> Color(0xFF0369A1)
        else -> Color(0xFFB91C1C)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("appointment_card_${appointment.id}"),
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
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF006A60))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = appointment.patientName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "الطبيب: ${appointment.doctorName} • العيادة: ${appointment.department}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.DarkGray)
                        )
                    }
                }

                Surface(
                    color = statusColor,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = appointment.status,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = statusTextColor
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "التاريخ والوقت: ${appointment.date} (${appointment.time})",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF006A60))
                )
                appointment.notes?.let {
                    Text(text = "ملاحظات: $it", style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action buttons to change status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (appointment.status != "مؤكد") {
                        OutlinedButton(
                            onClick = { onUpdateStatus("مؤكد") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_confirm_appt_${appointment.id}")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("تأكيد", fontSize = 11.sp)
                        }
                    }
                    if (appointment.status != "مكتمل") {
                        OutlinedButton(
                            onClick = { onUpdateStatus("مكتمل") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_complete_appt_${appointment.id}")
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("إكمال", fontSize = 11.sp)
                        }
                    }
                    if (appointment.status != "ملغى") {
                        OutlinedButton(
                            onClick = { onUpdateStatus("ملغى") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_cancel_appt_${appointment.id}")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("إلغاء", fontSize = 11.sp)
                        }
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف الموعد", tint = Color.Red.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
fun AddAppointmentDialog(
    patients: List<String>,
    doctors: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (patientName: String, doctorName: String, date: String, time: String, department: String, notes: String?) -> Unit
) {
    var patientName by remember { mutableStateOf(if (patients.isNotEmpty()) patients.first() else "") }
    var doctorName by remember { mutableStateOf(if (doctors.isNotEmpty()) doctors.first() else "د. محمد سعيد الغامدي") }
    var date by remember { mutableStateOf("2026-08-04") }
    var time by remember { mutableStateOf("10:00 ص") }
    var department by remember { mutableStateOf("الطب العام") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("حجز موعد طبي جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("اسم المريض *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_appt_patient")
                )
                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it },
                    label = { Text("اسم الطبيب المعالج *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_appt_doctor")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("التاريخ") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("الوقت") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("العيادة / القسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات / سبب الزيارة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElevatedButton(
                onClick = { onConfirm(patientName, doctorName, date, time, department, notes.ifBlank { null }) },
                modifier = Modifier.testTag("btn_save_appointment")
            ) {
                Text("تأكيد الحجز")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
