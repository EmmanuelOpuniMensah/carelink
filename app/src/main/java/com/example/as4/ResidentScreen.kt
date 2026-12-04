package com.example.as4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResidentScreen(navController: NavController, userId: Int, fullName: String) {

    val context = LocalContext.current
    val dbHelper = DBHelper(context)

    // load requests for this resident
    var requests by remember { mutableStateOf(dbHelper.getRequestsByResident(userId)) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedRequest by remember { mutableStateOf<WelfareRequest?>(null) }

    // form field states
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ROUTINE_CHECK") }
    var errorMessage by remember { mutableStateOf("") }

    // the three categories from the scenario
    val categories = listOf("ROUTINE_CHECK", "MISSED_CONTACT", "WELLBEING_CONCERN")

    fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    fun resetForm() {
        title = ""
        description = ""
        address = ""
        notes = ""
        selectedCategory = "ROUTINE_CHECK"
        errorMessage = ""
    }

    // add dialog - outside scaffold to avoid layout issues
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Welfare Request", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Address") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // category selection
                    Text("Category:", fontWeight = FontWeight.Bold)
                    categories.forEach { category ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category }
                            )
                            Text(
                                text = category.replace("_", " "),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    // save as draft
                    OutlinedButton(onClick = {
                            if (title.isEmpty() || description.isEmpty() || address.isEmpty()) {
                                errorMessage = "Please fill in all required fields"
                            } else {
                                val request = WelfareRequest(
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = selectedCategory,
                                    address = address.trim(),
                                    notes = notes.trim(),
                                    status = "DRAFT",
                                    residentId = userId,
                                    createdAt = getCurrentTimestamp(),
                                    updatedAt = getCurrentTimestamp(),
                                    updatedByUserId = userId
                                )
                                dbHelper.addRequest(request)
                                dbHelper.addAuditLog(0, userId, "DRAFT_CREATED", getCurrentTimestamp())
                                requests = dbHelper.getRequestsByResident(userId)
                                showAddDialog = false
                                resetForm()
                            }
                    }) {
                        Text("Save Draft", fontWeight = FontWeight.Bold)
                    }

                    // submit request
                    Button(onClick = {
                            if (title.isEmpty() || description.isEmpty() || address.isEmpty()) {
                                errorMessage = "Please fill in all required fields"
                            } else {
                                val request = WelfareRequest(
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = selectedCategory,
                                    address = address.trim(),
                                    notes = notes.trim(),
                                    status = "SUBMITTED",
                                    residentId = userId,
                                    createdAt = getCurrentTimestamp(),
                                    updatedAt = getCurrentTimestamp(),
                                    updatedByUserId = userId
                                )
                                dbHelper.addRequest(request)
                                dbHelper.addAuditLog(0, userId, "REQUEST_SUBMITTED", getCurrentTimestamp())
                                requests = dbHelper.getRequestsByResident(userId)
                                showAddDialog = false
                                resetForm()
                            }
                    }) {
                        Text("Submit", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                        showAddDialog = false
                        resetForm()
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    // edit dialog - only for drafts
    if (showEditDialog && selectedRequest != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Draft", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Address") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Category:", fontWeight = FontWeight.Bold)
                    categories.forEach { category ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category }
                            )
                            Text(
                                text = category.replace("_", " "),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    OutlinedButton(onClick = {
                            if (title.isEmpty() || description.isEmpty() || address.isEmpty()) {
                                errorMessage = "Please fill in all required fields"
                            } else {
                                // copy updates only changed fields
                                val updated = selectedRequest!!.copy(
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = selectedCategory,
                                    address = address.trim(),
                                    notes = notes.trim(),
                                    status = "DRAFT",
                                    updatedAt = getCurrentTimestamp(),
                                    updatedByUserId = userId
                                )
                                dbHelper.updateRequest(updated)
                                requests = dbHelper.getRequestsByResident(userId)
                                showEditDialog = false
                                resetForm()
                            }
                    }) {
                        Text("Save Draft", fontWeight = FontWeight.Bold)
                    }

                    Button(onClick = {
                            if (title.isEmpty() || description.isEmpty() || address.isEmpty()) {
                                errorMessage = "Please fill in all required fields"
                            } else {
                                val updated = selectedRequest!!.copy(
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = selectedCategory,
                                    address = address.trim(),
                                    notes = notes.trim(),
                                    status = "SUBMITTED",
                                    updatedAt = getCurrentTimestamp(),
                                    updatedByUserId = userId
                                )
                                dbHelper.updateRequest(updated)
                                dbHelper.addAuditLog(
                                    updated.id,
                                    userId,
                                    "REQUEST_SUBMITTED",
                                    getCurrentTimestamp()
                                )
                                requests = dbHelper.getRequestsByResident(userId)
                                showEditDialog = false
                                resetForm()
                            }
                    }) {
                        Text("Submit", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                        showEditDialog = false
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
                            text = "My Requests",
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
                            text = requests.count { it.status == "DRAFT" }.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Drafts",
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
                            text = requests.count { it.status == "SUBMITTED" }.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Submitted",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = requests.count {
                                it.status == "VERIFIED" || it.status == "ESCALATED"
                            }.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "Resolved",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // submit new request button
            Button(
                onClick = {
                    resetForm()
                    showAddDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Submit New Welfare Request",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "My Welfare Requests",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (requests.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No requests yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the button above to submit a new welfare request",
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
                    items(requests) { request ->
                        RequestCard(
                            request = request,
                            onEdit = {
                                if (request.status == "DRAFT") {
                                    selectedRequest = request
                                    title = request.title
                                    description = request.description
                                    address = request.address
                                    notes = request.notes
                                    selectedCategory = request.category
                                    showEditDialog = true
                                }
                            },
                            onDelete = {
                                // only drafts can be deleted
                                if (request.status == "DRAFT") {
                                    dbHelper.deleteRequest(request.id)
                                    requests = dbHelper.getRequestsByResident(userId)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// card composable for each request
@Composable
fun RequestCard(
    request: WelfareRequest,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp)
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
            HorizontalDivider()
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = request.category.replace("_", " "),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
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

            // only show deadline if one has been set
            if (request.deadline.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Due: ${request.deadline}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            StatusTimeline(currentStatus = request.status)

            // edit and delete only for drafts
            if (request.status == "DRAFT") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onDelete,
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// coloured chip showing the status
@Composable
fun StatusChip(status: String) {
    val color = when (status) {
        "DRAFT" -> MaterialTheme.colorScheme.outline
        "SUBMITTED" -> MaterialTheme.colorScheme.primary
        "UNDER_REVIEW" -> MaterialTheme.colorScheme.tertiary
        "ASSIGNED" -> MaterialTheme.colorScheme.secondary
        "VISIT_COMPLETED" -> MaterialTheme.colorScheme.secondaryContainer
        "VERIFIED" -> MaterialTheme.colorScheme.primary
        "ESCALATED" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline
    }
    Surface(
        color = color,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.replace("_", " "),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

// progress dots showing where request is in the workflow
@Composable
fun StatusTimeline(currentStatus: String) {
    val statuses = listOf(
        "SUBMITTED",
        "UNDER_REVIEW",
        "ASSIGNED",
        "VISIT_COMPLETED",
        "VERIFIED"
    )
    val currentIndex = statuses.indexOf(currentStatus)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        statuses.forEachIndexed { index, status ->
            val isReached = index <= currentIndex
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isReached) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(10.dp)
                ) {}
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = status.take(3),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isReached) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
