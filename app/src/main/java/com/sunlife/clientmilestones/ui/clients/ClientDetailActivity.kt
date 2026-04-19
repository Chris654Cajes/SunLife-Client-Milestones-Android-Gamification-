package com.sunlife.clientmilestones.ui.clients

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.sunlife.clientmilestones.R
import com.sunlife.clientmilestones.database.DatabaseHelper
import com.sunlife.clientmilestones.model.Client
import com.sunlife.clientmilestones.model.ClientStatus

class ClientDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CLIENT_ID = "client_id"
    }

    private lateinit var db: DatabaseHelper
    private var clientId: Long = -1
    private var client: Client? = null

    private lateinit var tvName: TextView
    private lateinit var tvContact: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvAppointment: TextView
    private lateinit var tvNotes: TextView
    private lateinit var tvPoints: TextView
    private lateinit var tvCreatedAt: TextView
    private lateinit var btnEdit: Button
    private lateinit var btnReject: Button
    private lateinit var btnDelete: Button
    private lateinit var btnCopyEmail: ImageButton
    private lateinit var btnCopyContact: ImageButton
    private lateinit var btnBack: ImageButton
    private lateinit var tvStatusBadge: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client_detail)

        db = DatabaseHelper(this)
        clientId = intent.getLongExtra(EXTRA_CLIENT_ID, -1)

        bindViews()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadClient()
    }

    private fun bindViews() {
        tvName = findViewById(R.id.tvDetailName)
        tvContact = findViewById(R.id.tvDetailContact)
        tvEmail = findViewById(R.id.tvDetailEmail)
        tvStatus = findViewById(R.id.tvDetailStatus)
        tvAppointment = findViewById(R.id.tvDetailAppointment)
        tvNotes = findViewById(R.id.tvDetailNotes)
        tvPoints = findViewById(R.id.tvDetailPoints)
        tvCreatedAt = findViewById(R.id.tvDetailCreatedAt)
        btnEdit = findViewById(R.id.btnDetailEdit)
        btnReject = findViewById(R.id.btnDetailReject)
        btnDelete = findViewById(R.id.btnDetailDelete)
        btnCopyEmail = findViewById(R.id.btnDetailCopyEmail)
        btnCopyContact = findViewById(R.id.btnDetailCopyContact)
        btnBack = findViewById(R.id.btnDetailBack)
        tvStatusBadge = findViewById(R.id.tvDetailStatusBadge)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnEdit.setOnClickListener {
            val intent = Intent(this, AddEditClientActivity::class.java)
            intent.putExtra(AddEditClientActivity.EXTRA_CLIENT_ID, clientId)
            startActivity(intent)
        }

        btnReject.setOnClickListener {
            client?.let { c ->
                if (c.status == ClientStatus.REJECTED) {
                    Toast.makeText(this, "Client is already rejected", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                AlertDialog.Builder(this)
                    .setTitle("Reject Client")
                    .setMessage("Are you sure you want to reject ${c.name}? This will award 150 points and cannot be undone.")
                    .setPositiveButton("Reject") { _, _ ->
                        val updatedClient = c.copy(status = ClientStatus.REJECTED)
                        db.updateClient(updatedClient)
                        
                        // Record gamification action
                        com.sunlife.clientmilestones.util.GamificationManager.recordAction(this)
                        
                        Toast.makeText(this, "Client rejected! +150 points earned!", Toast.LENGTH_LONG).show()
                        loadClient()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Client")
                .setMessage("Are you sure you want to delete ${client?.name}? This cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    db.deleteClient(clientId)
                    Toast.makeText(this, "Client deleted", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        btnCopyEmail.setOnClickListener {
            client?.email?.let { email ->
                copyToClipboard("Email", email)
                Toast.makeText(this, "Email copied!", Toast.LENGTH_SHORT).show()
            }
        }

        btnCopyContact.setOnClickListener {
            client?.contactNumber?.let { contact ->
                copyToClipboard("Contact", contact)
                Toast.makeText(this, "Contact copied!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadClient() {
        client = db.getClientById(clientId) ?: run { finish(); return }
        val c = client!!

        tvName.text = c.name
        tvContact.text = c.contactNumber
        tvEmail.text = c.email
        tvStatus.text = c.status
        tvStatusBadge.text = statusEmoji(c.status)
        tvAppointment.text = if (c.appointmentDate.isEmpty()) "No appointment set"
        else "${c.appointmentDate}  ${c.appointmentTime}"
        tvNotes.text = if (c.notes.isEmpty()) "No notes" else c.notes
        tvPoints.text = "${c.points} pts"
        tvCreatedAt.text = "Added: ${c.createdAt}"

        // Status color
        val statusColor = when (c.status) {
            ClientStatus.NEWLY_ADDED -> getColor(R.color.status_new)
            ClientStatus.PENDING -> getColor(R.color.status_pending)
            ClientStatus.CLOSED -> getColor(R.color.status_closed)
            ClientStatus.PRESENTED -> getColor(R.color.status_presented)
            ClientStatus.REJECTED -> getColor(R.color.status_rejected)
            else -> getColor(R.color.primary)
        }
        tvStatus.setTextColor(statusColor)
        
        // Hide Reject button if already rejected
        btnReject.visibility = if (c.status == ClientStatus.REJECTED) View.GONE else View.VISIBLE
    }

    private fun statusEmoji(status: String) = when (status) {
        ClientStatus.NEWLY_ADDED -> "🆕"
        ClientStatus.PENDING -> "⏳"
        ClientStatus.CLOSED -> "✅"
        ClientStatus.PRESENTED -> "📊"
        ClientStatus.REJECTED -> "❌"
        else -> "❓"
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
