package com.sunlife.clientmilestones.ui

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.ImageView
import androidx.cardview.widget.CardView
import com.sunlife.clientmilestones.R

class PointsCriteriaDialog(context: Context) : Dialog(context, R.style.Theme_SunLifeClientMilestones) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_points_criteria)

        // Set dialog width
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Close button
        findViewById<ImageView>(R.id.btnClose)?.setOnClickListener {
            dismiss()
        }

        // Make dialog dismiss when clicking outside
        setOnDismissListener { }
    }

    companion object {
        fun show(context: Context): PointsCriteriaDialog {
            val dialog = PointsCriteriaDialog(context)
            dialog.show()
            return dialog
        }
    }
}
