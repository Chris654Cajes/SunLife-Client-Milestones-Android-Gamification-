package com.sunlife.clientmilestones.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.sunlife.clientmilestones.R
import com.sunlife.clientmilestones.database.DatabaseHelper
import com.sunlife.clientmilestones.model.ClientStatus
import com.sunlife.clientmilestones.model.MilestoneData
import com.sunlife.clientmilestones.ui.clients.AddEditClientActivity
import com.sunlife.clientmilestones.ui.clients.ClientListActivity
import com.sunlife.clientmilestones.ui.PointsCriteriaDialog
import com.sunlife.clientmilestones.util.GamificationManager

class DashboardActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    private lateinit var tvAgentBadge: TextView
    private lateinit var tvAgentLevel: TextView
    private lateinit var tvTotalPoints: TextView
    private lateinit var tvStreak: TextView
    private lateinit var progressMilestone: ProgressBar
    private lateinit var tvProgressLabel: TextView
    private lateinit var tvNextMilestone: TextView

    private lateinit var tvStatNewly: TextView
    private lateinit var tvStatPending: TextView
    private lateinit var tvStatClosed: TextView
    private lateinit var tvStatPresented: TextView
    private lateinit var tvStatRejected: TextView
    private lateinit var tvTotalClients: TextView

    private lateinit var milestoneContainer: LinearLayout
    private lateinit var fabAddClient: FloatingActionButton
    private lateinit var btnViewClients: CardView
    private lateinit var btnPointsCriteria: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        db = DatabaseHelper(this)

        bindViews()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }

    private fun bindViews() {
        tvAgentBadge = findViewById(R.id.tvAgentBadge)
        tvAgentLevel = findViewById(R.id.tvAgentLevel)
        tvTotalPoints = findViewById(R.id.tvTotalPoints)
        tvStreak = findViewById(R.id.tvStreak)
        progressMilestone = findViewById(R.id.progressMilestone)
        tvProgressLabel = findViewById(R.id.tvProgressLabel)
        tvNextMilestone = findViewById(R.id.tvNextMilestone)

        tvStatNewly = findViewById(R.id.tvStatNewly)
        tvStatPending = findViewById(R.id.tvStatPending)
        tvStatClosed = findViewById(R.id.tvStatClosed)
        tvStatPresented = findViewById(R.id.tvStatPresented)
        tvStatRejected = findViewById(R.id.tvStatRejected)
        tvTotalClients = findViewById(R.id.tvTotalClients)

        milestoneContainer = findViewById(R.id.milestoneContainer)
        fabAddClient = findViewById(R.id.fabAddClient)
        btnViewClients = findViewById(R.id.btnViewAllClients)
        btnPointsCriteria = findViewById(R.id.btnPointsCriteria)
    }

    private fun setupClickListeners() {
        fabAddClient.setOnClickListener {
            startActivity(Intent(this, AddEditClientActivity::class.java))
        }
        btnViewClients.setOnClickListener {
            startActivity(Intent(this, ClientListActivity::class.java))
        }
        
        btnPointsCriteria.setOnClickListener {
            PointsCriteriaDialog.show(this)
        }
    }

    private fun refreshDashboard() {
        val totalPoints = db.getTotalPoints()
        val statusCounts = db.getStatusCounts()
        val totalClients = db.getTotalClients()
        val streak = GamificationManager.getStreak(this)

        // Agent level
        tvAgentBadge.text = GamificationManager.getLevelBadge(totalPoints)
        tvAgentLevel.text = GamificationManager.getLevelTitle(totalPoints)
        tvTotalPoints.text = "$totalPoints pts"
        tvStreak.text = "🔥 $streak day streak"

        // Milestone progress
        val progress = GamificationManager.getProgressToNextMilestone(totalPoints)
        progressMilestone.progress = (progress * 100).toInt()
        val nextMilestone = MilestoneData.getNextMilestone(totalPoints)
        if (nextMilestone != null) {
            tvProgressLabel.text =
                "${(progress * 100).toInt()}% to ${nextMilestone.badgeEmoji} ${nextMilestone.title}"
            tvNextMilestone.text =
                "Need ${nextMilestone.requiredPoints - totalPoints} more points"
        } else {
            tvProgressLabel.text = "🏆 Max Level Achieved!"
            tvNextMilestone.text = "You're a SunLife Legend!"
        }

        // Status stats
        tvStatNewly.text = (statusCounts[ClientStatus.NEWLY_ADDED] ?: 0).toString()
        tvStatPending.text = (statusCounts[ClientStatus.PENDING] ?: 0).toString()
        tvStatClosed.text = (statusCounts[ClientStatus.CLOSED] ?: 0).toString()
        tvStatPresented.text = (statusCounts[ClientStatus.PRESENTED] ?: 0).toString()
        tvStatRejected.text = (statusCounts[ClientStatus.REJECTED] ?: 0).toString()
        tvTotalClients.text = totalClients.toString()

        // Milestones grid
        renderMilestones(totalPoints)
    }

    private fun renderMilestones(totalPoints: Int) {
        milestoneContainer.removeAllViews()
        val allMilestones = MilestoneData.getUnlockedMilestones(totalPoints)
        allMilestones.forEach { milestone ->
            val view = layoutInflater.inflate(R.layout.item_milestone, milestoneContainer, false)
            view.findViewById<TextView>(R.id.tvMilestoneBadge).text = milestone.badgeEmoji
            view.findViewById<TextView>(R.id.tvMilestoneTitle).text = milestone.title
            view.findViewById<TextView>(R.id.tvMilestonePoints).text =
                "${milestone.requiredPoints} pts required"
            view.findViewById<TextView>(R.id.tvMilestoneLock).text =
                if (milestone.isUnlocked) "✅" else "🔒"
            view.alpha = if (milestone.isUnlocked) 1f else 0.40f
            milestoneContainer.addView(view)
        }
    }
}
