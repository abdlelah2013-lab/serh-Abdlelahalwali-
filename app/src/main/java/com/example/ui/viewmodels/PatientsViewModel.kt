package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PatientEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PatientsViewModel(private val repository: MedicalRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val patients: StateFlow<List<PatientEntity>> = combine(
        repository.allPatients,
        _searchQuery
    ) { patients, query ->
        if (query.isBlank()) {
            patients
        } else {
            patients.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                        it.phone.contains(query) ||
                        it.id.toString().contains(query)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun addPatient(fullName: String, phone: String, birthDate: String, bloodType: String, allergies: String?, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            if (fullName.isBlank() || phone.isBlank()) {
                onComplete("يرجى إدخال اسم المريض ورقم الهاتف")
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
            onComplete("تم إضافة المريض بنجاح")
        }
    }

    fun deletePatient(id: Long, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.deletePatient(id)
            onComplete("تم حذف بيانات المريض")
        }
    }
}
