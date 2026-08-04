package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.MedicalRepository

class MedicalViewModelFactory(private val repository: MedicalRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(PatientsViewModel::class.java) -> PatientsViewModel(repository) as T
            modelClass.isAssignableFrom(StaffViewModel::class.java) -> StaffViewModel(repository) as T
            modelClass.isAssignableFrom(MedicationsViewModel::class.java) -> MedicationsViewModel(repository) as T
            modelClass.isAssignableFrom(InvoicesViewModel::class.java) -> InvoicesViewModel(repository) as T
            modelClass.isAssignableFrom(AppointmentsViewModel::class.java) -> AppointmentsViewModel(repository) as T
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repository) as T
            modelClass.isAssignableFrom(LaboratoryViewModel::class.java) -> LaboratoryViewModel(repository) as T
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
