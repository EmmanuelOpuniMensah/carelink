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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewerScreen(navController: NavController, userId: Int, fullName: String) {

    val context = LocalContext.current
    val dbHelper = DBHelper(context)

    // load the three lists the reviewer needs
    var completedVisits by remember { mutableStateOf(dbHelper.getRequestsByStatus("VISIT_COMPLETED")) }
    var verifiedVisits by remember { mutableStateOf(dbHelper.getRequestsByStatus("VERIFIED")) }
    var escalatedVisits by remember { mutableStateOf(dbHelper.getRequestsByStatus("ESCALATED")) }

    var selectedFilter by remember { mutableStateOf("VISIT_COMPLETED") }
    var showReviewDialog by remember { mutableStateOf(false) }
    var selectedVisit by remember { mutableStateOf<WelfareRequest?>(null) }
    var escalationReason by remember { mutableStateOf("") }
    var selectedEscalationCategory by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    // predefined escalation reasons - structured escalation extra feature
    val escalationCategories = listOf(
        "Safeguarding Concern",
        "Medical Emergency",
        "Mental Health Crisis",
        "No Response at Address",
        "Further Investigation Required"
    )

    val filters = listOf("VISIT_COMPLETED", "VERIFIED", "ESCALATED")

    fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    // refresh all three lists after an action
    fun refreshLists() {
        completedVisits = dbHelper.getRequestsByStatus("VISIT_COMPLETED")
        verifiedVisits = dbHelper.getRequestsByStatus("VERIFIED")
        escalatedVisits = dbHelper.getRequestsByStatus("ESCALATED")
    }

    // return the correct list based on selected filter
    val filteredVisits = when (selectedFilter) {
        "VISIT_COMPLETED" -> completedVisits
        "VERIFIED" -> verifiedVisits
        "ESCALATED" -> escalatedVisits
        else -> completedVisits
    }

    fun resetForm() {
        escalationReason = ""
        selectedEscalationCategory = ""
        errorMessage = ""
    }

    // review dialog - outside scaffold
    if (showReviewDialog && selectedVisit != null) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Review Visit", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    // show visit details
                    Text(
                        text = selectedVisit!!.title,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Category: ${selectedVisit!!.category.replace("_", " ")}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Address: ${selectedVisit!!.address}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // show workers outcome notes
                    if (selectedVisit!!.notes.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = "Worker Outcome Notes:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = selectedVisit!!.notes,
                            fontSize = 13.sp
                        )
                    }

                    HorizontalDivider()

                    // escalation section
                    Text(
                        text = "If escalating, select reason:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    escalationCategories.forEach { category ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedEscalationCategory == category,
                                onClick = { selectedEscalationCategory = category }
                            )
                            Text(
                                text = category,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // optional extra notes
                    OutlinedTextField(
                        value = escalationReason,
                        onValueChange = { escalationReason = it },
                        label = { Text("Additional Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    // verify button
                    Button(
                        onClick = {
                            val updated = selectedVisit!!.copy(
                                status = "VERIFIED",
                                updatedAt = getCurrentTimestamp(),
                                updatedByUserId = userId
                            )
                            dbHelper.updateRequest(updated)
                            dbHelper.addAuditLog(
                                updated.id,
                                userId,
                                "VERIFIED",
                                getCurrentTimestamp()
                            )
                            refreshLists()
                            showReviewDialog = false
                            resetForm()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Verify", fontWeight = FontWeight.Bold)
                    }

                    // escalate button - needs a category selected first
                    Button(
                        onClick = {
                            if (selectedEscalationCategory.isEmpty()) {
                                errorMessage = "Please select an escalation reason"
                            } else {
                                // combine category and optional notes
                                val fullReason = if (escalationReason.isNotEmpty())
                                "$selectedEscalationCategory — $escalationReason"
                                else
                                selectedEscalationCategory

                                val updated = selectedVisit!!.copy(
                                    status = "ESCALATED",
                                    notes = fullReason,
                                    updatedAt = getCurrentTimestamp(),
                                    updatedByUserId = userId
                                )
                                dbHelper.updateRequest(updated)
                                dbHelper.addAuditLog(
                                    updated.id,
                                    userId,
                                    "ESCALATED — $fullReason",
                                    getCurrentTimestamp()
                                )
                                refreshLists()
                                showReviewDialog = false
                                resetForm()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Escalate", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                        showReviewDialog = false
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
                            text = "Review Queue",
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

            // summary cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                            text = completedVisits.size.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Awaiting",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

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
                            text = verifiedVisits.size.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Verified",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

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
                            text = escalatedVisits.size.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Escalated",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // filter cards - only 3 so fits in one row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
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
                            defaultElevation = if (selectedFilter == filter) 4.dp else 1.dp
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.replace("_", " "),
                                fontSize = 10.sp,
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
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredVisits.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No visits found",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Check back after workers complete their visits",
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
                    items(filteredVisits) { visit ->
                        ReviewerVisitCard(
                            visit = visit,
                            onReview = {
                                selectedVisit = visit
                                resetForm()
                                showReviewDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}

// card for each visit in the reviewer list
@Composable
fun ReviewerVisitCard(
    visit: WelfareRequest,
    onReview: () -> Unit
) {
    // card colour changes based on status
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (visit.status) {
                "ESCALATED" -> MaterialTheme.colorScheme.errorContainer
                "VERIFIED" -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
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

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = visit.category.replace("_", " "),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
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
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // priority badge if set
            if (visit.priority.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = when (visit.priority) {
                        "HIGH" -> MaterialTheme.colorScheme.error
                        "MEDIUM" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.outline
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "Priority: ${visit.priority}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // show notes if there are any
            if (visit.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Notes:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = visit.notes,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Last updated: ${visit.updatedAt}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // review button only for completed visits
            if (visit.status == "VISIT_COMPLETED") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onReview,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Review This Visit",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
