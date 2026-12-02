package com.sahilarious.hoardr.presentation.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.sahilarious.hoardr.presentation.model.HoardrUiItem

fun openHoardLink(context: Context, item: HoardrUiItem) {
    val rawUrl = item.rawUrl?.trim()
    if (rawUrl.isNullOrBlank()) return

    val formattedUrl = if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
        "https://$rawUrl"
    } else {
        rawUrl
    }

    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl))
        val chooser = Intent.createChooser(intent, "Open with")
        context.startActivity(chooser)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
    }
}
