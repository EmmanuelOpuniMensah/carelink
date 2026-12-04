package com.example.as4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoordinatorScreen(navController: NavController, userId: Int, fullName: String) {

    val context = LocalContext.current
    val dbHelper = DBHelper(context)

    // load all requests - coordinator sees everything
    var allRequests by remember { mutableStateOf(dbHelper.getAllRequests()) }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var showAssignDialog by remember { mutableStateOf(false) }
    var selectedRequest by remember { mutableStateOf<WelfareRequest?>(null) }

    // assign dialog form fields
    var selectedPriority by remember { mutableStateOf("MEDIUM") }
    var selectedWorker by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var internalNotes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val priorities = listOf("LOW", "MEDIUM", "HIGH")
    val filters = listOf(
        "ALL", "SUBMITTED", "UNDER_REVIEW",
        "ASSIGNED", "VISIT_COMPLETED", "VERIFIED", "ESCALATED"
    )

    // get workers for the assign dialog
    var workers by remember { mutableStateOf(dbHelper.getUsersByRole("WORKER")) }

    fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    // filter requests based on selected filter card
    val filteredRequests = if (selectedFilter == "ALL") {
        allRequests.filter { it.status != "DRAFT" }
    } else {
        allRequests.filter { it.status == selectedFilter }
    }

    fun resetForm() {
        selectedPriority = "MEDIUM"
        selectedWorker = ""
        deadline = ""
        internalNotes = ""
        errorMessage = ""
    }

    // assign dialog - outside scaffold
    if (showAssignDialog && selectedRequest != null) {
        AlertDialog(
            onDismissRequest = { showAssignDialog = false },
            title = { Text("Review & Assign Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(
                        text = selectedRequest!!.title,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selectedRequest!!.description,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider()

                    // priority selection
                    Text("Set Priority:", fontWeight = FontWeight.Bold)
                    priorities.forEach { priority ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedPriority == priority,
                                onClick = { selectedPriority = priority }
                            )
                            Text(text = priority)
                        }
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        label = { Text("Response Deadline (dd/MM/yyyy)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider()

                    // worker selection
                    Text("Assign Support Worker:", fontWeight = FontWeight.Bold)
                    if (workers.isEmpty()) {
                        Text(
                            text = "No workers available",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    } else {
                        workers.forEach { worker ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedWorker == worker.id.toString(),
                                    onClick = { selectedWorker = worker.id.toString() }
                                )
                                Text(text = worker.fullName)
                            }
                        }
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = internalNotes,
                        onValueChange = { internalNotes = it },
                        label = { Text("Internal Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                        if (deadline.isEmpty()) {
                            errorMessage = "Please set a deadline"
                        } else if (selectedWorker.isEmpty()) {
                            errorMessage = "Please assign a worker"
                        } else {
                            val updated = selectedRequest!!.copy(
                                status = "ASSIGNED",
                                priority = selectedPriority,
                                deadline = deadline.trim(),
                                assignedWorkerId = selectedWorker.toInt(),
                                notes = internalNotes.trim(),
                                updatedAt = getCurrentTimestamp(),
                                updatedByUserId = userId
                            )
                            dbHelper.updateRequest(updated)
                            // log the assignment
                            dbHelper.addAuditLog(
                                updated.id,
                                userId,
                                "ASSIGNED_TO_WORKER_${selectedWorker}",
                                getCurrentTimestamp()
                            )
                            allRequests = dbHelper.getAllRequests()
                            showAssignDialog = false
                            resetForm()
                        }
                }) {
                    Text("Assign")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                        showAssignDialog = false
                        resetForm()
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Request Inbox",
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
                .padding(16.dp)
        ) {

            // summary boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryBox(
                    label = "Submitted",
                    count = allRequests.count { it.status == "SUBMITTED" }
                )
                SummaryBox(
                    label = "Assigned",
                    count = allRequests.count { it.status == "ASSIGNED" }
                )
                SummaryBox(
                    label = "Completed",
                    count = allRequests.count { it.status == "VISIT_COMPLETED" }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // filter grid - chunked into rows of 3
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.chunked(3).forEach { rowFilters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowFilters.forEach { filter ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                onClick = { selectedFilter = filter },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedFilter == filter)
                                    MaterialTheme.colorScheme.primary
                                    else
                                    MaterialTheme.colorScheme.surfaceVariant
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = if (selectedFilter == filter)
                                    4.dp else 1.dp
                                )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = filter.replace("_", " "),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedFilter == filter)
                                        MaterialTheme.colorScheme.onPrimary
                                        else
                                        MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            }
                        }
                        // fill empty spaces in last row
                        repeat(3 - rowFilters.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredRequests.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No requests found for this filter.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filteredRequests) { request ->
                        CoordinatorRequestCard(
                            request = request,
                            onAssign = {
                                selectedRequest = request
                                // pre fill priority if already set
                                selectedPriority = if (request.priority.isNotEmpty())
                                request.priority else "MEDIUM"
                                internalNotes = request.notes
                                showAssignDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}

// small summary box showing a count and label
@Composable
fun SummaryBox(label: String, count: Int) {
    Card(
        modifier = Modifier.width(110.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// card for each request in the coordinator list
@Composable
fun CoordinatorRequestCard(
    request: WelfareRequest,
    onAssign: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = request.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(status = request.status)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = request.category.replace("_", " "),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = request.description,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Address: ${request.address}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // only show if priority has been set
            if (request.priority.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Priority: ${request.priority}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (request.priority) {
                        "HIGH" -> MaterialTheme.colorScheme.error
                        "MEDIUM" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            // only show if deadline has been set
            if (request.deadline.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Due: ${request.deadline}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Created: ${request.createdAt}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // assign button only for submitted or under review
            if (request.status == "SUBMITTED" || request.status == "UNDER_REVIEW") {
                Button(
                    onClick = onAssign,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Review and Assign",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
