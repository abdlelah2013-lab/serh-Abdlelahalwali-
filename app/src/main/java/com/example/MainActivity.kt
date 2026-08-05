package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.AttendanceScreen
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
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import com.example.ui.viewmodels.LaboratoryViewModel
import com.example.ui.screens.LaboratoryScreen
import com.example.ui.screens.SettingsScreen
import kotlinx.coroutines.launch
import com.example.ui.theme.MedicalCenterTheme

data class NavItem(val label: String, val icon: ImageVector, val tag: String)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = LocalContext.current.applicationContext as MedicalApp
            val repository = app.repository
            val factory = MedicalViewModelFactory(repository)
            val mainViewModel: MainViewModel = viewModel(factory = factory)
            val isAuthenticated by mainViewModel.isAuthenticated.collectAsStateWithLifecycle()
            val mustChangePassword by mainViewModel.mustChangePassword.collectAsStateWithLifecycle()
            val isDarkMode by mainViewModel.isDarkMode.collectAsStateWithLifecycle()

            MedicalCenterTheme(darkTheme = isDarkMode) {
                val staffViewModel: StaffViewModel = viewModel(factory = factory)
                var showAttendanceScannerOnLogin by remember { mutableStateOf(false) }

                if (isAuthenticated) {
                    MedicalAppContent(
                        mainViewModel,
                        requestBiometricAuth = { title, subtitle, onSuccess ->
                            showBiometricPrompt(title, subtitle, onSuccess)
                        }
                    )
                } else if (mustChangePassword) {
                    ChangePasswordDialog(
                        onDismiss = { mainViewModel.logout() },
                        onConfirm = { newPass ->
                            mainViewModel.changePassword(newPass) { mainViewModel.showMessage(it) }
                        }
                    )
                } else {
                    LoginScreen(
                        onLogin = { user, pass ->
                            mainViewModel.login(user, pass) { success ->
                                if (!success) {
                                    Toast.makeText(this, "خطأ في اسم المستخدم أو كلمة المرور", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onBiometricLogin = {
                            showBiometricPrompt(
                                subtitle = "سجل دخولك باستخدام بصمة الإصبع أو الوجه"
                            ) {
                                mainViewModel.setAuthenticated(true)
                            }
                        },
                        onAttendanceClick = {
                            showAttendanceScannerOnLogin = true
                        }
                    )

                    if (showAttendanceScannerOnLogin) {
                        val employees by staffViewModel.employees.collectAsStateWithLifecycle()
                        com.example.ui.components.FingerprintScannerDialog(
                            employees = employees,
                            onDismiss = { showAttendanceScannerOnLogin = false },
                            onSelectEmployee = { emp ->
                                staffViewModel.recordFingerprint(emp) { msg ->
                                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                                }
                                showAttendanceScannerOnLogin = false
                            }
                        )
                    }
                }
            }
        }
    }

    private fun showBiometricPrompt(
        title: String = "المصادقة البيومترية",
        subtitle: String = "استخدم بصمة الإصبع أو الوجه للمتابعة",
        onSuccess: () -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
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
            .setTitle(title)
            .setSubtitle(subtitle)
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
fun MedicalAppContent(
    mainViewModel: MainViewModel,
    requestBiometricAuth: (title: String, subtitle: String, onSuccess: () -> Unit) -> Unit
) {
    val app = LocalContext.current.applicationContext as MedicalApp
    val repository = app.repository
    val factory = MedicalViewModelFactory(repository)

    val patientsViewModel: PatientsViewModel = viewModel(factory = factory)
    val staffViewModel: StaffViewModel = viewModel(factory = factory)
    val medicationsViewModel: MedicationsViewModel = viewModel(factory = factory)
    val invoicesViewModel: InvoicesViewModel = viewModel(factory = factory)
    val appointmentsViewModel: AppointmentsViewModel = viewModel(factory = factory)
    val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
    val laboratoryViewModel: LaboratoryViewModel = viewModel(factory = factory)

    LaunchedEffect(Unit) {
        mainViewModel.syncData()
    }

    val selectedTab by mainViewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by mainViewModel.searchQuery.collectAsStateWithLifecycle()
    val userMessage by mainViewModel.userMessage.collectAsStateWithLifecycle()
    val isDarkMode by mainViewModel.isDarkMode.collectAsStateWithLifecycle()
    val isSyncing by mainViewModel.isSyncing.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navItems = listOf(
        NavItem("الرئيسية", Icons.Default.Dashboard, "nav_dashboard"),
        NavItem("المرضى", Icons.Default.People, "nav_patients"),
        NavItem("الصيدلية", Icons.Default.LocalPharmacy, "nav_pharmacy"),
        NavItem("الفواتير", Icons.Default.Receipt, "nav_invoices"),
        NavItem("الطاقم", Icons.Default.Badge, "nav_employees"),
        NavItem("المواعيد", Icons.Default.CalendarMonth, "nav_appointments"),
        NavItem("المختبر", Icons.Default.Science, "nav_laboratory"),
        NavItem("البصمة", Icons.Default.Fingerprint, "nav_attendance"),
        NavItem("الإعدادات", Icons.Default.Settings, "nav_settings")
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

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "نظام المركز الطبي",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(8.dp))
                navItems.forEachIndexed { index, item ->
                    NavigationDrawerItem(
                        label = { Text(item.label) },
                        selected = selectedTab == index,
                        onClick = {
                            mainViewModel.selectTab(index)
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(item.icon, contentDescription = null) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (selectedTab) {
                                0 -> "اللوحة الرئيسية"
                                1 -> "قائمة المرضى"
                                2 -> "مخزون الصيدلية"
                                3 -> "الفواتير المالية"
                                4 -> "إدارة الموظفين"
                                5 -> "جدول المواعيد"
                                6 -> "تحاليل المختبر"
                                7 -> "الإعدادات"
                                else -> "المركز الطبي"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.MedicalServices, contentDescription = "القائمة")
                        }
                    },
                    actions = {
                        IconButton(onClick = { scope.launch { repository.seedInitialDataIfEmpty() } }) {
                            Icon(Icons.Default.Refresh, contentDescription = "تحديث")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            val currentUser by mainViewModel.currentUser.collectAsStateWithLifecycle()
            val userRole = currentUser?.role ?: "مدير النظام"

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
                            onRestockMedication = { med -> medicationsViewModel.restockMedication(med, 10) { mainViewModel.showMessage(it) } },
                            onSync = { 
                                mainViewModel.syncData()
                                mainViewModel.showMessage("بدء مزامنة البيانات مع السحابة...")
                            },
                            isSyncing = isSyncing
                        )
                    }
                    1 -> {
                        var isVerified by remember { mutableStateOf(false) }
                        if (isVerified) {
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
                        } else {
                            LockScreen(onAuthenticate = {
                                requestBiometricAuth(
                                    "الوصول لبيانات المرضى",
                                    "يرجى المصادقة للوصول إلى السجلات الحساسة"
                                ) {
                                    isVerified = true
                                }
                            })
                        }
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
                        var isVerified by remember { mutableStateOf(false) }
                        if (isVerified) {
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
                        } else {
                            LockScreen(onAuthenticate = {
                                requestBiometricAuth(
                                    "الوصول للفواتير",
                                    "يرجى المصادقة للوصول إلى البيانات المالية"
                                ) {
                                    isVerified = true
                                }
                            })
                        }
                    }
                    4 -> {
                        if (userRole == "مدير النظام" || userRole == "إداري") {
                            val employees by staffViewModel.employees.collectAsStateWithLifecycle()
                            val attendance by staffViewModel.attendance.collectAsStateWithLifecycle()
                            EmployeesScreen(
                                employees = employees,
                                attendance = attendance,
                                searchQuery = searchQuery,
                                onSearchChange = { mainViewModel.onSearchQueryChange(it) },
                                onAddEmployee = { name, pos, salary, phone, role ->
                                    staffViewModel.addEmployee(name, pos, salary, phone, role) { mainViewModel.showMessage(it) }
                                },
                                onToggleActive = { staffViewModel.toggleEmployeeActive(it) { mainViewModel.showMessage(it) } },
                                onDeleteEmployee = { staffViewModel.deleteEmployee(it) { mainViewModel.showMessage(it) } }
                            )
                        } else {
                            AccessDeniedScreen()
                        }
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
                    6 -> {
                        val labResults by laboratoryViewModel.labResults.collectAsStateWithLifecycle()
                        LaboratoryScreen(
                            labResults = labResults,
                            searchQuery = searchQuery,
                            onSearchChange = { mainViewModel.onSearchQueryChange(it) },
                            onAddLabResult = { pid, name, test, res, normal, date, doc, status ->
                                laboratoryViewModel.addLabResult(pid, name, test, res, normal, date, doc, status) { mainViewModel.showMessage(it) }
                            },
                            onDeleteLabResult = { laboratoryViewModel.deleteLabResult(it) { mainViewModel.showMessage(it) } }
                        )
                    }
                    7 -> {
                        val attendanceList by staffViewModel.attendance.collectAsStateWithLifecycle()
                        val employees by staffViewModel.employees.collectAsStateWithLifecycle()
                        AttendanceScreen(
                            employees = employees,
                            attendanceList = attendanceList,
                            onRecordFingerprint = { staffViewModel.recordFingerprint(it) { mainViewModel.showMessage(it) } },
                            requestBiometricAuth = requestBiometricAuth
                        )
                    }
                    8 -> {
                        var showChangePasswordDialog by remember { mutableStateOf(false) }
                        SettingsScreen(
                            isDarkMode = isDarkMode,
                            onDarkModeToggle = { mainViewModel.toggleDarkMode(it) },
                            onChangePassword = { showChangePasswordDialog = true },
                            onLogout = { mainViewModel.logout() }
                        )
                        
                        if (showChangePasswordDialog) {
                            ChangePasswordDialog(
                                onDismiss = { showChangePasswordDialog = false },
                                onConfirm = { newPass ->
                                    mainViewModel.changePassword(newPass) { mainViewModel.showMessage(it) }
                                    showChangePasswordDialog = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccessDeniedScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Red)
            Spacer(modifier = Modifier.height(16.dp))
            Text("عذراً، لا تملك صلاحية الوصول لهذه الشاشة", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var newPassword by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغيير كلمة المرور") },
        text = {
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("كلمة المرور الجديدة") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(newPassword) }) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

