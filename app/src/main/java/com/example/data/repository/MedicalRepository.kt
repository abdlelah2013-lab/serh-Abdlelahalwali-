package com.example.data.repository

import com.example.data.local.AppointmentDao
import com.example.data.local.AppointmentEntity
import com.example.data.local.EmployeeDao
import com.example.data.local.EmployeeEntity
import com.example.data.local.InvoiceDao
import com.example.data.local.InvoiceEntity
import com.example.data.local.MedicationDao
import com.example.data.local.MedicationEntity
import com.example.data.local.LabResultDao
import com.example.data.local.LabResultEntity
import com.example.data.local.AttendanceDao
import com.example.data.local.AttendanceEntity
import com.example.data.local.UserAccountDao
import com.example.data.local.UserAccountEntity
import com.example.data.local.PatientDao
import com.example.data.local.PatientEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

data class DashboardStats(
    val totalPatients: Int = 0,
    val totalEmployees: Int = 0,
    val totalMedications: Int = 0,
    val todayRevenue: Double = 0.0,
    val lowStockCount: Int = 0,
    val totalAppointments: Int = 0,
    val pendingAppointments: Int = 0
)

class MedicalRepository(
    private val patientDao: PatientDao,
    private val employeeDao: EmployeeDao,
    private val medicationDao: MedicationDao,
    private val invoiceDao: InvoiceDao,
    private val appointmentDao: AppointmentDao,
    private val labResultDao: LabResultDao,
    private val userAccountDao: UserAccountDao,
    private val attendanceDao: AttendanceDao
) {
    private val db = FirebaseFirestore.getInstance()

    suspend fun ensureInitialData() = withContext(Dispatchers.IO) {
        if (userAccountDao.getCount() == 0) {
            seedData()
        }
    }

    private suspend fun seedData() {
        // Seed Admin User
        val admin = UserAccountEntity(
            employeeId = null,
            username = "admin",
            passwordHash = "admin123", // In real app, use hashing
            role = "مدير النظام"
        )
        userAccountDao.insertUser(admin)

        // Seed Employees with Roles and Salaries
        val employees = listOf(
            EmployeeEntity(fullName = "د. أحمد علي", position = "طبيب عام", role = "إداري", salary = 15000.0, phone = "0501234567", hireDate = "2023-01-01"),
            EmployeeEntity(fullName = "سارة محمد", position = "ممرضة رئيسية", role = "موظف", salary = 8000.0, phone = "0507654321", hireDate = "2023-02-15"),
            EmployeeEntity(fullName = "خالد حسن", position = "محاسب", role = "موظف", salary = 7500.0, phone = "0501112223", hireDate = "2023-03-10")
        )
        employees.forEach { employeeDao.insertEmployee(it) }

        // Seed Medications
        val meds = listOf(
            MedicationEntity(name = "باندول", category = "مسكن", quantity = 100, expiryDate = "2026-12-01", price = 15.0, threshold = 20),
            MedicationEntity(name = "أوميبرازول", category = "معدة", quantity = 50, expiryDate = "2025-10-15", price = 45.0, threshold = 10),
            MedicationEntity(name = "أوجمينتين", category = "مضاد حيوي", quantity = 30, expiryDate = "2025-05-20", price = 85.0, threshold = 5)
        )
        meds.forEach { medicationDao.insertMedication(it) }
        
        // Initial Sync after seeding
        syncWithFirestore()
    }

    suspend fun syncWithFirestore() = withContext(Dispatchers.IO) {
        try {
            syncPatients()
            syncAppointments()
            syncMedications()
            syncInvoices()
            syncEmployees()
            syncAttendance()
            syncLabResults()
            syncUserAccounts()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun syncPatients() {
        val unsynced = patientDao.getUnsyncedPatients()
        unsynced.forEach { patient ->
            try {
                db.collection("patients").document(patient.id.toString())
                    .set(patient, SetOptions.merge()).await()
                patientDao.updatePatient(patient.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncAppointments() {
        val unsynced = appointmentDao.getUnsyncedAppointments()
        unsynced.forEach { appointment ->
            try {
                db.collection("appointments").document(appointment.id.toString())
                    .set(appointment, SetOptions.merge()).await()
                appointmentDao.updateAppointment(appointment.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncMedications() {
        val unsynced = medicationDao.getUnsyncedMedications()
        unsynced.forEach { med ->
            try {
                db.collection("medications").document(med.id.toString())
                    .set(med, SetOptions.merge()).await()
                medicationDao.updateMedication(med.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncInvoices() {
        val unsynced = invoiceDao.getUnsyncedInvoices()
        unsynced.forEach { invoice ->
            try {
                db.collection("invoices").document(invoice.id.toString())
                    .set(invoice, SetOptions.merge()).await()
                invoiceDao.updateInvoice(invoice.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncEmployees() {
        val unsynced = employeeDao.getUnsyncedEmployees()
        unsynced.forEach { emp ->
            try {
                db.collection("employees").document(emp.id.toString())
                    .set(emp, SetOptions.merge()).await()
                employeeDao.updateEmployee(emp.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncAttendance() {
        val unsynced = attendanceDao.getUnsyncedAttendance()
        unsynced.forEach { attendance ->
            try {
                db.collection("attendance").document(attendance.id.toString())
                    .set(attendance, SetOptions.merge()).await()
                attendanceDao.updateAttendance(attendance.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncLabResults() {
        val unsynced = labResultDao.getUnsyncedLabResults()
        unsynced.forEach { lab ->
            try {
                db.collection("lab_results").document(lab.id.toString())
                    .set(lab, SetOptions.merge()).await()
                labResultDao.insertLabResult(lab.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncUserAccounts() {
        val unsynced = userAccountDao.getUnsyncedUsers()
        unsynced.forEach { user ->
            try {
                db.collection("user_accounts").document(user.id.toString())
                    .set(user, SetOptions.merge()).await()
                userAccountDao.updateUser(user.copy(isSynced = true))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val allPatients: Flow<List<PatientEntity>> = patientDao.getAllPatients()
    val allEmployees: Flow<List<EmployeeEntity>> = employeeDao.getAllEmployees()
    val allMedications: Flow<List<MedicationEntity>> = medicationDao.getAllMedications()
    val lowStockMedications: Flow<List<MedicationEntity>> = medicationDao.getLowStockMedications()
    val allInvoices: Flow<List<InvoiceEntity>> = invoiceDao.getAllInvoices()
    val allAppointments: Flow<List<AppointmentEntity>> = appointmentDao.getAllAppointments()
    val allLabResults: Flow<List<LabResultEntity>> = labResultDao.getAllLabResults()
    val allAttendance: Flow<List<AttendanceEntity>> = attendanceDao.getAllAttendance()
    val activeAttendance: Flow<List<AttendanceEntity>> = attendanceDao.getActiveAttendance()

    suspend fun getDashboardStats(): DashboardStats = withContext(Dispatchers.IO) {
        val patientsCount = patientDao.getCount()
        val employeesCount = employeeDao.getCount()
        val medsCount = medicationDao.getCount()
        val lowStock = medicationDao.getLowStockCount()
        val revenue = invoiceDao.getTotalRevenue() ?: 0.0
        val apptsCount = appointmentDao.getCount()
        val pendingAppts = appointmentDao.getPendingCount()

        DashboardStats(
            totalPatients = patientsCount,
            totalEmployees = employeesCount,
            totalMedications = medsCount,
            todayRevenue = revenue,
            lowStockCount = lowStock,
            totalAppointments = apptsCount,
            pendingAppointments = pendingAppts
        )
    }

    // Patients CRUD
    suspend fun addPatient(patient: PatientEntity): Long = withContext(Dispatchers.IO) {
        val updatedPatient = patient.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        patientDao.insertPatient(updatedPatient)
    }

    suspend fun updatePatient(patient: PatientEntity) = withContext(Dispatchers.IO) {
        val updatedPatient = patient.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        patientDao.updatePatient(updatedPatient)
    }

    suspend fun deletePatient(id: Long) = withContext(Dispatchers.IO) {
        patientDao.deletePatientById(id)
    }

    // Employees CRUD
    suspend fun addEmployee(employee: EmployeeEntity): Long = withContext(Dispatchers.IO) {
        val updatedEmployee = employee.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        employeeDao.insertEmployee(updatedEmployee)
    }

    suspend fun updateEmployee(employee: EmployeeEntity) = withContext(Dispatchers.IO) {
        val updatedEmployee = employee.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        employeeDao.updateEmployee(updatedEmployee)
    }

    suspend fun deleteEmployee(id: Long) = withContext(Dispatchers.IO) {
        employeeDao.deleteEmployeeById(id)
    }

    // Medications CRUD
    suspend fun addMedication(medication: MedicationEntity): Long = withContext(Dispatchers.IO) {
        val updatedMedication = medication.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        medicationDao.insertMedication(updatedMedication)
    }

    suspend fun updateMedication(medication: MedicationEntity) = withContext(Dispatchers.IO) {
        val updatedMedication = medication.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        medicationDao.updateMedication(updatedMedication)
    }

    suspend fun deleteMedication(id: Long) = withContext(Dispatchers.IO) {
        medicationDao.deleteMedicationById(id)
    }

    // Invoices CRUD
    suspend fun addInvoice(invoice: InvoiceEntity): Long = withContext(Dispatchers.IO) {
        val updatedInvoice = invoice.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        invoiceDao.insertInvoice(updatedInvoice)
    }

    suspend fun updateInvoice(invoice: InvoiceEntity) = withContext(Dispatchers.IO) {
        val updatedInvoice = invoice.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        invoiceDao.updateInvoice(updatedInvoice)
    }

    suspend fun deleteInvoice(id: Long) = withContext(Dispatchers.IO) {
        invoiceDao.deleteInvoiceById(id)
    }

    // Appointments CRUD
    suspend fun addAppointment(appointment: AppointmentEntity): Long = withContext(Dispatchers.IO) {
        val updatedAppointment = appointment.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        appointmentDao.insertAppointment(updatedAppointment)
    }

    suspend fun updateAppointment(appointment: AppointmentEntity) = withContext(Dispatchers.IO) {
        val updatedAppointment = appointment.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        appointmentDao.updateAppointment(updatedAppointment)
    }

    suspend fun deleteAppointment(id: Long) = withContext(Dispatchers.IO) {
        appointmentDao.deleteAppointmentById(id)
    }

    suspend fun insertLabResult(labResult: LabResultEntity) = withContext(Dispatchers.IO) {
        val updatedLabResult = labResult.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        labResultDao.insertLabResult(updatedLabResult)
    }

    suspend fun deleteLabResult(id: Long) = withContext(Dispatchers.IO) {
        labResultDao.deleteLabResultById(id)
    }

    // User Accounts
    suspend fun getUserByUsername(username: String): UserAccountEntity? = withContext(Dispatchers.IO) {
        userAccountDao.getUserByUsername(username)
    }

    suspend fun updateUserAccount(user: UserAccountEntity) = withContext(Dispatchers.IO) {
        val updatedUser = user.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        userAccountDao.updateUser(updatedUser)
    }

    // Attendance
    suspend fun recordAttendance(attendance: AttendanceEntity) = withContext(Dispatchers.IO) {
        val updatedAttendance = attendance.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        attendanceDao.insertAttendance(updatedAttendance)
    }

    suspend fun updateAttendance(attendance: AttendanceEntity) = withContext(Dispatchers.IO) {
        val updatedAttendance = attendance.copy(isSynced = false, lastUpdated = System.currentTimeMillis())
        attendanceDao.updateAttendance(updatedAttendance)
    }

    suspend fun getAttendanceByEmployeeAndDate(employeeId: Long, date: String): AttendanceEntity? = withContext(Dispatchers.IO) {
        attendanceDao.getAttendanceByEmployeeAndDate(employeeId, date)
    }

    // Initial Demo Data Pre-population
    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        if (userAccountDao.getCount() == 0) {
            userAccountDao.insertUser(
                UserAccountEntity(
                    employeeId = null,
                    username = "admin",
                    passwordHash = "159632", // In real app, use hash
                    role = "مدير النظام",
                    isFirstLogin = true
                )
            )
        }
        if (patientDao.getCount() == 0) {
            val samplePatients = listOf(
                PatientEntity(fullName = "أحمد محمد العلي", phone = "0501234567", birthDate = "1988-05-14", bloodType = "A+", allergies = "البنسلين"),
                PatientEntity(fullName = "فاطمة محمود الشمري", phone = "0559876543", birthDate = "1994-11-20", bloodType = "O+", allergies = "لا يوجد"),
                PatientEntity(fullName = "عمر خالد الزهراني", phone = "0543210987", birthDate = "1975-02-08", bloodType = "B-", allergies = "أسبرين"),
                PatientEntity(fullName = "سارة عبد الله الغامدي", phone = "0567891234", birthDate = "2000-08-30", bloodType = "AB+", allergies = "لا يوجد"),
                PatientEntity(fullName = "يوسف إبراهيم القحطاني", phone = "0512349876", birthDate = "1982-01-15", bloodType = "O-", allergies = "مكسرات")
            )
            samplePatients.forEach { patientDao.insertPatient(it) }
        }

        if (employeeDao.getCount() == 0) {
            val sampleEmployees = listOf(
                EmployeeEntity(fullName = "د. محمد سعيد الغامدي", position = "طبيب", salary = 18000.0, hireDate = "2020-01-10", phone = "0500112233", isActive = true),
                EmployeeEntity(fullName = "د. نورة أحمد العتيبي", position = "طبيب", salary = 19500.0, hireDate = "2019-06-15", phone = "0500223344", isActive = true),
                EmployeeEntity(fullName = "أحمد عبد العزيز الصيدلي", position = "صيدلي", salary = 11000.0, hireDate = "2021-03-01", phone = "0500334455", isActive = true),
                EmployeeEntity(fullName = "م. مريم خالد الحسين", position = "ممرض", salary = 8500.0, hireDate = "2022-08-12", phone = "0500445566", isActive = true),
                EmployeeEntity(fullName = "سليمان حسن الإداري", position = "إداري", salary = 7500.0, hireDate = "2021-11-20", phone = "0500556677", isActive = true)
            )
            sampleEmployees.forEach { employeeDao.insertEmployee(it) }
        }

        if (medicationDao.getCount() == 0) {
            val sampleMedications = listOf(
                MedicationEntity(name = "باراسيتامول 500 ملغم", category = "مسكنات", quantity = 150, expiryDate = "2027-12-01", price = 15.0, threshold = 20),
                MedicationEntity(name = "أموكسيسيلين 500 ملغم", category = "مضادات حيوية", quantity = 8, expiryDate = "2026-10-15", price = 45.0, threshold = 15),
                MedicationEntity(name = "أوميبرازول 20 ملغم", category = "معدة وغدد", quantity = 5, expiryDate = "2027-05-30", price = 60.0, threshold = 10),
                MedicationEntity(name = "إيبوبروفين 400 ملغم", category = "مضاد التهاب", quantity = 85, expiryDate = "2028-01-20", price = 22.5, threshold = 20),
                MedicationEntity(name = "فيتامين د3 50000 وحدة", category = "فيتامينات", quantity = 4, expiryDate = "2026-11-10", price = 80.0, threshold = 10)
            )
            sampleMedications.forEach { medicationDao.insertMedication(it) }
        }

        if (invoiceDao.getCount() == 0) {
            val sampleInvoices = listOf(
                InvoiceEntity(patientId = 1, patientName = "أحمد محمد العلي", totalAmount = 350.0, paidAmount = 350.0, status = "مدفوع", date = "2026-08-03", itemsJson = "كشف طب عام + كشف مختبر"),
                InvoiceEntity(patientId = 2, patientName = "فاطمة محمود الشمري", totalAmount = 520.0, paidAmount = 300.0, status = "جزئي", date = "2026-08-03", itemsJson = "أشعة سينية + علاج طبيعي"),
                InvoiceEntity(patientId = 3, patientName = "عمر خالد الزهراني", totalAmount = 180.0, paidAmount = 180.0, status = "مدفوع", date = "2026-08-02", itemsJson = "أدوية صيدلية + استشارة")
            )
            sampleInvoices.forEach { invoiceDao.insertInvoice(it) }
        }

        if (appointmentDao.getCount() == 0) {
            val sampleAppointments = listOf(
                AppointmentEntity(patientId = 1, doctorId = 1, patientName = "أحمد محمد العلي", doctorName = "د. محمد سعيد الغامدي", date = "2026-08-04", time = "10:00 ص", department = "الطب العام", status = "مؤكد", notes = "متابعة الضغط الدوري"),
                AppointmentEntity(patientId = 2, doctorId = 2, patientName = "فاطمة محمود الشمري", doctorName = "د. نورة أحمد العتيبي", date = "2026-08-04", time = "11:30 ص", department = "عيادة الأطفال", status = "قيد الانتظار", notes = "فحص نمو طفل"),
                AppointmentEntity(patientId = 4, doctorId = 1, patientName = "سارة عبد الله الغامدي", doctorName = "د. محمد سعيد الغامدي", date = "2026-08-05", time = "04:00 م", department = "الطب العام", status = "مؤكد", notes = "استشارة فقر الدم")
            )
            sampleAppointments.forEach { appointmentDao.insertAppointment(it) }
        }
    }
}
