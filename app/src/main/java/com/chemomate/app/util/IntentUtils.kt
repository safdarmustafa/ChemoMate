package com.chemomate.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object IntentUtils {

    fun callEmergency(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
        context.startActivity(intent)
    }

    fun openHospitalFinder(context: Context) {
        val mapsIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("geo:0,0?q=cancer hospital near me")
        )
        mapsIntent.setPackage("com.google.android.apps.maps")
        if (mapsIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(mapsIntent)
        } else {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/cancer+hospital+near+me")
            )
            context.startActivity(browserIntent)
        }
    }
}
