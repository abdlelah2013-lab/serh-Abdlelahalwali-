package com.example

import android.app.Application
import com.example.data.local.MedicalDatabase
import com.example.data.repository.MedicalRepository

class MedicalApp : Application() {
    val database by lazy { MedicalDatabase.getDatabase(this) }
    val repository by lazy { 
        MedicalRepository(
            database.patientDao(),
            database.employeeDao(),
            database.medicationDao(),
            database.invoiceDao(),
            database.appointmentDao(),
            database.labResultDao(),
            database.userAccountDao(),
            database.attendanceDao()
        )
    }
}
