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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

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
        patientDao.insertPatient(patient)
    }

    suspend fun updatePatient(patient: PatientEntity) = withContext(Dispatchers.IO) {
        patientDao.updatePatient(patient)
    }

    suspend fun deletePatient(id: Long) = withContext(Dispatchers.IO) {
        patientDao.deletePatientById(id)
    }

    // Employees CRUD
    suspend fun addEmployee(employee: EmployeeEntity): Long = withContext(Dispatchers.IO) {
        employeeDao.insertEmployee(employee)
    }

    suspend fun updateEmployee(employee: EmployeeEntity) = withContext(Dispatchers.IO) {
        employeeDao.updateEmployee(employee)
    }

    suspend fun deleteEmployee(id: Long) = withContext(Dispatchers.IO) {
        employeeDao.deleteEmployeeById(id)
    }

    // Medications CRUD
    suspend fun addMedication(medication: MedicationEntity): Long = withContext(Dispatchers.IO) {
        medicationDao.insertMedication(medication)
    }

    suspend fun updateMedication(medication: MedicationEntity) = withContext(Dispatchers.IO) {
        medicationDao.updateMedication(medication)
    }

    suspend fun deleteMedication(id: Long) = withContext(Dispatchers.IO) {
        medicationDao.deleteMedicationById(id)
    }

    // Invoices CRUD
    suspend fun addInvoice(invoice: InvoiceEntity): Long = withContext(Dispatchers.IO) {
        invoiceDao.insertInvoice(invoice)
    }

    suspend fun updateInvoice(invoice: InvoiceEntity) = withContext(Dispatchers.IO) {
        invoiceDao.updateInvoice(invoice)
    }

    suspend fun deleteInvoice(id: Long) = withContext(Dispatchers.IO) {
        invoiceDao.deleteInvoiceById(id)
    }

    // Appointments CRUD
    suspend fun addAppointment(appointment: AppointmentEntity): Long = withContext(Dispatchers.IO) {
        appointmentDao.insertAppointment(appointment)
    }

    suspend fun updateAppointment(appointment: AppointmentEntity) = withContext(Dispatchers.IO) {
        appointmentDao.updateAppointment(appointment)
    }

    suspend fun deleteAppointment(id: Long) = withContext(Dispatchers.IO) {
        appointmentDao.deleteAppointmentById(id)
    }

    suspend fun insertLabResult(labResult: LabResultEntity) = withContext(Dispatchers.IO) {
        labResultDao.insertLabResult(labResult)
    }

    suspend fun deleteLabResult(id: Long) = withContext(Dispatchers.IO) {
        labResultDao.deleteLabResultById(id)
    }

    // User Accounts
    suspend fun getUserByUsername(username: String): UserAccountEntity? = withContext(Dispatchers.IO) {
        userAccountDao.getUserByUsername(username)
    }

    suspend fun updateUserAccount(user: UserAccountEntity) = withContext(Dispatchers.IO) {
        userAccountDao.updateUser(user)
    }

    // Attendance
    suspend fun recordAttendance(attendance: AttendanceEntity) = withContext(Dispatchers.IO) {
        attendanceDao.insertAttendance(attendance)
    }

    suspend fun updateAttendance(attendance: AttendanceEntity) = withContext(Dispatchers.IO) {
        attendanceDao.updateAttendance(attendance)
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
