package com.sunlife.clientmilestones.ui.clients

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.sunlife.clientmilestones.R
import com.sunlife.clientmilestones.database.DatabaseHelper
import com.sunlife.clientmilestones.model.Client
import com.sunlife.clientmilestones.model.ClientStatus
import com.sunlife.clientmilestones.util.GamificationManager
import java.util.*

class AddEditClientActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CLIENT_ID = "client_id"
    }

    private lateinit var db: DatabaseHelper

    private lateinit var etName: EditText
    private lateinit var etContact: EditText
    private lateinit var etEmail: EditText
    private lateinit var spinnerStatus: Spinner
    private lateinit var tvAppointmentDate: TextView
    private lateinit var tvAppointmentTime: TextView
    private lateinit var etNotes: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: View
    private lateinit var tvTitle: TextView
    private lateinit var btnPickDate: View
    private lateinit var btnPickTime: View

    private var clientId: Long = -1
    private var existingClient: Client? = null
    private var selectedDate = ""
    private var selectedTime = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_client)

        db = DatabaseHelper(this)
        clientId = intent.getLongExtra(EXTRA_CLIENT_ID, -1)

        bindViews()
        setupSpinner()
        setupDateTimePickers()

        if (clientId != -1L) {
            existingClient = db.getClientById(clientId)
            populateFields()
            tvTitle.text = "Edit Client"
        } else {
            tvTitle.text = "Add New Client"
        }

        btnSave.setOnClickListener { saveClient() }
        btnCancel.setOnClickListener { finish() }
    }

    private fun bindViews() {
        etName = findViewById(R.id.etName)
        etContact = findViewById(R.id.etContact)
        etEmail = findViewById(R.id.etEmail)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        tvAppointmentDate = findViewById(R.id.tvAppointmentDate)
        tvAppointmentTime = findViewById(R.id.tvAppointmentTime)
        etNotes = findViewById(R.id.etNotes)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        tvTitle = findViewById(R.id.tvFormTitle)
        btnPickDate = findViewById(R.id.btnPickDate)
        btnPickTime = findViewById(R.id.btnPickTime)
    }

    private fun setupSpinner() {
        val statuses = ClientStatus.all()
        val adapter = ArrayAdapter(this, R.layout.spinner_item, statuses)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinnerStatus.adapter = adapter
    }

    private fun setupDateTimePickers() {
        btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day)
                    tvAppointmentDate.text = selectedDate
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnPickTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    val amPm = if (hour < 12) "AM" else "PM"
                    val displayHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
                    selectedTime = String.format("%02d:%02d %s", displayHour, minute, amPm)
                    tvAppointmentTime.text = selectedTime
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            ).show()
        }
    }

    private fun populateFields() {
        existingClient?.let { c ->
            etName.setText(c.name)
            etContact.setText(c.contactNumber)
            etEmail.setText(c.email)
            val statuses = ClientStatus.all()
            spinnerStatus.setSelection(statuses.indexOf(c.status).coerceAtLeast(0))
            selectedDate = c.appointmentDate
            selectedTime = c.appointmentTime
            tvAppointmentDate.text = if (selectedDate.isEmpty()) "Not set" else selectedDate
            tvAppointmentTime.text = if (selectedTime.isEmpty()) "Not set" else selectedTime
            etNotes.setText(c.notes)
        }
    }

    private fun saveClient() {
        val name = etName.text.toString().trim()
        val contact = etContact.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (name.isEmpty()) { etName.error = "Name is required"; return }
        if (contact.isEmpty()) { etContact.error = "Contact number is required"; return }
        if (email.isEmpty()) { etEmail.error = "Email is required"; return }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"
            return
        }

        val status = ClientStatus.all()[spinnerStatus.selectedItemPosition]
        val oldPoints = db.getTotalPoints()

        val client = Client(
            id = if (clientId == -1L) 0 else clientId,
            name = name,
            contactNumber = contact,
            email = email,
            status = status,
            appointmentDate = selectedDate,
            appointmentTime = selectedTime,
            notes = etNotes.text.toString().trim()
        )

        if (clientId == -1L) {
            db.insertClient(client)
        } else {
            db.updateClient(client)
        }

        GamificationManager.recordAction(this)
        val newPoints = db.getTotalPoints()
        val newMilestones = GamificationManager.checkNewMilestones(this, oldPoints, newPoints)

        if (newMilestones.isNotEmpty()) {
            showMilestoneDialog(newMilestones.last())
        } else {
            finish()
        }
    }

    private fun showMilestoneDialog(milestone: com.sunlife.clientmilestones.model.Milestone) {
        android.app.AlertDialog.Builder(this, R.style.MilestoneDialog)
            .setTitle("${milestone.badgeEmoji} Milestone Unlocked!")
            .setMessage(
                "You've reached:\n\n${milestone.badgeEmoji} ${milestone.title}\n\n" +
                        "${milestone.description}\n\n+${ClientStatus.pointsFor(
                            (spinnerStatus.selectedItem as? String) ?: ""
                        )} points earned!"
            )
            .setPositiveButton("Awesome! 🎉") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }
}
