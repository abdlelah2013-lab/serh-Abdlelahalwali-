package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.EmployeeEntity

@Composable
fun FingerprintScannerDialog(
    employees: List<EmployeeEntity>,
    onDismiss: () -> Unit,
    onSelectEmployee: (EmployeeEntity) -> Unit
) {
    var selectedEmp by remember { mutableStateOf<EmployeeEntity?>(null) }
    var scanStatus by remember { mutableStateOf<String?>(null) } // "success", "failure", or null
    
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
                                .background(
                                    when(scanStatus) {
                                        "success" -> Color.Green.copy(alpha = 0.1f)
                                        "failure" -> Color.Red.copy(alpha = 0.1f)
                                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    }
                                )
                                .clickable { 
                                    // Simulate scan
                                    val isSuccess = (0..10).random() > 1 // 90% success rate
                                    if (isSuccess) {
                                        scanStatus = "success"
                                        // Wait a bit to show success before calling callback
                                    } else {
                                        scanStatus = "failure"
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = when(scanStatus) {
                                    "success" -> Color.Green
                                    "failure" -> Color.Red
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        if (scanStatus == "success") {
                            Text("تم التعرف على البصمة بنجاح ✅", color = Color.DarkGray, fontWeight = FontWeight.Bold)
                            LaunchedEffect(Unit) {
                                kotlinx.coroutines.delay(1000)
                                onSelectEmployee(selectedEmp!!)
                            }
                        } else if (scanStatus == "failure") {
                            Text("فشل التعرف على البصمة! حاول مجدداً ❌", color = Color.Red)
                            Button(
                                onClick = { scanStatus = null },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("إعادة المحاولة")
                            }
                        } else {
                            Text(
                                text = "اضغط على البصمة للمحاكاة",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedEmp != null && scanStatus == null) {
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
