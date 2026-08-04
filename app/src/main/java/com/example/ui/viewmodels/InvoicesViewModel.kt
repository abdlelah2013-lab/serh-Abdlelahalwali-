package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.InvoiceEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InvoicesViewModel(private val repository: MedicalRepository) : ViewModel() {
    val invoices: StateFlow<List<InvoiceEntity>> = repository.allInvoices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addInvoice(patientName: String, totalAmount: Double, paidAmount: Double, status: String, itemsSummary: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            if (patientName.isBlank() || totalAmount <= 0) {
                onComplete("يرجى اختيار مريض وإدخال مبلغ صحيح")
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
            onComplete("تم إصدار الفاتورة بنجاح")
        }
    }

    fun deleteInvoice(id: Long, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            repository.deleteInvoice(id)
            onComplete("تم حذف الفاتورة")
        }
    }
}
