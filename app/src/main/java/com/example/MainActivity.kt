package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MedicalViewModel
import com.example.ui.screens.AppointmentsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmployeesScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.PatientsScreen
import com.example.ui.screens.PharmacyScreen
import com.example.ui.theme.MedicalCenterTheme

data class NavItem(val label: String, val icon: ImageVector, val tag: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedicalCenterTheme {
                MedicalAppContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalAppContent(viewModel: MedicalViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showQuickPatientDialog by remember { mutableStateOf(false) }
    var showQuickInvoiceDialog by remember { mutableStateOf(false) }
    var showQuickMedicationDialog by remember { mutableStateOf(false) }
    var showQuickAppointmentDialog by remember { mutableStateOf(false) }

    val navItems = listOf(
        NavItem("الرئيسية", Icons.Default.Dashboard, "nav_dashboard"),
        NavItem("المرضى", Icons.Default.People, "nav_patients"),
        NavItem("الصيدلية", Icons.Default.LocalPharmacy, "nav_pharmacy"),
        NavItem("الفواتير", Icons.Default.Receipt, "nav_invoices"),
        NavItem("الطاقم", Icons.Default.Badge, "nav_employees"),
        NavItem("المواعيد", Icons.Default.CalendarMonth, "nav_appointments")
    )

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "المركز الطبي المتكامل",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = "المركز الطبي",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshStats() },
                        modifier = Modifier.testTag("btn_refresh_app")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "تحديث البيانات")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("bottom_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = uiState.selectedTab == index,
                        onClick = { viewModel.selectTab(index) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontWeight = if (uiState.selectedTab == index) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.selectedTab) {
                0 -> DashboardScreen(
                    uiState = uiState,
                    onNavigateTab = { viewModel.selectTab(it) },
                    onQuickAddPatient = { viewModel.selectTab(1) },
                    onQuickAddInvoice = { viewModel.selectTab(3) },
                    onQuickAddMedication = { viewModel.selectTab(2) },
                    onQuickAddAppointment = { viewModel.selectTab(5) },
                    onRestockMedication = { med -> viewModel.restockMedication(med, 10) }
                )
                1 -> PatientsScreen(
                    uiState = uiState,
                    onSearchChange = { viewModel.onSearchQueryChange(it) },
                    onAddPatient = { name, phone, birth, blood, allergies ->
                        viewModel.addPatient(name, phone, birth, blood, allergies)
                    },
                    onDeletePatient = { viewModel.deletePatient(it) }
                )
                2 -> PharmacyScreen(
                    uiState = uiState,
                    onSearchChange = { viewModel.onSearchQueryChange(it) },
                    onAddMedication = { name, cat, qty, exp, price, thresh ->
                        viewModel.addMedication(name, cat, qty, exp, price, thresh)
                    },
                    onRestock = { med, qty -> viewModel.restockMedication(med, qty) },
                    onDeleteMedication = { viewModel.deleteMedication(it) }
                )
                3 -> InvoicesScreen(
                    uiState = uiState,
                    onSearchChange = { viewModel.onSearchQueryChange(it) },
                    onAddInvoice = { patient, total, paid, status, items ->
                        viewModel.addInvoice(patient, total, paid, status, items)
                    },
                    onDeleteInvoice = { viewModel.deleteInvoice(it) }
                )
                4 -> EmployeesScreen(
                    uiState = uiState,
                    onSearchChange = { viewModel.onSearchQueryChange(it) },
                    onAddEmployee = { name, pos, salary, phone ->
                        viewModel.addEmployee(name, pos, salary, phone)
                    },
                    onToggleActive = { viewModel.toggleEmployeeActive(it) },
                    onDeleteEmployee = { viewModel.deleteEmployee(it) }
                )
                5 -> AppointmentsScreen(
                    uiState = uiState,
                    onSearchChange = { viewModel.onSearchQueryChange(it) },
                    onAddAppointment = { patient, doctor, date, time, dept, notes ->
                        viewModel.addAppointment(patient, doctor, date, time, dept, notes)
                    },
                    onUpdateStatus = { appt, status -> viewModel.updateAppointmentStatus(appt, status) },
                    onDeleteAppointment = { viewModel.deleteAppointment(it) }
                )
            }
        }
    }
}
