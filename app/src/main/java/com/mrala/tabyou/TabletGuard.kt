package com.mrala.tabyou

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * Enforces tablet-only screen dimensions (smallestScreenWidthDp >= 600).
 */
object TabletGuard {
    const val MIN_TABLET_SMALLEST_WIDTH_DP = 600

    fun isTabletScreen(smallestScreenWidthDp: Int): Boolean {
        return smallestScreenWidthDp >= MIN_TABLET_SMALLEST_WIDTH_DP
    }
}

/**
 * Helpers for checking and requesting Android's [RoleManager.ROLE_BROWSER] default browser role,
 * with a fallback to system Default Apps settings for OEM ROMs (e.g. HarmonyOS / EMUI).
 */
object DefaultBrowserHelper {
    fun isDefaultBrowser(context: Context): Boolean {
        val roleManager = context.getSystemService(RoleManager::class.java) ?: return false
        return roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)
    }

    fun createRequestRoleIntent(context: Context): Intent {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null &&
            roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)
        ) {
            return roleManager.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
        }
        return Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
    }
}
