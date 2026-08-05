package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppointmentEntity
import com.example.data.local.MedicationEntity
import com.example.data.repository.DashboardStats

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    lowStockMedications: List<MedicationEntity>,
    appointments: List<AppointmentEntity>,
    onNavigateTab: (Int) -> Unit,
    onQuickAddPatient: () -> Unit,
    onQuickAddInvoice: () -> Unit,
    onQuickAddMedication: () -> Unit,
    onQuickAddAppointment: () -> Unit,
    onRestockMedication: (MedicationEntity) -> Unit,
    onSync: () -> Unit,
    isSyncing: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sync_rotate")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sync_rotate_anim"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "نظرة عامة على النظام 📈",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "متابعة البيانات والعمليات في الوقت الفعلي",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                    )
                }
                
                Surface(
                    onClick = onSync,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "مزامنة البيانات",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = if (isSyncing) Modifier.rotate(rotation) else Modifier
                        )
                        Text(
                            text = if (isSyncing) "جاري التزامن..." else "تزامن السحاب",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .testTag("dashboard_welcome_card"),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_medical_dashboard_hero_1785885398442),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "مرحباً بك في نظام",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "المركز الطبي المتكامل",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "إدارة العمليات الطبية باحترافية",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 4 Primary Metric Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(1) }
                            .testTag("stat_card_patients"),
                        title = "إجمالي المرضى",
                        value = "${stats.totalPatients}",
                        subtitle = "مرضى مسجلين",
                        icon = Icons.Default.People,
                        containerColor = Color(0xFFE0F2FE),
                        iconColor = Color(0xFF0284C7)
                    )

                    StatCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(3) }
                            .testTag("stat_card_revenue"),
                        title = "إيرادات اليوم",
                        value = "${stats.todayRevenue.toInt()} ر.س",
                        subtitle = "مقبوضات مالية",
                        icon = Icons.Default.MonetizationOn,
                        containerColor = Color(0xFFDCFCE7),
                        iconColor = Color(0xFF16A34A)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(4) }
                            .testTag("stat_card_employees"),
                        title = "الطاقم الطبي",
                        value = "${stats.totalEmployees}",
                        subtitle = "أطباء وموظفين",
                        icon = Icons.Default.EventNote,
                        containerColor = Color(0xFFF3E8FF),
                        iconColor = Color(0xFF9333EA)
                    )

                    StatCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(2) }
                            .testTag("stat_card_low_stock"),
                        title = "الأدوية المنخفضة",
                        value = "${stats.lowStockCount}",
                        subtitle = if (stats.lowStockCount > 0) "تنبيه مخزون!" else "المخزون ممتاز",
                        icon = Icons.Default.Warning,
                        containerColor = if (stats.lowStockCount > 0) Color(0xFFFFE4E6) else Color(0xFFE2E8F0),
                        iconColor = if (stats.lowStockCount > 0) Color(0xFFE11D48) else Color(0xFF64748B)
                    )
                }
            }
        }

        // Quick Actions Row
        item {
            Column {
                Text(
                    text = "الإجراءات السريعة",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        QuickActionButton(
                            label = "مريض جديد",
                            icon = Icons.Default.PersonAdd,
                            containerColor = MaterialTheme.colorScheme.primary,
                            onClick = onQuickAddPatient
                        )
                    }
                    item {
                        QuickActionButton(
                            label = "إصدار فاتورة",
                            icon = Icons.Default.Receipt,
                            containerColor = MaterialTheme.colorScheme.secondary,
                            onClick = onQuickAddInvoice
                        )
                    }
                    item {
                        QuickActionButton(
                            label = "إضافة دواء",
                            icon = Icons.Default.LocalPharmacy,
                            containerColor = Color(0xFF0284C7),
                            onClick = onQuickAddMedication
                        )
                    }
                    item {
                        QuickActionButton(
                            label = "حجز موعد",
                            icon = Icons.Default.CalendarMonth,
                            containerColor = Color(0xFF9333EA),
                            onClick = onQuickAddAppointment
                        )
                    }
                }
            }
        }

        // Low Stock Alert Section
        if (lowStockMedications.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("low_stock_alert_card"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "تحذير المخزون",
                                    tint = Color(0xFFE11D48),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تنبيه: أدوية أوشكت على النفاد (${lowStockMedications.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9F1239)
                                    )
                                )
                            }
                            Text(
                                text = "عرض الصيدلية",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color(0xFFE11D48),
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.clickable { onNavigateTab(2) }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        lowStockMedications.take(3).forEach { med ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = med.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = "المتبقي: ${med.quantity} | الحد الأدنى: ${med.threshold}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onRestockMedication(med) },
                                    modifier = Modifier.testTag("restock_btn_${med.id}"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddShoppingCart,
                                        contentDescription = "إعادة تزويد",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تزويد +10", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Appointments Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recent_appointments_card"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "جدول المواعيد القادمة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = { onNavigateTab(5) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "عرض كل المواعيد"
                            )
                        }
                    }

                    if (appointments.isEmpty()) {
                        Text(
                            text = "لا توجد مواعيد مسجلة حالياً.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        appointments.take(3).forEach { appt ->
                            AppointmentItemSimple(appt = appt)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconColor: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
fun AppointmentItemSimple(appt: AppointmentEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = appt.patientName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "${appt.doctorName} • ${appt.department}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Surface(
                color = when (appt.status) {
                    "مؤكد" -> Color(0xFFDCFCE7)
                    "قيد الانتظار" -> Color(0xFFFEF08A)
                    "مكتمل" -> Color(0xFFE0F2FE)
                    else -> Color(0xFFFEE2E2)
                },
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = appt.status,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${appt.date} (${appt.time})",
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )
        }
    }
}
