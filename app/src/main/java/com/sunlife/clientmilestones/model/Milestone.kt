package com.sunlife.clientmilestones.model

data class Milestone(
    val id: Int,
    val title: String,
    val description: String,
    val requiredPoints: Int,
    val badgeEmoji: String,
    var isUnlocked: Boolean = false
)

object MilestoneData {
    val milestones = listOf(
        Milestone(1, "First Contact", "Add your first client", 10, "🌟"),
        Milestone(2, "Rising Agent", "Reach 50 points", 50, "🚀"),
        Milestone(3, "Go-Getter", "Reach 100 points", 100, "🏅"),
        Milestone(4, "Momentum Builder", "Reach 200 points", 200, "⚡"),
        Milestone(5, "Silver Advisor", "Reach 350 points", 350, "🥈"),
        Milestone(6, "Gold Advisor", "Reach 500 points", 500, "🥇"),
        Milestone(7, "Diamond Elite", "Reach 750 points", 750, "💎"),
        Milestone(8, "SunLife Champion", "Reach 1000 points", 1000, "🏆"),
        Milestone(9, "Legend Status", "Reach 1500 points", 1500, "👑"),
        Milestone(10, "Unstoppable", "Reach 2000 points", 2000, "🔥")
    )

    fun getUnlockedMilestones(totalPoints: Int): List<Milestone> {
        return milestones.map { it.copy(isUnlocked = totalPoints >= it.requiredPoints) }
    }

    fun getCurrentMilestone(totalPoints: Int): Milestone? {
        return milestones.lastOrNull { totalPoints >= it.requiredPoints }
    }

    fun getNextMilestone(totalPoints: Int): Milestone? {
        return milestones.firstOrNull { totalPoints < it.requiredPoints }
    }
}
