package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppointmentEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppointmentsViewModel(private val repository: MedicalRepository) : ViewModel() {
    val appointments: StateFlow<List<AppointmentEntity>> = repository.allAppointments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addAppointment(patientId: Long, doctorId: Long, patientName: String, doctorName: String, date: String, time: String, department: String, notes: String?, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            if (patientName.isBlank() || doctorName.isBlank()) {
                onComplete("يرجى اختيار المريض والدكتور")
                return@launch
            }
            val appointment = AppointmentEntity(
                patientId = patientId,
                doctorId = doctorId,
                patientName = patientName,
                doctorName = doctorName,
                date = date.ifBlank { "2026-08-04" },
                time = time.ifBlank { "09:00 ص" },
                department = department.ifBlank { "الطب العام" },
                status = "قيد الانتظار",
                notes = notes
            )
            repository.addAppointment(appointment)
            onComplete("تم حجز الموعد بنجاح")
        }
    }

    fun updateAppointmentStatus(appointment: AppointmentEntity, newStatus: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(status = newStatus))
            onComplete("تم تحديث حالة الموعد إلى: $newStatus")
        }
    }

    fun deleteAppointment(id: Long, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.deleteAppointment(id)
            onComplete("تم حذف الموعد")
        }
    }
}
