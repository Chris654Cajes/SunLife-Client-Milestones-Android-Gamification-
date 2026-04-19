package com.sunlife.clientmilestones.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import com.sunlife.clientmilestones.model.Client
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object CsvExporter {

    fun exportClients(context: Context, clients: List<Client>): Uri? {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "sunlife_clients_$timestamp.csv"

            val file = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            } else {
                File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                    fileName
                ).also { it.parentFile?.mkdirs() }
            }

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

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareOrSaveCsv(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "SunLife Client Milestones Export")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export CSV via..."))
    }
}
