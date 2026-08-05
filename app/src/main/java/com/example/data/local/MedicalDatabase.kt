package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PatientEntity::class,
        EmployeeEntity::class,
        MedicationEntity::class,
        InvoiceEntity::class,
        AppointmentEntity::class,
        LabResultEntity::class,
        UserAccountEntity::class,
        AttendanceEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MedicalDatabase : RoomDatabase() {

    abstract fun patientDao(): PatientDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun medicationDao(): MedicationDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun labResultDao(): LabResultDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var INSTANCE: MedicalDatabase? = null

        fun getDatabase(context: Context): MedicalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MedicalDatabase::class.java,
                    "medical_center_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
