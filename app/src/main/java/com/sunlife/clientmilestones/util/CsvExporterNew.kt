package com.sunlife.clientmilestones.util

import android.content.Context
import android.os.Build
import android.os.Environment
import android.widget.Toast
import com.sunlife.clientmilestones.model.Client
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object CsvExporterNew {

    fun exportClients(context: Context, clients: List<Client>): Boolean {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "sunlife_clients_$timestamp.csv"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)
            
            FileWriter(file).use { writer ->
                // Header
                writer.append("ID,Name,Contact Number,Email,Status,Appointment Date,Appointment Time,Notes,Points,Created At,Updated At\n")
                // Rows
                clients.forEach { client ->
                    writer.append("${client.id},")
                    writer.append("\"${client.name.replace("\"", "\"\"")}\",")
                    writer.append("\"${client.contactNumber}\",")
                    writer.append("\"${client.email}\",")
                    writer.append("\"${client.status}\",")
                    writer.append("\"${client.appointmentDate}\",")
                    writer.append("\"${client.appointmentTime}\",")
                    writer.append("\"${client.notes.replace("\"", "\"\"")}\",")
                    writer.append("${client.points},")
                    writer.append("\"${client.createdAt}\",")
                    writer.append("\"${client.updatedAt}\"\n")
                }
            }
            
            // Show success message
            Toast.makeText(context, "CSV file saved to Downloads folder: $fileName", Toast.LENGTH_LONG).show()
            
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
