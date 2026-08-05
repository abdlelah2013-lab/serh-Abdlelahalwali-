package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AttendanceEntity
import com.example.data.local.EmployeeEntity
import java.text.SimpleDateFormat
import java.util.*
import com.example.ui.components.FingerprintScannerDialog
import com.example.util.ExcelExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    employees: List<EmployeeEntity>,
    attendanceList: List<AttendanceEntity>,
    onRecordFingerprint: (EmployeeEntity) -> Unit,
    requestBiometricAuth: (title: String, subtitle: String, onSuccess: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showScanDialog by remember { mutableStateOf(false) }
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    if (showScanDialog) {
        FingerprintScannerDialog(
            employees = employees,
            onDismiss = { showScanDialog = false },
            onSelectEmployee = {
                onRecordFingerprint(it)
                showScanDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "نظام البصمة والحضور 🕒",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            IconButton(onClick = { ExcelExporter.exportStaffData(context, employees, attendanceList) }) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = "تصدير السجل",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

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


