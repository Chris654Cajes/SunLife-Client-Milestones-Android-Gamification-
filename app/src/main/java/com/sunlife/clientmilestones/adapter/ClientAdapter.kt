package com.sunlife.clientmilestones.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.sunlife.clientmilestones.R
import com.sunlife.clientmilestones.model.Client
import com.sunlife.clientmilestones.model.ClientStatus

class ClientAdapter(
    private val context: Context,
    private val clients: MutableList<Client>,
    private val listener: ClientActionListener
) : RecyclerView.Adapter<ClientAdapter.ClientViewHolder>() {

    interface ClientActionListener {
        fun onClientClick(client: Client)
        fun onCopyEmail(client: Client)
        fun onCopyContact(client: Client)
    }

    inner class ClientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvClientName)
        val tvContact: TextView = itemView.findViewById(R.id.tvClientContact)
        val tvEmail: TextView = itemView.findViewById(R.id.tvClientEmail)
        val tvStatus: TextView = itemView.findViewById(R.id.tvClientStatus)
        val tvPoints: TextView = itemView.findViewById(R.id.tvClientPoints)
        val tvAppointment: TextView = itemView.findViewById(R.id.tvClientAppointment)
        val btnCopyEmail: ImageButton = itemView.findViewById(R.id.btnCopyEmail)
        val btnCopyContact: ImageButton = itemView.findViewById(R.id.btnCopyContact)
        val tvStatusIndicator: TextView = itemView.findViewById(R.id.tvStatusIndicator)
        val cardView: CardView = itemView.findViewById(R.id.cardClient)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_client, parent, false)
        return ClientViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClientViewHolder, position: Int) {
        val client = clients[position]

        holder.tvName.text = client.name
        holder.tvContact.text = client.contactNumber
        holder.tvEmail.text = client.email
        holder.tvStatus.text = client.status
        holder.tvPoints.text = "⭐ ${client.points} pts"

        holder.tvStatusIndicator.text = statusEmoji(client.status)

        holder.tvAppointment.text = if (client.appointmentDate.isEmpty()) "No appt."
        else "${client.appointmentDate} ${client.appointmentTime}"

        val statusColor = when (client.status) {
            ClientStatus.NEWLY_ADDED -> context.getColor(R.color.status_new)
            ClientStatus.PENDING -> context.getColor(R.color.status_pending)
            ClientStatus.CLOSED -> context.getColor(R.color.status_closed)
            ClientStatus.PRESENTED -> context.getColor(R.color.status_presented)
            ClientStatus.REJECTED -> context.getColor(R.color.status_rejected)
            else -> context.getColor(R.color.primary)
        }
        holder.tvStatus.setTextColor(statusColor)

        holder.cardView.setOnClickListener { listener.onClientClick(client) }
        holder.btnCopyEmail.setOnClickListener { listener.onCopyEmail(client) }
        holder.btnCopyContact.setOnClickListener { listener.onCopyContact(client) }
    }

    override fun getItemCount(): Int = clients.size

    fun updateData(newClients: List<Client>) {
        clients.clear()
        clients.addAll(newClients)
        notifyDataSetChanged()
    }

    private fun statusEmoji(status: String) = when (status) {
        ClientStatus.NEWLY_ADDED -> "🆕"
        ClientStatus.PENDING -> "⏳"
        ClientStatus.CLOSED -> "✅"
        ClientStatus.PRESENTED -> "📊"
        ClientStatus.REJECTED -> "❌"
        else -> "❓"
    }
}
