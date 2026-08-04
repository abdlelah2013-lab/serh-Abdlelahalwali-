package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.EmployeeEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.data.local.AttendanceEntity
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StaffViewModel(private val repository: MedicalRepository) : ViewModel() {
    val employees: StateFlow<List<EmployeeEntity>> = repository.allEmployees
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val attendance: StateFlow<List<AttendanceEntity>> = repository.allAttendance
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEmployee(fullName: String, position: String, salary: Double, phone: String, role: String = "موظف", onComplete: (String) -> Unit) {
        viewModelScope.launch {
            if (fullName.isBlank() || phone.isBlank()) {
                onComplete("يرجى إدخال اسم الموظف ورقم الهاتف")
                return@launch
            }
            val employee = EmployeeEntity(
                fullName = fullName,
                position = position,
                role = role,
                salary = salary,
                hireDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                phone = phone,
                isActive = true
            )
            repository.addEmployee(employee)
            onComplete("تم إضافة الموظف بنجاح")
        }
    }

    fun recordFingerprint(employee: EmployeeEntity, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val existing = repository.getAttendanceByEmployeeAndDate(employee.id, today)

            if (existing == null) {
                // Check-in
                val newAttendance = AttendanceEntity(
                    employeeId = employee.id,
                    employeeName = employee.fullName,
                    checkInTime = System.currentTimeMillis(),
                    date = today
                )
                repository.recordAttendance(newAttendance)
                onComplete("تم تسجيل حضور الموظف ${employee.fullName} بنجاح (بصمة)")
            } else if (existing.checkOutTime == null) {
                // Check-out
                val updated = existing.copy(checkOutTime = System.currentTimeMillis())
                repository.updateAttendance(updated)
                onComplete("تم تسجيل انصراف الموظف ${employee.fullName} بنجاح (بصمة)")
            } else {
                onComplete("تم تسجيل الحضور والانصراف مسبقاً لهذا اليوم")
            }
        }
    }

    fun toggleEmployeeActive(employee: EmployeeEntity, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.updateEmployee(employee.copy(isActive = !employee.isActive))
            onComplete("تم تحديث حالة الموظف")
        }
    }

    fun deleteEmployee(id: Long, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.deleteEmployee(id)
            onComplete("تم حذف الموظف")
        }
    }
}
