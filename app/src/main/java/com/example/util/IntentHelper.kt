package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object IntentHelper {
    fun dialNumber(context: Context, number: String) {
        val clean = number.replace(Regex("[^0-9+]"), "")
        if (clean.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Phone dialer unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(context: Context, email: String, subject: String, body: String = "") {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(email)}")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotBlank()) putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Email app unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun composeSms(context: Context, phone: String, message: String) {
        val cleanPhone = phone.replace(Regex("[^0-9+]"), "")
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$cleanPhone")
            putExtra("sms_body", message)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "SMS app unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWebLink(context: Context, url: String) {
        val safeUrl = if (url.startsWith("https://") || url.startsWith("http://")) url else "https://pgportal.gov.in"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Browser unavailable", Toast.LENGTH_SHORT).show()
        }
    }
}
