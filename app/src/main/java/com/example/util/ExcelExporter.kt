package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.AttendanceEntity
import com.example.data.local.EmployeeEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExcelExporter {
    
    fun exportStaffData(
        context: Context,
        employees: List<EmployeeEntity>,
        attendance: List<AttendanceEntity>
    ) {
        val fileName = "Staff_Report_${SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())}.csv"
        val csvContent = StringBuilder()
        
        // Add UTF-8 BOM for Arabic support in Excel
        csvContent.append('\uFEFF')
        
        // 1. Employee Section
        csvContent.append("بيانات الموظفين والرواتب\n")
        csvContent.append("المعرف,الاسم الكامل,المسمى الوظيفي,الراتب,رقم الهاتف,الصلاحية,تاريخ التعيين,الحالة\n")
        
        employees.forEach { emp ->
            csvContent.append("${emp.id},")
            csvContent.append("${emp.fullName},")
            csvContent.append("${emp.position},")
            csvContent.append("${emp.salary},")
            csvContent.append("${emp.phone},")
            csvContent.append("${emp.role},")
            csvContent.append("${emp.hireDate},")
            csvContent.append(if (emp.isActive) "نشط" else "معطل")
            csvContent.append("\n")
        }
        
        csvContent.append("\n\n")
        
        // 2. Attendance Section
        csvContent.append("سجلات الحضور والانصراف (البصمة)\n")
        csvContent.append("التاريخ,اسم الموظف,وقت الحضور,وقت الانصراف\n")
        
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        
        attendance.forEach { record ->
            csvContent.append("${record.date},")
            csvContent.append("${record.employeeName},")
            csvContent.append("${timeFormat.format(Date(record.checkInTime))},")
            csvContent.append(if (record.checkOutTime != null) timeFormat.format(Date(record.checkOutTime)) else "-")
            csvContent.append("\n")
        }
        
        try {
            val file = File(context.cacheDir, fileName)
            val outputStream = FileOutputStream(file)
            outputStream.write(csvContent.toString().toByteArray(Charsets.UTF_8))
            outputStream.close()
            
            shareFile(context, file)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun shareFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(intent, "تصدير البيانات إلى إكسل"))
    }
}
