package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val phone: String,
    val birthDate: String,
    val bloodType: String,
    val allergies: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val position: String, // طبيب, ممرض, إداري, صيدلي
    val role: String = "موظف", // مدير النظام, إداري, موظف
    val salary: Double,
    val hireDate: String,
    val phone: String,
    val isActive: Boolean = true,
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val employeeId: Long?, // Null if just a system admin not linked to employee
    val username: String,
    val passwordHash: String,
    val role: String, // مدير النظام, إداري, موظف
    val lastLogin: Long = 0,
    val isFirstLogin: Boolean = false,
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val employeeId: Long,
    val employeeName: String,
    val checkInTime: Long,
    val checkOutTime: Long? = null,
    val date: String, // YYYY-MM-DD
    val type: String = "بصمة", // بصمة, يدوي
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: Int,
    val expiryDate: String,
    val price: Double,
    val threshold: Int = 10,
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val patientName: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val status: String, // "مدفوع", "جزئي", "غير مدفوع"
    val date: String,
    val itemsJson: String,
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val doctorId: Long,
    val patientName: String,
    val doctorName: String,
    val date: String,
    val time: String,
    val department: String,
    val status: String, // "مؤكد", "قيد الانتظار", "مكتمل", "ملغى"
    val notes: String? = null,
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "lab_results")
data class LabResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val patientName: String,
    val testName: String,
    val resultValue: String,
    val normalRange: String,
    val date: String,
    val doctorName: String,
    val status: String, // "نهائي", "مبدئي", "قيد المعالجة"
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)
