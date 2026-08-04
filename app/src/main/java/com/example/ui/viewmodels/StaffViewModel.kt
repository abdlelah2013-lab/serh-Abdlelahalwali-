package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.EmployeeEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StaffViewModel(private val repository: MedicalRepository) : ViewModel() {
    val employees: StateFlow<List<EmployeeEntity>> = repository.allEmployees
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEmployee(fullName: String, position: String, salary: Double, phone: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            if (fullName.isBlank() || phone.isBlank()) {
                onComplete("يرجى إدخال اسم الموظف ورقم الهاتف")
                return@launch
            }
            val employee = EmployeeEntity(
                fullName = fullName,
                position = position,
                salary = salary,
                hireDate = "2026-08-03",
                phone = phone,
                isActive = true
            )
            repository.addEmployee(employee)
            onComplete("تم إضافة الموظف بنجاح")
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
