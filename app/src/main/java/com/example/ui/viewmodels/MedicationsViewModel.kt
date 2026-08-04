package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MedicationEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicationsViewModel(private val repository: MedicalRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val medications: StateFlow<List<MedicationEntity>> = combine(
        repository.allMedications,
        _searchQuery
    ) { meds, query ->
        if (query.isBlank()) {
            meds
        } else {
            meds.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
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

    val lowStockMedications: StateFlow<List<MedicationEntity>> = repository.lowStockMedications
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addMedication(name: String, category: String, quantity: Int, expiryDate: String, price: Double, threshold: Int, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            if (name.isBlank()) {
                onComplete("يرجى إدخال اسم الدواء")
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
            onComplete("تم إضافة الدواء للمخزون")
        }
    }

    fun restockMedication(medication: MedicationEntity, additionalQty: Int, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.updateMedication(medication.copy(quantity = medication.quantity + additionalQty))
            onComplete("تم زيادة كمية المخزون للدواء")
        }
    }

    fun deleteMedication(id: Long, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.deleteMedication(id)
            onComplete("تم حذف الدواء من المخزون")
        }
    }
}
