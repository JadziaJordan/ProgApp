package com.example.prog7312part2ui

import android.app.Activity
import android.content.Intent
import android.view.View
import androidx.appcompat.app.AppCompatActivity

object NavbarHelper {

    fun setupNavbar(activity: AppCompatActivity, currentPage: NavbarPage) {
        val navbar = activity.findViewById<View>(R.id.navigation_bar) ?: return

        // Notes icon (left)
        navbar.findViewById<View>(R.id.nav_tasks)?.setOnClickListener {
            if (currentPage != NavbarPage.NOTES) {
                navigateToNotes(activity)
            }
        }

        // Calendar icon (center) - Dashboard
        navbar.findViewById<View>(R.id.nav_calendar)?.setOnClickListener {
            if (currentPage != NavbarPage.DASHBOARD) {
                navigateToDashboard(activity)
            }
        }

        // Marketplace icon (right)
        navbar.findViewById<View>(R.id.nav_marketplace)?.setOnClickListener {
            if (currentPage != NavbarPage.MARKETPLACE) {
                navigateToMarketplace(activity)
            }
        }
    }

    private fun navigateToNotes(activity: Activity) {
        val intent = Intent(activity, AddTaskActivity::class.java)
        activity.startActivity(intent)
        activity.finish()
    }

    private fun navigateToDashboard(activity: Activity) {
        val intent = Intent(activity, DashboardActivity::class.java)
        activity.startActivity(intent)
        activity.finish()
    }

    private fun navigateToMarketplace(activity: Activity) {
        val intent = Intent(activity, MarketPlaceActivity::class.java)
        activity.startActivity(intent)
        activity.finish()
    }
}

enum class NavbarPage {
    NOTES,
    DASHBOARD,
    MARKETPLACE
}