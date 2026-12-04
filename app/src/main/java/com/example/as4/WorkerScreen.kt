package com.example.as4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerScreen(navController: NavController, userId: Int, fullName: String) {

    val context = LocalContext.current
    val dbHelper = DBHelper(context)

    // only load visits assigned to this worker
    var visits by remember { mutableStateOf(dbHelper.getRequestsByWorker(userId)) }
    var showCompleteDialog by remember { mutableStateOf(false) }
    var selectedVisit by remember { mutableStateOf<WelfareRequest?>(null) }
    var outcomeNotes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    // check if a visit deadline has passed
    fun isOverdue(deadline: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val deadlineDate = sdf.parse(deadline)
            deadlineDate != null && deadlineDate.before(Date())
        } catch (e: Exception) {
            false
        }
    }

    // returns how many days until deadline as a readable string
    fun getDeadlineLabel(deadline: String): String {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val deadlineDate = sdf.parse(deadline) ?: return "No deadline"
            val today = Date()
            val diff = deadlineDate.time - today.time
            val days = (diff / (1000 * 60 * 60 * 24)).toInt()
            when {
                days < 0 -> "Overdue by ${-days} day(s)"
                days == 0 -> "Due today"
                else -> "Due in $days day(s)"
            }
        } catch (e: Exception) {
            deadline
        }
    }

    // sort visits by priority then deadline - urgent ones at the top
    val sortedVisits = visits
        .filter { it.status == "ASSIGNED" || it.status == "VISIT_COMPLETED" }
        .sortedWith(compareBy(
            {
                when (it.priority) {
                    "HIGH" -> 0
                    "MEDIUM" -> 1
                    "LOW" -> 2
                    else -> 3
                }
            },
            { it.deadline }
    ))

    // complete dialog - outside scaffold
    if (showCompleteDialog && selectedVisit != null) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = { Text("Complete Visit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(
                        text = selectedVisit!!.title,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Address: ${selectedVisit!!.address}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider()

                    // notes are required before completing
                    OutlinedTextField(
                        value = outcomeNotes,
                        onValueChange = { outcomeNotes = it },
                        label = { Text("Outcome Notes (required)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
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
                        // mandatory notes gate - cant complete without notes
                        if (outcomeNotes.isEmpty()) {
                            errorMessage = "Outcome notes are required before completing"
                        } else {
                            val updated = selectedVisit!!.copy(
                                status = "VISIT_COMPLETED",
                                notes = outcomeNotes.trim(),
                                updatedAt = getCurrentTimestamp(),
                                updatedByUserId = userId
                            )
                            dbHelper.updateRequest(updated)
                            dbHelper.addAuditLog(
                                updated.id,
                                userId,
                                "VISIT_COMPLETED",
                                getCurrentTimestamp()
                            )
                            // refresh the list
                            visits = dbHelper.getRequestsByWorker(userId)
                            showCompleteDialog = false
                            outcomeNotes = ""
                        }
                }) {
                    Text("Mark as Completed")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                        showCompleteDialog = false
                        outcomeNotes = ""
                        errorMessage = ""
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
                            text = "My Visits",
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {

            // summary cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // assigned count
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = visits.count { it.status == "ASSIGNED" }.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Assigned",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // completed count
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = visits.count { it.status == "VISIT_COMPLETED" }.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Completed",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                // overdue count
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = visits.count {
                                it.status == "ASSIGNED" && isOverdue(it.deadline)
                            }.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Overdue",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (sortedVisits.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No visits assigned yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Check back after a coordinator assigns you a visit",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(sortedVisits) { visit ->
                        WorkerVisitCard(
                            visit = visit,
                            deadlineLabel = getDeadlineLabel(visit.deadline),
                            isOverdue = isOverdue(visit.deadline),
                            onComplete = {
                                selectedVisit = visit
                                outcomeNotes = ""
                                errorMessage = ""
                                showCompleteDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}

// card for each visit assigned to the worker
@Composable
fun WorkerVisitCard(
    visit: WelfareRequest,
    deadlineLabel: String,
    isOverdue: Boolean,
    onComplete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            // red background if overdue and not completed yet
            containerColor = if (isOverdue && visit.status == "ASSIGNED")
            MaterialTheme.colorScheme.errorContainer
            else
            MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = visit.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(status = visit.status)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            // priority badge
            if (visit.priority.isNotEmpty()) {
                Surface(
                    color = when (visit.priority) {
                        "HIGH" -> MaterialTheme.colorScheme.error
                        "MEDIUM" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.outline
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = visit.priority,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.surface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = visit.category.replace("_", " "),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = visit.description,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Address: ${visit.address}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            // deadline countdown card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isOverdue)
                    MaterialTheme.colorScheme.errorContainer
                    else
                    MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = deadlineLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOverdue)
                    MaterialTheme.colorScheme.error
                    else
                    MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // show outcome notes if visit is completed
            if (visit.status == "VISIT_COMPLETED" && visit.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Outcome Notes:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = visit.notes,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // complete button only for assigned visits
            if (visit.status == "ASSIGNED") {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        // red button if overdue
                        containerColor = if (isOverdue)
                        MaterialTheme.colorScheme.error
                        else
                        MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (isOverdue) "Complete Overdue Visit" else "Record Visit Outcome",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
