package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LabResultEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LaboratoryViewModel(private val repository: MedicalRepository) : ViewModel() {

    val labResults: StateFlow<List<LabResultEntity>> = repository.allLabResults
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addLabResult(
        patientId: Long,
        patientName: String,
        testName: String,
        resultValue: String,
        normalRange: String,
        date: String,
        doctorName: String,
        status: String,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (patientName.isBlank() || testName.isBlank()) {
                onComplete("يرجى إكمال بيانات التحليل")
                return@launch
            }
            val result = LabResultEntity(
                patientId = patientId,
                patientName = patientName,
                testName = testName,
                resultValue = resultValue,
                normalRange = normalRange,
                date = date,
                doctorName = doctorName,
                status = status
            )
            repository.insertLabResult(result)
            onComplete("تمت إضافة نتيجة التحليل بنجاح")
        }
    }

    fun deleteLabResult(id: Long, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.deleteLabResult(id)
            onComplete("تم حذف نتيجة التحليل")
        }
    }
}
