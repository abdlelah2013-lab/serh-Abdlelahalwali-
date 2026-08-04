package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.viewmodels.AppointmentsViewModel
import com.example.ui.viewmodels.DashboardViewModel
import com.example.ui.viewmodels.InvoicesViewModel
import com.example.ui.viewmodels.MainViewModel
import com.example.ui.viewmodels.MedicalViewModelFactory
import com.example.ui.viewmodels.MedicationsViewModel
import com.example.ui.viewmodels.PatientsViewModel
import com.example.ui.viewmodels.StaffViewModel
import com.example.ui.screens.AppointmentsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmployeesScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.PatientsScreen
import com.example.ui.screens.PharmacyScreen
import com.example.ui.theme.MedicalCenterTheme

data class NavItem(val label: String, val icon: ImageVector, val tag: String)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedicalCenterTheme {
                val app = LocalContext.current.applicationContext as MedicalApp
                val repository = app.repository
                val factory = MedicalViewModelFactory(repository)
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val isAuthenticated by mainViewModel.isAuthenticated.collectAsStateWithLifecycle()

                if (isAuthenticated) {
                    MedicalAppContent(mainViewModel)
                } else {
                    LockScreen(
                        onAuthenticate = {
                            showBiometricPrompt(mainViewModel)
                        }
                    )
                }
            }
        }
    }

    private fun showBiometricPrompt(viewModel: MainViewModel) {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    viewModel.setAuthenticated(true)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(this@MainActivity, "خطأ في المصادقة: $errString", Toast.LENGTH_SHORT).show()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(this@MainActivity, "فشلت المصادقة", Toast.LENGTH_SHORT).show()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("المصادقة البيومترية")
            .setSubtitle("سجل دخولك باستخدام بصمة الإصبع أو الوجه")
            .setNegativeButtonText("إلغاء")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

@Composable
fun LockScreen(onAuthenticate: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "مغلق",
                modifier = Modifier.size(100.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "التطبيق مغلق",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "يرجى المصادقة للوصول إلى بيانات المرضى والفواتير",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onAuthenticate,
                modifier = Modifier.testTag("btn_authenticate")
            ) {
                Icon(Icons.Default.Fingerprint, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("فتح القفل")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalAppContent(mainViewModel: MainViewModel) {
    val app = LocalContext.current.applicationContext as MedicalApp
    val repository = app.repository
    val factory = MedicalViewModelFactory(repository)

    val patientsViewModel: PatientsViewModel = viewModel(factory = factory)
    val staffViewModel: StaffViewModel = viewModel(factory = factory)
    val medicationsViewModel: MedicationsViewModel = viewModel(factory = factory)
    val invoicesViewModel: InvoicesViewModel = viewModel(factory = factory)
    val appointmentsViewModel: AppointmentsViewModel = viewModel(factory = factory)
    val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)

    val selectedTab by mainViewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by mainViewModel.searchQuery.collectAsStateWithLifecycle()
    val userMessage by mainViewModel.userMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val navItems = listOf(
        NavItem("الرئيسية", Icons.Default.Dashboard, "nav_dashboard"),
        NavItem("المرضى", Icons.Default.People, "nav_patients"),
        NavItem("الصيدلية", Icons.Default.LocalPharmacy, "nav_pharmacy"),
        NavItem("الفواتير", Icons.Default.Receipt, "nav_invoices"),
        NavItem("الطاقم", Icons.Default.Badge, "nav_employees"),
        NavItem("المواعيد", Icons.Default.CalendarMonth, "nav_appointments")
    )

    LaunchedEffect(selectedTab) {
        patientsViewModel.onSearchQueryChange("")
        medicationsViewModel.onSearchQueryChange("")
    }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearUserMessage()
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
                        onClick = { dashboardViewModel.refreshStats() },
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
                        selected = selectedTab == index,
                        onClick = { mainViewModel.selectTab(index) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) },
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
            when (selectedTab) {
                0 -> {
                    val stats by dashboardViewModel.stats.collectAsStateWithLifecycle()
                    val lowStockMeds by medicationsViewModel.lowStockMedications.collectAsStateWithLifecycle()
                    val recentAppts by appointmentsViewModel.appointments.collectAsStateWithLifecycle()
                    DashboardScreen(
                        stats = stats,
                        lowStockMedications = lowStockMeds,
                        appointments = recentAppts,
                        onNavigateTab = { mainViewModel.selectTab(it) },
                        onQuickAddPatient = { mainViewModel.selectTab(1) },
                        onQuickAddInvoice = { mainViewModel.selectTab(3) },
                        onQuickAddMedication = { mainViewModel.selectTab(2) },
                        onQuickAddAppointment = { mainViewModel.selectTab(5) },
                        onRestockMedication = { med -> medicationsViewModel.restockMedication(med, 10) { mainViewModel.showMessage(it) } }
                    )
                }
                1 -> {
                    val patients by patientsViewModel.patients.collectAsStateWithLifecycle()
                    PatientsScreen(
                        patients = patients,
                        searchQuery = searchQuery,
                        onSearchChange = { 
                            mainViewModel.onSearchQueryChange(it)
                            patientsViewModel.onSearchQueryChange(it)
                        },
                        onAddPatient = { name, phone, birth, blood, allergies ->
                            patientsViewModel.addPatient(name, phone, birth, blood, allergies) { mainViewModel.showMessage(it) }
                        },
                        onDeletePatient = { patientsViewModel.deletePatient(it) { mainViewModel.showMessage(it) } }
                    )
                }
                2 -> {
                    val meds by medicationsViewModel.medications.collectAsStateWithLifecycle()
                    val lowStockMeds by medicationsViewModel.lowStockMedications.collectAsStateWithLifecycle()
                    PharmacyScreen(
                        medications = meds,
                        lowStockMedications = lowStockMeds,
                        searchQuery = searchQuery,
                        onSearchChange = { 
                            mainViewModel.onSearchQueryChange(it)
                            medicationsViewModel.onSearchQueryChange(it)
                        },
                        onAddMedication = { name, cat, qty, exp, price, thresh ->
                            medicationsViewModel.addMedication(name, cat, qty, exp, price, thresh) { mainViewModel.showMessage(it) }
                        },
                        onRestock = { med, qty -> medicationsViewModel.restockMedication(med, qty) { mainViewModel.showMessage(it) } },
                        onDeleteMedication = { medicationsViewModel.deleteMedication(it) { mainViewModel.showMessage(it) } }
                    )
                }
                3 -> {
                    val invoices by invoicesViewModel.invoices.collectAsStateWithLifecycle()
                    val patients by patientsViewModel.patients.collectAsStateWithLifecycle()
                    InvoicesScreen(
                        invoices = invoices,
                        patients = patients.map { it.fullName },
                        searchQuery = searchQuery,
                        onSearchChange = { mainViewModel.onSearchQueryChange(it) },
                        onAddInvoice = { patient, total, paid, status, items ->
                            invoicesViewModel.addInvoice(patient, total, paid, status, items) { mainViewModel.showMessage(it) }
                        },
                        onDeleteInvoice = { invoicesViewModel.deleteInvoice(it) { mainViewModel.showMessage(it) } }
                    )
                }
                4 -> {
                    val employees by staffViewModel.employees.collectAsStateWithLifecycle()
                    EmployeesScreen(
                        employees = employees,
                        searchQuery = searchQuery,
                        onSearchChange = { mainViewModel.onSearchQueryChange(it) },
                        onAddEmployee = { name, pos, salary, phone ->
                            staffViewModel.addEmployee(name, pos, salary, phone) { mainViewModel.showMessage(it) }
                        },
                        onToggleActive = { staffViewModel.toggleEmployeeActive(it) { mainViewModel.showMessage(it) } },
                        onDeleteEmployee = { staffViewModel.deleteEmployee(it) { mainViewModel.showMessage(it) } }
                    )
                }
                5 -> {
                    val appts by appointmentsViewModel.appointments.collectAsStateWithLifecycle()
                    val patients by patientsViewModel.patients.collectAsStateWithLifecycle()
                    val employees by staffViewModel.employees.collectAsStateWithLifecycle()
                    AppointmentsScreen(
                        appointments = appts,
                        patients = patients,
                        employees = employees,
                        searchQuery = searchQuery,
                        onSearchChange = { mainViewModel.onSearchQueryChange(it) },
                        onAddAppointment = { patient, doctor, date, time, dept, notes ->
                            appointmentsViewModel.addAppointment(1, 1, patient, doctor, date, time, dept, notes) { mainViewModel.showMessage(it) }
                        },
                        onUpdateStatus = { appt, status -> appointmentsViewModel.updateAppointmentStatus(appt, status) { mainViewModel.showMessage(it) } },
                        onDeleteAppointment = { appointmentsViewModel.deleteAppointment(it) { mainViewModel.showMessage(it) } }
                    )
                }
            }
        }
    }
}

