package com.dcl.accessapp.util

import android.content.Context
import android.app.ActivityManager

fun isLockTaskActive(context: Context): Boolean {
    val am = context.getSystemService(ActivityManager::class.java)
    return am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_LOCKED ||
            am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_PINNED
}
