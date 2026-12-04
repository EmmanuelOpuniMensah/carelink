package com.example.as4

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "carelink.db"
        private const val DATABASE_VERSION = 4

        // users table
        private const val tbUsers = "tblUsers"
        private const val tblUserID = "id"
        private const val tblUserFullName = "fullName"
        private const val tblUserEmail = "email"
        private const val tblUserPassword = "password"
        private const val tblUserRole = "role"

        // requests table
        private const val tbRequests = "tblRequests"
        private const val tblReqID = "id"
        private const val tblReqTitle = "title"
        private const val tblReqDescription = "description"
        private const val tblReqCategory = "category"
        private const val tblReqAddress = "address"
        private const val tblReqNotes = "notes"
        private const val tblReqStatus = "status"
        private const val tblReqPriority = "priority"
        private const val tblReqDeadline = "deadline"
        private const val tblReqResidentId = "residentId"
        private const val tblReqWorkerId = "assignedWorkerId"
        private const val tblReqCreatedAt = "createdAt"
        private const val tblReqUpdatedAt = "updatedAt"
        private const val tblReqUpdatedBy = "updatedByUserId"

        // audit table
        private const val tbAudit = "tblAudit"
        private const val tblAuditID = "id"
        private const val tblAuditRequestId = "requestId"
        private const val tblAuditUserId = "userId"
        private const val tblAuditAction = "auditAction"
        private const val tblAuditTimestamp = "auditTimestamp"
    }

    // hash password using SHA-256 before saving to database
    private fun hashPassword(password: String): String {
        val md = java.security.MessageDigest.getInstance("SHA-256")
        val hashBytes = md.digest(password.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    override fun onCreate(p0: SQLiteDatabase?) {

        // create users table
        val createUsers = "CREATE TABLE $tbUsers(" +
            "$tblUserID INTEGER PRIMARY KEY AUTOINCREMENT," +
            "$tblUserFullName TEXT NOT NULL," +
            "$tblUserEmail TEXT NOT NULL," +
            "$tblUserPassword TEXT NOT NULL," +
            "$tblUserRole TEXT NOT NULL)"
        p0?.execSQL(createUsers)

        // create requests table
        val createRequests = "CREATE TABLE $tbRequests(" +
            "$tblReqID INTEGER PRIMARY KEY AUTOINCREMENT," +
            "$tblReqTitle TEXT NOT NULL," +
            "$tblReqDescription TEXT NOT NULL," +
            "$tblReqCategory TEXT NOT NULL," +
            "$tblReqAddress TEXT NOT NULL," +
            "$tblReqNotes TEXT," +
            "$tblReqStatus TEXT NOT NULL," +
            "$tblReqPriority TEXT," +
            "$tblReqDeadline TEXT," +
            "$tblReqResidentId INTEGER," +
            "$tblReqWorkerId INTEGER," +
            "$tblReqCreatedAt TEXT," +
            "$tblReqUpdatedAt TEXT," +
            "$tblReqUpdatedBy INTEGER)"
        p0?.execSQL(createRequests)

        // create audit table
        val createAudit = "CREATE TABLE $tbAudit(" +
            "$tblAuditID INTEGER PRIMARY KEY AUTOINCREMENT," +
            "$tblAuditRequestId INTEGER," +
            "$tblAuditUserId INTEGER," +
            "$tblAuditAction TEXT NOT NULL," +
            "$tblAuditTimestamp TEXT NOT NULL)"
        p0?.execSQL(createAudit)

        // seed default staff accounts
        seedStaffAccounts(p0)
    }

    // called when database version changes
    override fun onUpgrade(p0: SQLiteDatabase?, p1: Int, p2: Int) {
        p0?.execSQL("DROP TABLE IF EXISTS $tbAudit")
        p0?.execSQL("DROP TABLE IF EXISTS $tbRequests")
        p0?.execSQL("DROP TABLE IF EXISTS $tbUsers")
        onCreate(p0)
    }

    // add default staff when db is first created
    private fun seedStaffAccounts(p0: SQLiteDatabase?) {
        val staffList = listOf(
            Triple("Care Coordinator", "coordinator@carelink.com", "COORDINATOR"),
            Triple("Support Worker", "worker@carelink.com", "WORKER"),
            Triple("Safeguarding Reviewer", "reviewer@carelink.com", "REVIEWER"),
            Triple("Admin", "admin@carelink.com", "ADMIN")
        )
        for ((name, email, role) in staffList) {
            val values = ContentValues()
            values.put(tblUserFullName, name)
            values.put(tblUserEmail, email)
            values.put(tblUserPassword, hashPassword("password123"))
            values.put(tblUserRole, role)
            p0?.insert(tbUsers, null, values)
        }
    }

    // add a new user to the database
    fun addUser(user: Userclass): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(tblUserFullName, user.fullName)
        values.put(tblUserEmail, user.email)
        values.put(tblUserPassword, hashPassword(user.password))
        values.put(tblUserRole, user.role)
        val result = db.insert(tbUsers, null, values)
        return result
    }

    // check login details - returns user or null
    fun loginUser(email: String, password: String): Userclass? {
        val db = this.readableDatabase
        // using ? placeholders to prevent sql injection
        val query = "SELECT * FROM $tbUsers WHERE $tblUserEmail = ? AND $tblUserPassword = ?"
        val cursor = db.rawQuery(query, arrayOf(email, hashPassword(password)))
        var user: Userclass? = null
        if (cursor.moveToFirst()) {
            user = Userclass(
                fullName = cursor.getString(cursor.getColumnIndexOrThrow(tblUserFullName)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(tblUserEmail)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(tblUserPassword)),
                role = cursor.getString(cursor.getColumnIndexOrThrow(tblUserRole)),
                id = cursor.getInt(cursor.getColumnIndexOrThrow(tblUserID))
            )
        }
        cursor.close()
        return user
    }

    // get all users with a specific role
    fun getUsersByRole(role: String): List<Userclass> {
        val db = this.readableDatabase
        val query = "SELECT * FROM $tbUsers WHERE $tblUserRole = ?"
        val cursor = db.rawQuery(query, arrayOf(role))
        val list = mutableListOf<Userclass>()
        while (cursor.moveToNext()) {
            list.add(
                Userclass(
                    fullName = cursor.getString(cursor.getColumnIndexOrThrow(tblUserFullName)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(tblUserEmail)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(tblUserPassword)),
                    role = cursor.getString(cursor.getColumnIndexOrThrow(tblUserRole)),
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(tblUserID))
                )
            )
        }
        cursor.close()
        return list
    }

    // get every user - used by admin screen
    fun getAllUsers(): List<Userclass> {
        val db = this.readableDatabase
        val query = "SELECT * FROM $tbUsers"
        val cursor = db.rawQuery(query, null)
        val list = mutableListOf<Userclass>()
        while (cursor.moveToNext()) {
            list.add(
                Userclass(
                    fullName = cursor.getString(cursor.getColumnIndexOrThrow(tblUserFullName)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(tblUserEmail)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(tblUserPassword)),
                    role = cursor.getString(cursor.getColumnIndexOrThrow(tblUserRole)),
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(tblUserID))
                )
            )
        }
        cursor.close()
        return list
    }

    // save a new welfare request
    fun addRequest(request: WelfareRequest): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(tblReqTitle, request.title)
        values.put(tblReqDescription, request.description)
        values.put(tblReqCategory, request.category)
        values.put(tblReqAddress, request.address)
        values.put(tblReqNotes, request.notes)
        values.put(tblReqStatus, request.status)
        values.put(tblReqPriority, request.priority)
        values.put(tblReqDeadline, request.deadline)
        values.put(tblReqResidentId, request.residentId)
        values.put(tblReqWorkerId, request.assignedWorkerId)
        values.put(tblReqCreatedAt, request.createdAt)
        values.put(tblReqUpdatedAt, request.updatedAt)
        values.put(tblReqUpdatedBy, request.updatedByUserId)
        val result = db.insert(tbRequests, null, values)
        return result
    }

    // get every request - used by coordinator
    fun getAllRequests(): List<WelfareRequest> {
        val db = this.readableDatabase
        val query = "SELECT * FROM $tbRequests"
        val cursor = db.rawQuery(query, null)
        val list = mutableListOf<WelfareRequest>()
        while (cursor.moveToNext()) {
            list.add(cursorToRequest(cursor))
        }
        cursor.close()
        return list
    }

    // get requests for one resident only
    fun getRequestsByResident(residentId: Int): List<WelfareRequest> {
        val db = this.readableDatabase
        val query = "SELECT * FROM $tbRequests WHERE $tblReqResidentId = ?"
        val cursor = db.rawQuery(query, arrayOf(residentId.toString()))
        val list = mutableListOf<WelfareRequest>()
        while (cursor.moveToNext()) {
            list.add(cursorToRequest(cursor))
        }
        cursor.close()
        return list
    }

    // get requests assigned to a specific worker
    fun getRequestsByWorker(workerId: Int): List<WelfareRequest> {
        val db = this.readableDatabase
        val query = "SELECT * FROM $tbRequests WHERE $tblReqWorkerId = ?"
        val cursor = db.rawQuery(query, arrayOf(workerId.toString()))
        val list = mutableListOf<WelfareRequest>()
        while (cursor.moveToNext()) {
            list.add(cursorToRequest(cursor))
        }
        cursor.close()
        return list
    }

    // get requests by status - used by reviewer screen
    fun getRequestsByStatus(status: String): List<WelfareRequest> {
        val db = this.readableDatabase
        val query = "SELECT * FROM $tbRequests WHERE $tblReqStatus = ?"
        val cursor = db.rawQuery(query, arrayOf(status))
        val list = mutableListOf<WelfareRequest>()
        while (cursor.moveToNext()) {
            list.add(cursorToRequest(cursor))
        }
        cursor.close()
        return list
    }

    // update an existing request
    fun updateRequest(request: WelfareRequest): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(tblReqStatus, request.status)
        values.put(tblReqPriority, request.priority)
        values.put(tblReqDeadline, request.deadline)
        values.put(tblReqWorkerId, request.assignedWorkerId)
        values.put(tblReqNotes, request.notes)
        values.put(tblReqUpdatedAt, request.updatedAt)
        values.put(tblReqUpdatedBy, request.updatedByUserId)
        val result = db.update(
            tbRequests,
            values,
            "$tblReqID = ?",
            arrayOf(request.id.toString())
        )
        return result
    }

    // delete a request - only drafts should be deleted
    fun deleteRequest(requestId: Int): Int {
        val db = this.writableDatabase
        val result = db.delete(
            tbRequests,
            "$tblReqID = ?",
            arrayOf(requestId.toString())
        )
        return result
    }

    // add an entry to the audit log
    fun addAuditLog(requestId: Int, userId: Int, action: String, timestamp: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(tblAuditRequestId, requestId)
        values.put(tblAuditUserId, userId)
        values.put(tblAuditAction, action)
        values.put(tblAuditTimestamp, timestamp)
        val result = db.insert(tbAudit, null, values)
        return result
    }

    // get all audit logs newest first
    fun getAuditLogs(): List<AuditLog> {
        val db = this.readableDatabase
        val query = "SELECT * FROM $tbAudit ORDER BY $tblAuditID DESC"
        val cursor = db.rawQuery(query, null)
        val list = mutableListOf<AuditLog>()
        while (cursor.moveToNext()) {
            list.add(
                AuditLog(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(tblAuditID)),
                    requestId = cursor.getInt(cursor.getColumnIndexOrThrow(tblAuditRequestId)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(tblAuditUserId)),
                    action = cursor.getString(cursor.getColumnIndexOrThrow(tblAuditAction)),
                    timestamp = cursor.getString(cursor.getColumnIndexOrThrow(tblAuditTimestamp))
                )
            )
        }
        cursor.close()
        return list
    }

    // helper to convert a cursor row into a WelfareRequest object
    private fun cursorToRequest(cursor: android.database.Cursor): WelfareRequest {
        return WelfareRequest(
            cursor.getString(cursor.getColumnIndexOrThrow(tblReqTitle)),
            cursor.getString(cursor.getColumnIndexOrThrow(tblReqDescription)),
            id = cursor.getInt(cursor.getColumnIndexOrThrow(tblReqID)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(tblReqCategory)),
            address = cursor.getString(cursor.getColumnIndexOrThrow(tblReqAddress)),
            notes = cursor.getString(cursor.getColumnIndexOrThrow(tblReqNotes)) ?: "",
            status = cursor.getString(cursor.getColumnIndexOrThrow(tblReqStatus)),
            priority = cursor.getString(cursor.getColumnIndexOrThrow(tblReqPriority)) ?: "",
            deadline = cursor.getString(cursor.getColumnIndexOrThrow(tblReqDeadline)) ?: "",
            residentId = cursor.getInt(cursor.getColumnIndexOrThrow(tblReqResidentId)),
            assignedWorkerId = cursor.getInt(cursor.getColumnIndexOrThrow(tblReqWorkerId)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(tblReqCreatedAt)) ?: "",
            updatedAt = cursor.getString(cursor.getColumnIndexOrThrow(tblReqUpdatedAt)) ?: "",
            updatedByUserId = cursor.getInt(cursor.getColumnIndexOrThrow(tblReqUpdatedBy))
        )
    }
}
