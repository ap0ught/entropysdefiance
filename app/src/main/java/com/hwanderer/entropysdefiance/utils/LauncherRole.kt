// Copyright (c) 2024 Jonas Freiburghaus
// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
// SPDX-License-Identifier: MPL-2.0

package com.hwanderer.entropysdefiance.utils

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi

/**
 * True if this app is currently the system's default home (launcher). Resolving the
 * CATEGORY_HOME intent is the most reliable check across OEMs.
 */
fun isAppDefaultLauncher(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = context.packageManager.resolveActivity(
        intent,
        PackageManager.MATCH_DEFAULT_ONLY
    )
    val isDefault = resolved?.activityInfo?.packageName == context.packageName
    Log.d("LauncherRole", "isAppDefaultLauncher check: resolvedPackage=${resolved?.activityInfo?.packageName}, appPackage=${context.packageName}, isDefault=$isDefault")
    return isDefault
}

/**
 * Intent that lets the user make this app the default launcher. Prefers the in-context
 * ROLE_HOME system dialog (Android 10+), falling back to the Home-app settings screen for
 * OEMs/situations where the role isn't available or is already held.
 */
fun buildDefaultLauncherIntent(context: Context): Intent {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleIntent = RoleManagerApi29.buildRoleIntent(context)
        if (roleIntent != null && roleIntent.resolveActivity(context.packageManager) != null) {
            Log.d("LauncherRole", "Using RoleManager ROLE_HOME intent")
            return roleIntent
        }
    }

    // 1. Try ACTION_HOME_SETTINGS
    val homeSettingsIntent = Intent(Settings.ACTION_HOME_SETTINGS)
    if (homeSettingsIntent.resolveActivity(context.packageManager) != null) {
        Log.d("LauncherRole", "Using ACTION_HOME_SETTINGS intent")
        Toast.makeText(context, "Select 'Home app' and choose Entropy's Defiance", Toast.LENGTH_LONG).show()
        return homeSettingsIntent
    }

    // 2. Try ACTION_MANAGE_DEFAULT_APPS_SETTINGS
    val defaultAppsIntent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
    if (defaultAppsIntent.resolveActivity(context.packageManager) != null) {
        Log.d("LauncherRole", "Using ACTION_MANAGE_DEFAULT_APPS_SETTINGS intent")
        Toast.makeText(context, "Select 'Home app' and choose Entropy's Defiance", Toast.LENGTH_LONG).show()
        return defaultAppsIntent
    }

    // 3. Fallback to CATEGORY_HOME intent
    Log.d("LauncherRole", "Falling back to CATEGORY_HOME intent")
    Toast.makeText(context, "Select 'Home app' and choose Entropy's Defiance", Toast.LENGTH_LONG).show()
    return Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
private object RoleManagerApi29 {
    fun buildRoleIntent(context: Context): Intent? {
        return try {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("LauncherRole", "Error creating RoleManager intent: ${e.message}", e)
            null
        }
    }
}
