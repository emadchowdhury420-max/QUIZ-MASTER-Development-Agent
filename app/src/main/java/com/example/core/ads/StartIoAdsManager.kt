package com.example.core.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.core.config.AppConstants
import com.example.domain.model.AdvertisementSettings
import com.startapp.sdk.ads.banner.Banner
import com.startapp.sdk.ads.banner.BannerListener
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.StartAppSDK

object StartIoAdsManager {
    @Volatile
    private var initialized = false

    @Volatile
    private var lastInterstitialShownAtMs = 0L

    fun initialize(context: Context) {
        if (initialized) return
        runCatching {
            StartAppSDK.initParams(context.applicationContext, AppConstants.START_IO_APP_ID)
                .init()
            initialized = true
        }.onFailure { err ->
            Log.w("StartIoAds", "Start.io SDK init skipped/failed: ${err.message}")
        }
    }

    /**
     * Shows an optional interstitial strictly AFTER quiz completion/results.
     * Never called during an active quiz and never grants any XP or cash reward.
     */
    fun maybeShowPostResultInterstitial(
        activity: Activity?,
        settings: AdvertisementSettings,
        isQuizActive: Boolean
    ): Boolean {
        if (activity == null || isQuizActive || !settings.interstitialEnabled) {
            return false
        }
        val now = System.currentTimeMillis()
        val cooldownMs = settings.interstitialCooldownSec.coerceAtLeast(30) * 1000L
        if (now - lastInterstitialShownAtMs < cooldownMs) {
            return false
        }
        return runCatching {
            initialize(activity)
            val ad = StartAppAd(activity)
            val shown = ad.showAd()
            if (shown) {
                lastInterstitialShownAtMs = now
            }
            shown
        }.getOrDefault(false)
    }
}

@Composable
fun StartIoBottomBannerSlot(
    settings: AdvertisementSettings,
    isQuizActive: Boolean,
    modifier: Modifier = Modifier
) {
    // Strictly never show ads during an active quiz
    if (isQuizActive || !settings.bannerEnabled) return

    var dismissedByUser by remember { mutableStateOf(false) }
    if (dismissedByUser) return

    var bannerStatusText by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("startio_banner_container"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.ad_label_sponsored),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = { dismissedByUser = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_banner_ad_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close advertisement banner",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                factory = { ctx ->
                    StartIoAdsManager.initialize(ctx)
                    Banner(
                        ctx,
                        object : BannerListener {
                            override fun onReceiveAd(banner: android.view.View?) {
                                bannerStatusText = null
                            }

                            override fun onFailedToReceiveAd(banner: android.view.View?) {
                                bannerStatusText = "Ad slot ready (Start.io App ${AppConstants.START_IO_APP_ID} — no fill in offline/test network)."
                            }

                            override fun onImpression(banner: android.view.View?) {}
                            override fun onClick(banner: android.view.View?) {}
                        }
                    ).also { banner ->
                        runCatching { banner.loadAd() }
                            .onFailure {
                                bannerStatusText = "Start.io banner unavailable: ${it.localizedMessage}"
                            }
                    }
                }
            )

            val fallback = bannerStatusText
            if (fallback != null) {
                Text(
                    text = fallback,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
