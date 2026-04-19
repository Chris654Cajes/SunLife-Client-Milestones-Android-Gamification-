package com.sunlife.clientmilestones.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.sunlife.clientmilestones.model.Client
import com.sunlife.clientmilestones.model.ClientStatus
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "sunlife_clients.db"
        const val DATABASE_VERSION = 1

        const val TABLE_CLIENTS = "clients"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_CONTACT = "contact_number"
        const val COL_EMAIL = "email"
        const val COL_STATUS = "status"
        const val COL_APPOINTMENT_DATE = "appointment_date"
        const val COL_APPOINTMENT_TIME = "appointment_time"
        const val COL_NOTES = "notes"
        const val COL_POINTS = "points"
        const val COL_CREATED_AT = "created_at"
        const val COL_UPDATED_AT = "updated_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_CLIENTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_CONTACT TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL,
                $COL_STATUS TEXT DEFAULT '${ClientStatus.NEWLY_ADDED}',
                $COL_APPOINTMENT_DATE TEXT DEFAULT '',
                $COL_APPOINTMENT_TIME TEXT DEFAULT '',
                $COL_NOTES TEXT DEFAULT '',
                $COL_POINTS INTEGER DEFAULT 0,
                $COL_CREATED_AT TEXT,
                $COL_UPDATED_AT TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CLIENTS")
        onCreate(db)
    }

    private fun now(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    fun insertClient(client: Client): Long {
        val db = writableDatabase
        val points = ClientStatus.pointsFor(client.status)
        val values = ContentValues().apply {
            put(COL_NAME, client.name)
            put(COL_CONTACT, client.contactNumber)
            put(COL_EMAIL, client.email)
            put(COL_STATUS, client.status)
            put(COL_APPOINTMENT_DATE, client.appointmentDate)
            put(COL_APPOINTMENT_TIME, client.appointmentTime)
            put(COL_NOTES, client.notes)
            put(COL_POINTS, points)
            put(COL_CREATED_AT, now())
            put(COL_UPDATED_AT, now())
        }
        return db.insert(TABLE_CLIENTS, null, values)
    }

    fun updateClient(client: Client): Int {
        val db = writableDatabase
        val existingPoints = getClientById(client.id)?.points ?: 0
        val newStatusPoints = ClientStatus.pointsFor(client.status)
        val updatedPoints = maxOf(existingPoints, newStatusPoints)

        val values = ContentValues().apply {
            put(COL_NAME, client.name)
            put(COL_CONTACT, client.contactNumber)
            put(COL_EMAIL, client.email)
            put(COL_STATUS, client.status)
            put(COL_APPOINTMENT_DATE, client.appointmentDate)
            put(COL_APPOINTMENT_TIME, client.appointmentTime)
            put(COL_NOTES, client.notes)
            put(COL_POINTS, updatedPoints)
            put(COL_UPDATED_AT, now())
        }
        return db.update(TABLE_CLIENTS, values, "$COL_ID = ?", arrayOf(client.id.toString()))
    }

    fun deleteClient(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_CLIENTS, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun getClientById(id: Long): Client? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_CLIENTS, null, "$COL_ID = ?",
            arrayOf(id.toString()), null, null, null
        )
        return if (cursor.moveToFirst()) {
            cursorToClient(cursor).also { cursor.close() }
        } else {
            cursor.close()
            null
        }
    }

    fun getAllClients(query: String = "", statusFilter: String = ""): List<Client> {
        val db = readableDatabase
        val conditions = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (query.isNotBlank()) {
            conditions.add(
                "($COL_NAME LIKE ? OR $COL_CONTACT LIKE ? OR $COL_EMAIL LIKE ?)"
            )
            val like = "%$query%"
            args.addAll(listOf(like, like, like))
        }
        if (statusFilter.isNotBlank()) {
            conditions.add("$COL_STATUS = ?")
            args.add(statusFilter)
        }

        val where = if (conditions.isEmpty()) null else conditions.joinToString(" AND ")
        val whereArgs = if (args.isEmpty()) null else args.toTypedArray()

        val cursor = db.query(
            TABLE_CLIENTS, null, where, whereArgs,
            null, null, "$COL_NAME ASC"
        )
        val clients = mutableListOf<Client>()
        while (cursor.moveToNext()) {
            clients.add(cursorToClient(cursor))
        }
        cursor.close()
        return clients
    }

    fun getTotalPoints(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT SUM($COL_POINTS) FROM $TABLE_CLIENTS", null)
        val total = if (cursor.moveToFirst()) cursor.getInt(0) else 0
        cursor.close()
        return total
    }

    fun getStatusCounts(): Map<String, Int> {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_STATUS, COUNT(*) FROM $TABLE_CLIENTS GROUP BY $COL_STATUS", null
        )
        val map = mutableMapOf<String, Int>()
        while (cursor.moveToNext()) {
            map[cursor.getString(0)] = cursor.getInt(1)
        }
        cursor.close()
        return map
    }

    fun getTotalClients(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_CLIENTS", null)
        val count = if (cursor.moveToFirst()) cursor.getInt(0) else 0
        cursor.close()
        return count
    }

    private fun cursorToClient(cursor: android.database.Cursor): Client {
        return Client(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
            contactNumber = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT)),
            email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
            status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)),
            appointmentDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_DATE)),
            appointmentTime = cursor.getString(cursor.getColumnIndexOrThrow(COL_APPOINTMENT_TIME)),
            notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES)),
            points = cursor.getInt(cursor.getColumnIndexOrThrow(COL_POINTS)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT)),
            updatedAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_UPDATED_AT))
        )
    }
}
