package com.sunlife.clientmilestones.util

import android.content.Context
import android.content.SharedPreferences
import com.sunlife.clientmilestones.model.Milestone
import com.sunlife.clientmilestones.model.MilestoneData

object GamificationManager {

    private const val PREFS_NAME = "gamification_prefs"
    private const val KEY_STREAK = "daily_streak"
    private const val KEY_LAST_ACTION_DATE = "last_action_date"
    private const val KEY_TOTAL_ACTIONS = "total_actions"
    private const val KEY_ACHIEVEMENTS = "achievements"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun recordAction(context: Context) {
        val prefs = prefs(context)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        val lastDate = prefs.getString(KEY_LAST_ACTION_DATE, "")
        val streak = prefs.getInt(KEY_STREAK, 0)
        val actions = prefs.getInt(KEY_TOTAL_ACTIONS, 0)

        val yesterday = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .let {
                val cal = java.util.Calendar.getInstance()
                cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
                it.format(cal.time)
            }

        prefs.edit().apply {
            putString(KEY_LAST_ACTION_DATE, today)
            putInt(KEY_TOTAL_ACTIONS, actions + 1)
            putInt(
                KEY_STREAK, when (lastDate) {
                    today -> streak
                    yesterday -> streak + 1
                    else -> 1
                }
            )
            apply()
        }
    }

    fun getStreak(context: Context): Int = prefs(context).getInt(KEY_STREAK, 0)

    fun getTotalActions(context: Context): Int = prefs(context).getInt(KEY_TOTAL_ACTIONS, 0)

    fun checkNewMilestones(
        context: Context,
        oldPoints: Int,
        newPoints: Int
    ): List<Milestone> {
        return MilestoneData.milestones.filter { milestone ->
            oldPoints < milestone.requiredPoints && newPoints >= milestone.requiredPoints
        }
    }

    fun getProgressToNextMilestone(totalPoints: Int): Float {
        val next = MilestoneData.getNextMilestone(totalPoints) ?: return 1f
        val current = MilestoneData.getCurrentMilestone(totalPoints)
        val from = current?.requiredPoints ?: 0
        val to = next.requiredPoints
        return if (to == from) 1f else (totalPoints - from).toFloat() / (to - from).toFloat()
    }

    fun getLevelTitle(totalPoints: Int): String {
        return MilestoneData.getCurrentMilestone(totalPoints)?.title ?: "Rookie Agent"
    }

    fun getLevelBadge(totalPoints: Int): String {
        return MilestoneData.getCurrentMilestone(totalPoints)?.badgeEmoji ?: "🌱"
    }
}
