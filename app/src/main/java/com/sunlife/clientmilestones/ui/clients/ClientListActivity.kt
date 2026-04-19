package com.sunlife.clientmilestones.ui.clients

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.sunlife.clientmilestones.R
import com.sunlife.clientmilestones.adapter.ClientAdapter
import com.sunlife.clientmilestones.database.DatabaseHelper
import com.sunlife.clientmilestones.model.Client
import com.sunlife.clientmilestones.model.ClientStatus
import com.sunlife.clientmilestones.util.CsvExporterNew
import com.sunlife.clientmilestones.ui.PointsCriteriaDialog

class ClientListActivity : AppCompatActivity(), ClientAdapter.ClientActionListener {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: ClientAdapter

    private lateinit var etSearch: EditText
    private lateinit var spinnerStatus: Spinner
    private lateinit var rvClients: RecyclerView
    private lateinit var tvEmptyState: LinearLayout
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var btnExport: View
    private lateinit var tvClientCount: TextView
    private lateinit var btnBack: View
    private lateinit var btnPointsCriteria: ImageButton

    private var currentQuery = ""
    private var currentStatus = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client_list)

        db = DatabaseHelper(this)
        bindViews()
        setupSpinner()
        setupSearch()
        setupRecyclerView()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        loadClients()
    }

    private fun bindViews() {
        etSearch = findViewById(R.id.etSearch)
        spinnerStatus = findViewById(R.id.spinnerStatusFilter)
        rvClients = findViewById(R.id.rvClients)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        fabAdd = findViewById(R.id.fabAddClient)
        btnExport = findViewById(R.id.btnExportCsv)
        tvClientCount = findViewById(R.id.tvClientCount)
        btnBack = findViewById(R.id.btnBack)
        btnPointsCriteria = findViewById(R.id.btnPointsCriteria)
    }

    private fun setupSpinner() {
        val statuses = listOf("All Statuses") + ClientStatus.all()
        val spinnerAdapter = ArrayAdapter(this, R.layout.spinner_item, statuses)
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinnerStatus.adapter = spinnerAdapter
        spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                currentStatus = if (pos == 0) "" else statuses[pos]
                loadClients()
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString() ?: ""
                loadClients()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupRecyclerView() {
        adapter = ClientAdapter(this, mutableListOf(), this)
        rvClients.layoutManager = LinearLayoutManager(this)
        rvClients.adapter = adapter
    }

    private fun setupClickListeners() {
        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEditClientActivity::class.java))
        }
        btnExport.setOnClickListener { exportToCsv() }
        btnBack.setOnClickListener { finish() }
        btnPointsCriteria.setOnClickListener {
            PointsCriteriaDialog.show(this)
        }
    }

    private fun loadClients() {
        val clients = db.getAllClients(currentQuery, currentStatus)
        adapter.updateData(clients)
        tvClientCount.text = "${clients.size} client${if (clients.size != 1) "s" else ""}"
        tvEmptyState.visibility = if (clients.isEmpty()) View.VISIBLE else View.GONE
        rvClients.visibility = if (clients.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun exportToCsv() {
        val clients = db.getAllClients(currentQuery, currentStatus)
        val success = CsvExporterNew.exportClients(this, clients)
        if (success) {
            Toast.makeText(this, "CSV file saved to Downloads folder", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Export failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onClientClick(client: Client) {
        val intent = Intent(this, ClientDetailActivity::class.java)
        intent.putExtra(ClientDetailActivity.EXTRA_CLIENT_ID, client.id)
        startActivity(intent)
    }

    override fun onCopyEmail(client: Client) {
        val clipboard = getSystemService(android.content.ClipboardManager::class.java)
        clipboard.setPrimaryClip(
            android.content.ClipData.newPlainText("Email", client.email)
        )
        Toast.makeText(this, "Email copied!", Toast.LENGTH_SHORT).show()
    }

    override fun onCopyContact(client: Client) {
        val clipboard = getSystemService(android.content.ClipboardManager::class.java)
        clipboard.setPrimaryClip(
            android.content.ClipData.newPlainText("Contact", client.contactNumber)
        )
        Toast.makeText(this, "Contact number copied!", Toast.LENGTH_SHORT).show()
    }
}
