package com.example.data

import android.content.Context
import android.content.SharedPreferences

class DraftManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("dudi_pdf_drafts", Context.MODE_PRIVATE)

    fun saveDraft(toolId: String, data: String) {
        prefs.edit().putString("draft_$toolId", data).apply()
        prefs.edit().putString("last_active_tool", toolId).apply()
    }

    fun getDraft(toolId: String): String? {
        return prefs.getString("draft_$toolId", null)
    }

    fun clearDraft(toolId: String) {
        prefs.edit().remove("draft_$toolId").apply()
        val lastActive = prefs.getString("last_active_tool", null)
        if (lastActive == toolId) {
            prefs.edit().remove("last_active_tool").apply()
        }
    }

    fun getLastActiveTool(): String? {
        return prefs.getString("last_active_tool", null)
    }

    fun clearAllDrafts() {
        prefs.edit().clear().apply()
    }
}
