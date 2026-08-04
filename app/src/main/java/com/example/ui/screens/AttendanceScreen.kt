package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AttendanceEntity
import com.example.data.local.EmployeeEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    employees: List<EmployeeEntity>,
    attendanceList: List<AttendanceEntity>,
    onRecordFingerprint: (EmployeeEntity) -> Unit,
    requestBiometricAuth: (title: String, subtitle: String, onSuccess: () -> Unit) -> Unit
) {
    var showScanDialog by remember { mutableStateOf(false) }
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "نظام البصمة والحضور 🕒",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "تسجيل حضور جديد",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "يرجى الضغط على الزر أدناه ثم اختيار الموظف لتسجيل البصمة",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { showScanDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("مسح البصمة الآن")
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "سجل الحضور اليومي",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (attendanceList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("لا يوجد سجلات حضور لهذا اليوم", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(attendanceList) { record ->
                    AttendanceItem(record, timeFormat)
                }
            }
        }
    }

    if (showScanDialog) {
        ScanFingerprintDialog(
            employees = employees.filter { it.isActive },
            onDismiss = { showScanDialog = false },
            onSelectEmployee = { emp ->
                requestBiometricAuth(
                    "تسجيل البصمة للموظف",
                    "يرجى مسح البصمة للموظف ${emp.fullName} للمتابعة"
                ) {
                    onRecordFingerprint(emp)
                    showScanDialog = false
                }
            }
        )
    }
}

@Composable
fun AttendanceItem(record: AttendanceEntity, timeFormat: SimpleDateFormat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = record.employeeName, fontWeight = FontWeight.Bold)
                Text(text = "التاريخ: ${record.date}", style = MaterialTheme.typography.bodySmall)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "دخول: ${timeFormat.format(Date(record.checkInTime))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF16A34A)
                )
                record.checkOutTime?.let {
                    Text(
                        text = "خروج: ${timeFormat.format(Date(it))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Red
                    )
                } ?: Text(
                    text = "لم يتم الخروج",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ScanFingerprintDialog(
    employees: List<EmployeeEntity>,
    onDismiss: () -> Unit,
    onSelectEmployee: (EmployeeEntity) -> Unit
) {
    var selectedEmp by remember { mutableStateOf<EmployeeEntity?>(null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                if (selectedEmp == null) "اختر الموظف للمسح" else "ضع الإصبع على الحساس",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (selectedEmp == null) {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(employees) { emp ->
                            ListItem(
                                headlineContent = { Text(emp.fullName) },
                                supportingContent = { Text(emp.position) },
                                leadingContent = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Fingerprint, contentDescription = null)
                                    }
                                },
                                modifier = Modifier.clickable { selectedEmp = emp }
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 24.dp)
                    ) {
                        Text(
                            text = selectedEmp?.fullName ?: "",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Scanner Visual
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .clickable { onSelectEmployee(selectedEmp!!) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            
                            // Pulse Animation Placeholder (simulated with a border)
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(Color.Transparent)
                                    .padding(2.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxSize(),
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                ) {}
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "اضغط على البصمة للمحاكاة",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (selectedEmp != null) {
                TextButton(onClick = { selectedEmp = null }) {
                    Text("رجوع للقائمة")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

