package com.example.as4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(navController: NavController, userId: Int, fullName: String) {

    val context = LocalContext.current
    val dbHelper = DBHelper(context)

    // which tab is currently showing
    var selectedTab by remember { mutableStateOf(0) }

    // load staff and audit data
    var staffList by remember { mutableStateOf(dbHelper.getAllUsers()) }
    var auditLogs by remember { mutableStateOf(dbHelper.getAuditLogs()) }

    // add staff form fields
    var newFullName by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newRole by remember { mutableStateOf("COORDINATOR") }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    val roles = listOf("COORDINATOR", "WORKER", "REVIEWER")
    val tabs = listOf("Staff", "Add Staff", "Audit Trail")

    fun resetForm() {
        newFullName = ""

        newEmail = ""
        newPassword = ""
        newRole = "COORDINATOR"
        errorMessage = ""
        successMessage = ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Admin Panel",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = fullName,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = {
                            PrefsHelper.clearSession(context)
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                    }) {
                        Text("Logout", color = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // tab row
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // show content based on selected tab
            when (selectedTab) {

                // tab 0 - staff list
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "All Staff Accounts",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // summary boxes for each role
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryBox(
                                label = "Coordinators",
                                count = staffList.count { it.role == "COORDINATOR" }
                            )
                            SummaryBox(
                                label = "Workers",
                                count = staffList.count { it.role == "WORKER" }
                            )
                            SummaryBox(
                                label = "Reviewers",
                                count = staffList.count { it.role == "REVIEWER" }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // filter out residents and admin accounts
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                staffList.filter {
                                    it.role != "RESIDENT" && it.role != "ADMIN"
                                }
                            ) { staff ->
                                StaffCard(staff = staff)
                            }
                        }
                    }
                }

                //add new staff account
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Add New Staff Account",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = newFullName,
                            onValueChange = { newFullName = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = newEmail,
                            onValueChange = { newEmail = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // password hidden
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // role selection
                        Text("Select Role:", fontWeight = FontWeight.Bold)
                        roles.forEach { role ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = newRole == role,
                                    onClick = { newRole = role }
                                )
                                Text(text = role)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // error card
                        if (errorMessage.isNotEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        // green success card
                        if (successMessage.isNotEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFE8F5E9)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = successMessage,
                                    color = Color(0xFF388E3C),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (newFullName.isEmpty() || newEmail.isEmpty() || newPassword.isEmpty()) {
                                    errorMessage = "Please fill in all fields"
                                    successMessage = ""
                                } else {
                                    // create the new staff account
                                    val newStaff = Userclass(
                                        fullName = newFullName.trim(),
                                        email = newEmail.trim(),
                                        password = newPassword.trim(),
                                        role = newRole
                                    )
                                    val result = dbHelper.addUser(newStaff)
                                    if (result > 0) {
                                        // refresh staff list so new account appears
                                        successMessage = "$newRole account created successfully!"
                                        errorMessage = ""
                                        staffList = dbHelper.getAllUsers()
                                        resetForm()
                                    } else {
                                        errorMessage = "Failed. Email may already exist."
                                        successMessage = ""
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Create Staff Account",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // tab 2 - audit trail
                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Audit Trail",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${auditLogs.size} actions recorded",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (auditLogs.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No audit logs yet.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            // newest logs shown first
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(auditLogs) { log ->
                                    AuditLogCard(log = log)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// card showing staff name email and role badge
@Composable
fun StaffCard(staff: Userclass) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // name and email on the left
            Column {
                Text(
                    text = staff.fullName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = staff.email,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // coloured role badge on the right
            Surface(
                color = when (staff.role) {
                    "COORDINATOR" -> MaterialTheme.colorScheme.primary
                    "WORKER" -> MaterialTheme.colorScheme.secondary
                    "REVIEWER" -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.outline
                },
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = staff.role,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// card for each audit log entry
@Composable
fun AuditLogCard(log: AuditLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // what happened
                Text(
                    text = log.action,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                // log id
                Text(
                    text = "#${log.id}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // which request and who did it
            Text(
                text = "Request ID: ${log.requestId} | User ID: ${log.userId}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // when it happened
            Text(
                text = log.timestamp,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
