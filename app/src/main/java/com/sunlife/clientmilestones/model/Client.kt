package com.sunlife.clientmilestones.model

data class Client(
    val id: Long = 0,
    val name: String,
    val contactNumber: String,
    val email: String,
    val status: String = ClientStatus.NEWLY_ADDED,
    val appointmentDate: String = "",
    val appointmentTime: String = "",
    val notes: String = "",
    val points: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

object ClientStatus {
    const val NEWLY_ADDED = "Newly Added"
    const val PENDING = "Pending"
    const val CLOSED = "Closed"
    const val PRESENTED = "Presented"
    const val REJECTED = "Rejected"

    fun all() = listOf(NEWLY_ADDED, PENDING, CLOSED, PRESENTED, REJECTED)

    fun pointsFor(status: String): Int = when (status) {
        NEWLY_ADDED -> 10
        PENDING -> 25
        PRESENTED -> 50
        CLOSED -> 100
        REJECTED -> 150  // Bonus points for handling rejection!
        else -> 0
    }

    fun colorRes(status: String): Int = when (status) {
        NEWLY_ADDED -> android.R.color.holo_blue_light
        PENDING -> android.R.color.holo_orange_light
        CLOSED -> android.R.color.holo_green_light
        PRESENTED -> android.R.color.holo_purple
        REJECTED -> android.R.color.holo_red_light
        else -> android.R.color.darker_gray
    }
}
