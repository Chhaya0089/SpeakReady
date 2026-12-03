package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.utilities.DateUtils
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Centralized Google Mobile Ads Next-Gen SDK & UMP Consent manager.
 * Enforces strict non-intrusive ad rules:
 * - No ads on onboarding.
 * - Never interrupts speaking, recording, or TTS playback.
 * - Conservative interstitial caps: max 1 after 3 completed lessons, >= 15 min cooldown, <= 3/day.
 * - Rewarded ads are strictly optional and user-initiated.
 */
object AdManager {
    private const val TAG = "SpeakReadyAdManager"

    private const val LESSONS_PER_INTERSTITIAL = 3
    private const val INTERSTITIAL_COOLDOWN_MS = 15L * 60L * 1000L
    private const val MAX_INTERSTITIALS_PER_DAY = 3

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var sdkInitialized = false
    private var completedLessonsSinceLastAd = 0
    private var lastInterstitialShownAt = 0L
    private var interstitialsShownToday = 0
    private var interstitialDayKey = ""

    private var preloadedInterstitial: InterstitialAd? = null
    private var preloadedRewarded: RewardedAd? = null

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isSpeechOrAudioActive = MutableStateFlow(false)

    fun setSpeechOrAudioActive(active: Boolean) {
        _isSpeechOrAudioActive.value = active
    }

    fun requestConsentAndInitialize(activity: Activity) {
        try {
            val consentInfo: ConsentInformation = UserMessagingPlatform.getConsentInformation(activity)
            val params = ConsentRequestParameters.Builder().build()

            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "UMP form error: ${formError.message}")
                        }
                        if (consentInfo.canRequestAds()) {
                            _canRequestAds.value = true
                            initializeMobileAds(activity.applicationContext)
                        }
                    }
                },
                { requestError ->
                    Log.w(TAG, "UMP consent update unavailable: ${requestError.message}")
                    if (consentInfo.canRequestAds()) {
                        _canRequestAds.value = true
                        initializeMobileAds(activity.applicationContext)
                    }
                }
            )

            if (consentInfo.canRequestAds()) {
                _canRequestAds.value = true
                initializeMobileAds(activity.applicationContext)
            }
        } catch (e: Exception) {
            Log.w(TAG, "UMP setup skipped safely: ${e.message}")
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onDismissed: () -> Unit) {
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ ->
                val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
                _canRequestAds.value = consentInfo.canRequestAds()
                onDismissed()
            }
        } catch (_: Exception) {
            onDismissed()
        }
    }

    private fun initializeMobileAds(appContext: Context) {
        if (sdkInitialized) return
        sdkInitialized = true
        scope.launch {
            try {
                val config = InitializationConfig.Builder(BuildConfig.ADMOB_APP_ID).build()
                MobileAds.initialize(appContext, config) {
                    Log.d(TAG, "GMA Next-Gen SDK initialized")
                    preloadInterstitial()
                    preloadRewarded()
                }
            } catch (e: Exception) {
                Log.w(TAG, "MobileAds init skipped safely: ${e.message}")
            }
        }
    }

    fun preloadInterstitial() {
        if (!_canRequestAds.value || preloadedInterstitial != null) return
        try {
            val request = AdRequest.Builder(BuildConfig.ADMOB_INTERSTITIAL_ID).build()
            InterstitialAd.load(request, object : AdLoadCallback<InterstitialAd> {
                override fun onAdLoaded(ad: InterstitialAd) {
                    preloadedInterstitial = ad
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    preloadedInterstitial = null
                    Log.d(TAG, "Interstitial unavailable: ${adError.message}")
                }
            })
        } catch (_: Exception) {
        }
    }

    fun preloadRewarded() {
        if (!_canRequestAds.value || preloadedRewarded != null) return
        try {
            val request = AdRequest.Builder(BuildConfig.ADMOB_REWARDED_ID).build()
            RewardedAd.load(request, object : AdLoadCallback<RewardedAd> {
                override fun onAdLoaded(ad: RewardedAd) {
                    preloadedRewarded = ad
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    preloadedRewarded = null
                    Log.d(TAG, "Rewarded ad unavailable: ${adError.message}")
                }
            })
        } catch (_: Exception) {
        }
    }

    fun onLessonCompletedNaturalTransition(activity: Activity?) {
        completedLessonsSinceLastAd += 1
        if (activity == null) return
        if (!_canRequestAds.value || _isSpeechOrAudioActive.value) return

        val today = DateUtils.todayKey()
        if (interstitialDayKey != today) {
            interstitialDayKey = today
            interstitialsShownToday = 0
        }

        val now = System.currentTimeMillis()
        val cooldownPassed = (now - lastInterstitialShownAt) >= INTERSTITIAL_COOLDOWN_MS
        val underDailyCap = interstitialsShownToday < MAX_INTERSTITIALS_PER_DAY
        val hitLessonThreshold = completedLessonsSinceLastAd >= LESSONS_PER_INTERSTITIAL

        if (hitLessonThreshold && cooldownPassed && underDailyCap) {
            val ad = preloadedInterstitial
            if (ad != null) {
                try {
                    ad.show(activity)
                    preloadedInterstitial = null
                    completedLessonsSinceLastAd = 0
                    lastInterstitialShownAt = now
                    interstitialsShownToday += 1
                    preloadInterstitial()
                } catch (e: Exception) {
                    Log.w(TAG, "Interstitial show failed safely: ${e.message}")
                }
            } else {
                preloadInterstitial()
            }
        }
    }

    fun showOptionalRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        if (activity == null || _isSpeechOrAudioActive.value) {
            onUnavailable("Finish audio playback first or try again shortly.")
            return
        }
        val ad = preloadedRewarded
        if (ad != null) {
            try {
                ad.show(activity) { _ ->
                    onRewardEarned()
                }
                preloadedRewarded = null
                preloadRewarded()
            } catch (e: Exception) {
                onUnavailable("Rewarded ad could not open right now. Core practice remains free!")
            }
        } else {
            preloadRewarded()
            onUnavailable("Optional ad is still loading or offline. You can continue using free practice!")
        }
    }
}

@Composable
fun SpeakReadyBannerAd(
    modifier: Modifier = Modifier,
    adEnabled: Boolean = true
) {
    if (!adEnabled) return
    val context = LocalContext.current
    var adLoaded by remember { mutableStateOf(false) }
    var adFailed by remember { mutableStateOf(false) }

    if (adFailed) return

    val adView = remember(context) {
        AdView(context)
    }

    DisposableEffect(adView) {
        try {
            val adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, 320)
            val request = BannerAdRequest.Builder(BuildConfig.ADMOB_BANNER_ID, adSize).build()
            adView.loadAd(request, object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {
                    adLoaded = true
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    adFailed = true
                }
            })
        } catch (_: Exception) {
            adFailed = true
        }
        onDispose {
            runCatching { adView.destroy() }
        }
    }

    if (adLoaded) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Advertisement",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AndroidView(
                factory = { adView },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SpeakReadyNativeAdCard(
    modifier: Modifier = Modifier
) {
    var loadedNativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(Unit) {
        try {
            val request = NativeAdRequest.Builder(
                BuildConfig.ADMOB_NATIVE_ID,
                listOf(NativeAd.NativeAdType.NATIVE)
            ).build()
            NativeAdLoader.load(request, object : NativeAdLoaderCallback {
                override fun onNativeAdLoaded(nativeAd: NativeAd) {
                    loadedNativeAd = nativeAd
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    loadedNativeAd = null
                }
            })
        } catch (_: Exception) {
        }
        onDispose {
            runCatching { loadedNativeAd?.destroy() }
        }
    }

    val nativeAd = loadedNativeAd ?: return
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = "Ad • Sponsored",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                Text(
                    text = nativeAd.headline ?: "Sponsored Recommendation",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            nativeAd.body?.let { body ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            nativeAd.callToAction?.let { cta ->
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { /* Native click handled via SDK container when bound */ },
                    colors = ButtonDefaults.outlinedButtonColors()
                ) {
                    Text(cta)
                }
            }
        }
    }
}
