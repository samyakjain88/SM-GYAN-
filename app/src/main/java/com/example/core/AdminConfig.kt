package com.example.core

/**
 * Single source of truth for in-app Admin Panel access allowlist.
 *
 * NOTE: Client-side gating controls UI visibility only. For multi-user production
 * publishing of shared announcements/content across all users' devices, also
 * configure Firebase Auth custom claims or an admin UID allowlist in firestore.rules.
 */
object AdminConfig {
    private val allowedAdminEmails = setOf(
        "neetojain1632@gmail.com"
    )

    fun isAdminEmail(email: String?): Boolean {
        val clean = email?.trim()?.lowercase().orEmpty()
        return clean.isNotEmpty() && clean in allowedAdminEmails
    }
}
