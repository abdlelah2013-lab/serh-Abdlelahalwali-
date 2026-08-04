package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppointmentEntity
import com.example.data.local.EmployeeEntity
import com.example.data.local.InvoiceEntity
import com.example.data.local.MedicalDatabase
import com.example.data.local.MedicationEntity
import com.example.data.local.PatientEntity
import com.example.data.repository.DashboardStats
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = true,
    val stats: DashboardStats = DashboardStats(),
    val patients: List<PatientEntity> = emptyList(),
    val employees: List<EmployeeEntity> = emptyList(),
    val medications: List<MedicationEntity> = emptyList(),
    val lowStockMedications: List<MedicationEntity> = emptyList(),
    val invoices: List<InvoiceEntity> = emptyList(),
    val appointments: List<AppointmentEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedTab: Int = 0,
    val userMessage: String? = null
)

class MedicalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MedicalRepository
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val db = MedicalDatabase.getDatabase(application)
        repository = MedicalRepository(
            db.patientDao(),
            db.employeeDao(),
            db.medicationDao(),
            db.invoiceDao(),
            db.appointmentDao()
        )

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            refreshStats()
            observeData()
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.allPatients.catch { }.collect { list ->
                _uiState.update { it.copy(patients = list, isLoading = false) }
            }
        }
        viewModelScope.launch {
            repository.allEmployees.catch { }.collect { list ->
                _uiState.update { it.copy(employees = list) }
            }
        }
        viewModelScope.launch {
            repository.allMedications.catch { }.collect { list ->
                _uiState.update { it.copy(medications = list) }
            }
        }
        viewModelScope.launch {
            repository.lowStockMedications.catch { }.collect { list ->
                _uiState.update { it.copy(lowStockMedications = list) }
            }
        }
        viewModelScope.launch {
            repository.allInvoices.catch { }.collect { list ->
                _uiState.update { it.copy(invoices = list) }
            }
        }
        viewModelScope.launch {
            repository.allAppointments.catch { }.collect { list ->
                _uiState.update { it.copy(appointments = list) }
            }
        }
    }

    fun refreshStats() {
        viewModelScope.launch {
            val stats = repository.getDashboardStats()
            _uiState.update { it.copy(stats = stats) }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    // Patients Actions
    fun addPatient(fullName: String, phone: String, birthDate: String, bloodType: String, allergies: String?) {
        viewModelScope.launch {
            if (fullName.isBlank() || phone.isBlank()) {
                _uiState.update { it.copy(userMessage = "يرجى أدخال اسم المريض ورقم الهاتف") }
                return@launch
            }
            val patient = PatientEntity(
                fullName = fullName,
                phone = phone,
                birthDate = birthDate.ifBlank { "غير محدد" },
                bloodType = bloodType.ifBlank { "O+" },
                allergies = allergies
            )
            repository.addPatient(patient)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم إضافة المريض بنجاح") }
        }
    }

    fun deletePatient(id: Long) {
        viewModelScope.launch {
            repository.deletePatient(id)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم حذف بيانات المريض") }
        }
    }

    // Employee Actions
    fun addEmployee(fullName: String, position: String, salary: Double, phone: String) {
        viewModelScope.launch {
            if (fullName.isBlank() || phone.isBlank()) {
                _uiState.update { it.copy(userMessage = "يرجى أدخال اسم الموظف ورقم الهاتف") }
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
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم إضافة الموظف بنجاح") }
        }
    }

    fun toggleEmployeeActive(employee: EmployeeEntity) {
        viewModelScope.launch {
            repository.updateEmployee(employee.copy(isActive = !employee.isActive))
            _uiState.update { it.copy(userMessage = "تم تحديث حالة الموظف") }
        }
    }

    fun deleteEmployee(id: Long) {
        viewModelScope.launch {
            repository.deleteEmployee(id)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم حذف الموظف") }
        }
    }

    // Medication Actions
    fun addMedication(name: String, category: String, quantity: Int, expiryDate: String, price: Double, threshold: Int = 10) {
        viewModelScope.launch {
            if (name.isBlank()) {
                _uiState.update { it.copy(userMessage = "يرجى إدخال اسم الدواء") }
                return@launch
            }
            val medication = MedicationEntity(
                name = name,
                category = category.ifBlank { "عادي" },
                quantity = quantity,
                expiryDate = expiryDate.ifBlank { "2027-12-31" },
                price = price,
                threshold = threshold
            )
            repository.addMedication(medication)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم إضافة الدواء للمخزون") }
        }
    }

    fun restockMedication(medication: MedicationEntity, additionalQty: Int) {
        viewModelScope.launch {
            repository.updateMedication(medication.copy(quantity = medication.quantity + additionalQty))
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم زيادة كمية المخزون للدواء") }
        }
    }

    fun deleteMedication(id: Long) {
        viewModelScope.launch {
            repository.deleteMedication(id)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم حذف الدواء من المخزون") }
        }
    }

    // Invoice Actions
    fun addInvoice(patientName: String, totalAmount: Double, paidAmount: Double, status: String, itemsSummary: String) {
        viewModelScope.launch {
            if (patientName.isBlank() || totalAmount <= 0) {
                _uiState.update { it.copy(userMessage = "يرجى اختيار مريض وإدخال مبلغ صحيح") }
                return@launch
            }
            val invoice = InvoiceEntity(
                patientId = 1,
                patientName = patientName,
                totalAmount = totalAmount,
                paidAmount = paidAmount,
                status = status,
                date = "2026-08-03",
                itemsJson = itemsSummary
            )
            repository.addInvoice(invoice)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم إصدار الفاتورة بنجاح") }
        }
    }

    fun deleteInvoice(id: Long) {
        viewModelScope.launch {
            repository.deleteInvoice(id)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم إغلاق/حذف الفاتورة") }
        }
    }

    // Appointment Actions
    fun addAppointment(patientName: String, doctorName: String, date: String, time: String, department: String, notes: String?) {
        viewModelScope.launch {
            if (patientName.isBlank() || doctorName.isBlank()) {
                _uiState.update { it.copy(userMessage = "يرجى اختيار المريض والدكتور") }
                return@launch
            }
            val appointment = AppointmentEntity(
                patientId = 1,
                patientName = patientName,
                doctorName = doctorName,
                date = date.ifBlank { "2026-08-04" },
                time = time.ifBlank { "09:00 ص" },
                department = department.ifBlank { "الطب العام" },
                status = "قيد الانتظار",
                notes = notes
            )
            repository.addAppointment(appointment)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم حجز الموعد بنجاح") }
        }
    }

    fun updateAppointmentStatus(appointment: AppointmentEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(status = newStatus))
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم تحديث حالة الموعد إلى: $newStatus") }
        }
    }

    fun deleteAppointment(id: Long) {
        viewModelScope.launch {
            repository.deleteAppointment(id)
            refreshStats()
            _uiState.update { it.copy(userMessage = "تم حذف الموعد") }
        }
    }
}
