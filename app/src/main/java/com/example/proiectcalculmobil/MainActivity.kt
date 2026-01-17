package com.example.proiectcalculmobil

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proiectcalculmobil.data.model.Task
import com.example.proiectcalculmobil.ui.components.TaskDialog
import com.example.proiectcalculmobil.ui.components.TaskList
import com.example.proiectcalculmobil.ui.theme.GradientEnd
import com.example.proiectcalculmobil.ui.theme.GradientStart
import com.example.proiectcalculmobil.ui.theme.ProiectCalculMobilTheme
import com.example.proiectcalculmobil.ui.theme.SuccessGreen
import com.example.proiectcalculmobil.ui.theme.WarningOrange
import com.example.proiectcalculmobil.viewmodel.AuthViewModel
import com.example.proiectcalculmobil.viewmodel.TaskFilter
import com.example.proiectcalculmobil.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

/**
 * Main Activity - Task List Screen
 * Displays all tasks with filtering, CRUD operations, and sync functionality
 */
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Handle permission result if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request notification permission for Android 13+
        requestNotificationPermission()

        enableEdgeToEdge()
        setContent {
            ProiectCalculMobilTheme {
                val taskViewModel: TaskViewModel = viewModel()
                val authViewModel: AuthViewModel = viewModel()

                val authState by authViewModel.uiState.collectAsState()

                // If not logged in, go back to login
                LaunchedEffect(authState.isLoggedIn) {
                    if (!authState.isLoggedIn && authState.userSession == null) {
                        startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                        finish()
                    }
                }

                MainScreen(
                    taskViewModel = taskViewModel,
                    userName = authState.userSession?.firstName ?: "User",
                    onLogout = {
                        authViewModel.logout()
                    }
                )
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    taskViewModel: TaskViewModel,
    userName: String,
    onLogout: () -> Unit
) {
    val uiState by taskViewModel.uiState.collectAsState()
    val allTasks by taskViewModel.allTasks.collectAsState()
    val pendingTasks by taskViewModel.pendingTasks.collectAsState()
    val completedTasks by taskViewModel.completedTasks.collectAsState()
    val pendingCount by taskViewModel.pendingCount.collectAsState()
    val completedCount by taskViewModel.completedCount.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Show sync message
    LaunchedEffect(uiState.syncMessage) {
        uiState.syncMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            taskViewModel.clearSyncMessage()
        }
    }

    val currentTasks = when (uiState.currentFilter) {
        TaskFilter.ALL -> allTasks
        TaskFilter.PENDING -> pendingTasks
        TaskFilter.COMPLETED -> completedTasks
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            // Custom gradient header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(GradientStart, GradientEnd)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Salut, $userName! 👋",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Ai ${pendingCount} task-uri de făcut",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Row {
                        // Sync button
                        IconButton(
                            onClick = { taskViewModel.syncTasks() },
                            enabled = !uiState.isSyncing
                        ) {
                            if (uiState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Sincronizare",
                                    tint = Color.White
                                )
                            }
                        }

                        // Menu
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Mai multe",
                                    tint = Color.White
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Deconectare") },
                                    onClick = {
                                        showMenu = false
                                        onLogout()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = GradientStart,
                contentColor = Color.White,
                modifier = Modifier.shadow(8.dp, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Adaugă task",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Stats Cards Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Total",
                    count = allTasks.size,
                    icon = Icons.AutoMirrored.Filled.List,
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                    iconColor = MaterialTheme.colorScheme.primary
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "În așteptare",
                    count = pendingCount,
                    icon = Icons.Default.Schedule,
                    backgroundColor = WarningOrange.copy(alpha = 0.15f),
                    iconColor = WarningOrange
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Finalizate",
                    count = completedCount,
                    icon = Icons.Default.CheckCircle,
                    backgroundColor = SuccessGreen.copy(alpha = 0.15f),
                    iconColor = SuccessGreen
                )
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilter.entries.forEach { filter ->
                    val isSelected = uiState.currentFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { taskViewModel.setFilter(filter) },
                        label = {
                            Text(
                                text = when (filter) {
                                    TaskFilter.ALL -> "Toate (${allTasks.size})"
                                    TaskFilter.PENDING -> "Active ($pendingCount)"
                                    TaskFilter.COMPLETED -> "Finalizate ($completedCount)"
                                },
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Task List
            TaskList(
                tasks = currentTasks,
                onTaskClick = { task -> editingTask = task },
                onTaskCheckedChange = { task -> taskViewModel.toggleTaskCompletion(task) },
                onTaskDelete = { task -> taskViewModel.deleteTask(task) },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Add Task Dialog
    if (showAddDialog) {
        TaskDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, description, deadline, priority ->
                taskViewModel.addTask(title, description, deadline, priority)
                showAddDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("Task adăugat cu succes")
                }
            }
        )
    }

    // Edit Task Dialog
    editingTask?.let { task ->
        TaskDialog(
            task = task,
            onDismiss = { editingTask = null },
            onSave = { title, description, deadline, priority ->
                taskViewModel.updateTask(
                    task.copy(
                        title = title,
                        description = description,
                        deadline = deadline,
                        priority = priority
                    )
                )
                editingTask = null
                scope.launch {
                    snackbarHostState.showSnackbar("Task actualizat cu succes")
                }
            },
            onDelete = { taskToDelete ->
                taskViewModel.deleteTask(taskToDelete)
                editingTask = null
                scope.launch {
                    snackbarHostState.showSnackbar("Task șters")
                }
            }
        )
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    count: Int,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}