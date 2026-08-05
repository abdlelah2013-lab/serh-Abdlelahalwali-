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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AttendanceEntity
import com.example.data.local.EmployeeEntity
import com.example.util.ExcelExporter

@Composable
fun EmployeesScreen(
    employees: List<EmployeeEntity>,
    attendance: List<AttendanceEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddEmployee: (String, String, Double, String, String) -> Unit,
    onToggleActive: (EmployeeEntity) -> Unit,
    onDeleteEmployee: (Long) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedPositionFilter by remember { mutableStateOf("الكل") }

    val positions = listOf("الكل", "طبيب", "ممرض", "صيدلي", "إداري")

    val filteredEmployees = employees.filter { emp ->
        val matchesSearch = emp.fullName.contains(searchQuery, ignoreCase = true) ||
                emp.phone.contains(searchQuery)
        val matchesPosition = selectedPositionFilter == "الكل" || emp.position == selectedPositionFilter
        matchesSearch && matchesPosition
    }

    val totalSalaries = employees.filter { it.isActive }.sumOf { it.salary }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "إدارة الكادر والموظفين 👨‍⚕️",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )

                OutlinedButton(
                    onClick = { ExcelExporter.exportStaffData(context, employees, attendance) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF16A34A)),
                    modifier = Modifier.testTag("export_excel_button")
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تصدير Excel", fontSize = 12.sp)
                }
            }

            // Total Salary Budget Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("salary_budget_card"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E8FF)),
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
                            text = "إجمالي ميزانية الرواتب الشهرية",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF6B21A8))
                        )
                        Text(
                            text = "${totalSalaries.toInt()} ر.س",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF581C87)
                            )
                        )
                    }

                    Surface(
                        color = Color(0xFFE9D5FF),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${employees.count { it.isActive }} موظف نشط",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B21A8)
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                    .testTag("employee_search_input"),
                placeholder = { Text("بحث عن اسم الموظف أو الهاتف...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث") },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )


            // Position Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(positions) { pos ->
                    FilterChip(
                        selected = selectedPositionFilter == pos,
                        onClick = { selectedPositionFilter = pos },
                        label = { Text(pos) }
                    )
                }
            }

            Text(
                text = "عدد الموظفين: ${filteredEmployees.size}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )

            if (filteredEmployees.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا يوجد موظفين مطابقين",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredEmployees) { emp ->
                        EmployeeCard(
                            employee = emp,
                            onToggleActive = { onToggleActive(emp) },
                            onDelete = { onDeleteEmployee(emp.id) }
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
                .testTag("add_employee_fab"),
            containerColor = Color(0xFF9333EA)
        ) {
            Icon(Icons.Default.Add, contentDescription = "إضافة موظف جديد", tint = Color.White)
        }

        // Add Employee Dialog
        if (showAddDialog) {
            AddEmployeeDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, pos, salary, phone, role ->
                    onAddEmployee(name, pos, salary, phone, role)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun EmployeeCard(
    employee: EmployeeEntity,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("employee_card_${employee.id}"),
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
                    .background(Color(0xFFF3E8FF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Badge,
                    contentDescription = null,
                    tint = Color(0xFF9333EA)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = employee.fullName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "الوظيفة: ${employee.position} | الصلاحية: ${employee.role}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.DarkGray)
                )
                Text(
                    text = "الراتب: ${employee.salary.toInt()} ر.س | الهاتف: ${employee.phone}",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (employee.isActive) "نشط" else "معطل",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (employee.isActive) Color(0xFF16A34A) else Color.Red,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = employee.isActive,
                        onCheckedChange = { onToggleActive() },
                        modifier = Modifier.testTag("switch_employee_active_${employee.id}")
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
fun AddEmployeeDialog(
    onDismiss: () -> Unit,
    onConfirm: (fullName: String, position: String, salary: Double, phone: String, role: String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("طبيب") }
    var salaryText by remember { mutableStateOf("12000.0") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("موظف") }

    val roles = listOf("مدير النظام", "إداري", "موظف")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة موظف / طبيب جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("الاسم الكامل والتخصص *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_emp_name")
                )
                OutlinedTextField(
                    value = position,
                    onValueChange = { position = it },
                    label = { Text("المسمى الوظيفي (طبيب/ممرض/صيدلي/إداري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text("الصلاحيات والنظام:", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(roles) { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r) }
                        )
                    }
                }

                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { salaryText = it },
                    label = { Text("الراتب الشهري (ر.س)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم التواصل *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_emp_phone")
                )
            }
        },
        confirmButton = {
            ElevatedButton(
                onClick = {
                    val salary = salaryText.toDoubleOrNull() ?: 5000.0
                    onConfirm(fullName, position, salary, phone, role)
                },
                modifier = Modifier.testTag("btn_save_employee")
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
