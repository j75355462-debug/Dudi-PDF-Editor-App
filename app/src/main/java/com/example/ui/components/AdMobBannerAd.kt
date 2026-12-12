package com.example.ui.components

import android.util.Log
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

@Composable
fun AdMobBannerAd(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Safely initialize Mobile Ads SDK
    remember {
        try {
            MobileAds.initialize(context) { status ->
                Log.d("AdMob", "MobileAds SDK initialized successfully.")
            }
        } catch (e: Exception) {
            Log.e("AdMob", "Error initializing MobileAds", e)
        }
        Unit
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .background(Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    try {
                        val adView = AdView(ctx).apply {
                            setAdSize(AdSize.BANNER)
                            // Use test banner ad unit ID as default fallback
                            setAdUnitId(adUnitId.ifBlank { "ca-app-pub-3940256099942544/6300978111" })
                            loadAd(AdRequest.Builder().build())
                        }
                        addView(adView)
                    } catch (e: Exception) {
                        Log.e("AdMob", "Error creating AdView", e)
                    }
                }
            },
            update = { _ -> },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
