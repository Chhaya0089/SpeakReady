package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.models.UiExperienceMode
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
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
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
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Centralized Google Mobile Ads Next-Gen SDK & UMP Consent manager.
 * Enforces strict non-intrusive ad rules:
 * - Never shows ads on onboarding, active speaking/recording/AI chat/boss screens, or during Minimal Mode.
 * - Focus Mode hides feed banners to keep the screen distraction-free.
 * - Conservative interstitial caps: max 1 after 3 completed lessons, >= 15 min cooldown, <= 3/day.
 * - Defers video ad loading until earned/requested.
 */
object AdManager {
    private const val TAG = "SpeakReadyAdManager"

    private const val LESSONS_PER_INTERSTITIAL = 3
    private const val INTERSTITIAL_COOLDOWN_MS = 15L * 60L * 1000L
    private const val MAX_INTERSTITIALS_PER_DAY = 3

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val sdkInitStarted = AtomicBoolean(false)
    private val isLoadingRewarded = AtomicBoolean(false)

    private var completedLessonsSinceLastAd = 0
    private var lastInterstitialShownAt = 0L
    private var interstitialsShownToday = 0
    private var interstitialDayKey = ""

    @Volatile
    private var preloadedInterstitial: InterstitialAd? = null

    @Volatile
    private var preloadedRewarded: RewardedAd? = null

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isSdkReady = MutableStateFlow(false)
    val isSdkReady: StateFlow<Boolean> = _isSdkReady.asStateFlow()

    private val _isSpeechOrAudioActive = MutableStateFlow(false)
    val isSpeechOrAudioActive: StateFlow<Boolean> = _isSpeechOrAudioActive.asStateFlow()

    private val _configurationError = MutableStateFlow<String?>(null)
    val configurationError: StateFlow<String?> = _configurationError.asStateFlow()

    fun isProductionAdConfigValid(): Boolean {
        return BuildConfig.DEBUG || !BuildConfig.ADMOB_IS_TEST_CONFIG
    }

    fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    fun setSpeechOrAudioActive(active: Boolean) {
        _isSpeechOrAudioActive.value = active
    }

    fun requestConsentAndInitialize(activity: Activity) {
        if (!isProductionAdConfigValid()) {
            _canRequestAds.value = false
            _isSdkReady.value = false
            _configurationError.value = "AdMob test IDs blocked in release build. Provide live ADMOB_* environment IDs."
            Log.w(TAG, "AdMob test IDs blocked in release build.")
            return
        }
        _configurationError.value = null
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
                if (consentInfo.canRequestAds()) {
                    initializeMobileAds(activity.applicationContext)
                }
                runOnMain(onDismissed)
            }
        } catch (_: Exception) {
            runOnMain(onDismissed)
        }
    }

    private fun initializeMobileAds(appContext: Context) {
        if (!sdkInitStarted.compareAndSet(false, true)) return
        scope.launch {
            try {
                val config = InitializationConfig.Builder(BuildConfig.ADMOB_APP_ID).build()
                MobileAds.initialize(appContext, config) {
                    Log.d(TAG, "GMA Next-Gen SDK initialized")
                    _isSdkReady.value = true
                }
            } catch (e: Exception) {
                sdkInitStarted.set(false)
                Log.w(TAG, "MobileAds init skipped safely: ${e.message}")
            }
        }
    }

    private fun preloadInterstitialIfEligible() {
        if (!_canRequestAds.value || !_isSdkReady.value || preloadedInterstitial != null) return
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

    fun onLessonCompletedNaturalTransition(
        activity: Activity?,
        uiMode: UiExperienceMode = UiExperienceMode.PLAY
    ) {
        if (uiMode == UiExperienceMode.MINIMAL) return
        completedLessonsSinceLastAd += 1
        if (activity == null) return
        if (!_canRequestAds.value || !_isSdkReady.value || _isSpeechOrAudioActive.value) return

        val today = DateUtils.todayKey()
        if (interstitialDayKey != today) {
            interstitialDayKey = today
            interstitialsShownToday = 0
        }

        val now = System.currentTimeMillis()
        val cooldownPassed = (now - lastInterstitialShownAt) >= INTERSTITIAL_COOLDOWN_MS
        val underDailyCap = interstitialsShownToday < MAX_INTERSTITIALS_PER_DAY

        if (completedLessonsSinceLastAd == LESSONS_PER_INTERSTITIAL - 1 && cooldownPassed && underDailyCap) {
            preloadInterstitialIfEligible()
            return
        }

        val hitLessonThreshold = completedLessonsSinceLastAd >= LESSONS_PER_INTERSTITIAL
        if (hitLessonThreshold && cooldownPassed && underDailyCap) {
            val ad = preloadedInterstitial
            if (ad != null) {
                runOnMain {
                    try {
                        ad.show(activity)
                        preloadedInterstitial = null
                        completedLessonsSinceLastAd = 0
                        lastInterstitialShownAt = now
                        interstitialsShownToday += 1
                    } catch (e: Exception) {
                        Log.w(TAG, "Interstitial show failed safely: ${e.message}")
                    }
                }
            } else {
                preloadInterstitialIfEligible()
            }
        }
    }

    fun showOptionalRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        if (activity == null || _isSpeechOrAudioActive.value) {
            runOnMain { onUnavailable("Finish audio playback first or try again shortly.") }
            return
        }
        if (!_canRequestAds.value || !_isSdkReady.value) {
            runOnMain { onUnavailable("Optional ad is offline or consent unavailable. Core practice remains free!") }
            return
        }

        val cached = preloadedRewarded
        if (cached != null) {
            preloadedRewarded = null
            runOnMain {
                try {
                    cached.show(activity) { _ ->
                        runOnMain(onRewardEarned)
                    }
                } catch (_: Exception) {
                    onUnavailable("Rewarded ad could not open right now. Core practice remains free!")
                }
            }
            return
        }

        if (!isLoadingRewarded.compareAndSet(false, true)) {
            runOnMain { onUnavailable("Optional ad is loading. Please try again in a moment.") }
            return
        }

        try {
            val request = AdRequest.Builder(BuildConfig.ADMOB_REWARDED_ID).build()
            RewardedAd.load(request, object : AdLoadCallback<RewardedAd> {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingRewarded.set(false)
                    runOnMain {
                        if (activity.isFinishing || activity.isDestroyed || _isSpeechOrAudioActive.value) {
                            preloadedRewarded = ad
                            return@runOnMain
                        }
                        try {
                            ad.show(activity) { _ ->
                                runOnMain(onRewardEarned)
                            }
                        } catch (_: Exception) {
                            onUnavailable("Rewarded ad could not open right now. Core practice remains free!")
                        }
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    isLoadingRewarded.set(false)
                    preloadedRewarded = null
                    Log.d(TAG, "Rewarded ad unavailable: ${adError.message}")
                    runOnMain {
                        onUnavailable("Optional ad is unavailable offline. You can continue using free practice!")
                    }
                }
            })
        } catch (_: Exception) {
            isLoadingRewarded.set(false)
            runOnMain {
                onUnavailable("Optional ad is unavailable right now. Core practice remains free!")
            }
        }
    }
}

@Composable
fun SpeakReadyBannerAd(
    modifier: Modifier = Modifier,
    uiMode: UiExperienceMode = UiExperienceMode.PLAY,
    adEnabled: Boolean = true
) {
    if (uiMode != UiExperienceMode.PLAY || !AdManager.isProductionAdConfigValid()) return
    val canRequestAds by AdManager.canRequestAds.collectAsStateWithLifecycle()
    val isSdkReady by AdManager.isSdkReady.collectAsStateWithLifecycle()
    val speechActive by AdManager.isSpeechOrAudioActive.collectAsStateWithLifecycle()
    if (!adEnabled || !canRequestAds || !isSdkReady || speechActive) return

    val context = LocalContext.current
    val bannerLabel = stringResource(R.string.ad_label_banner)
    var adLoaded by remember { mutableStateOf(false) }
    var adFailed by remember { mutableStateOf(false) }

    if (adFailed) return

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthDp = maxWidth.value.toInt().coerceIn(300, 728)
        val adView = remember(context, widthDp) { AdView(context) }

        DisposableEffect(adView) {
            var disposed = false
            adLoaded = false
            adFailed = false
            try {
                val adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
                val request = BannerAdRequest.Builder(BuildConfig.ADMOB_BANNER_ID, adSize).build()
                adView.loadAd(request, object : AdLoadCallback<BannerAd> {
                    override fun onAdLoaded(ad: BannerAd) {
                        AdManager.runOnMain {
                            if (!disposed) adLoaded = true
                        }
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        AdManager.runOnMain {
                            if (!disposed) adFailed = true
                        }
                    }
                })
            } catch (_: Exception) {
                adFailed = true
            }
            onDispose {
                disposed = true
                runCatching { adView.destroy() }
            }
        }

        if (adLoaded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = bannerLabel,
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
}

@Composable
fun SpeakReadyNativeAdCard(
    modifier: Modifier = Modifier,
    uiMode: UiExperienceMode = UiExperienceMode.PLAY
) {
    if (uiMode != UiExperienceMode.PLAY || !AdManager.isProductionAdConfigValid()) return
    val canRequestAds by AdManager.canRequestAds.collectAsStateWithLifecycle()
    val isSdkReady by AdManager.isSdkReady.collectAsStateWithLifecycle()
    if (!canRequestAds || !isSdkReady) return
    val nativeBadgeText = stringResource(R.string.ad_label_native)

    var loadedNativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(Unit) {
        var disposed = false
        try {
            val request = NativeAdRequest.Builder(
                BuildConfig.ADMOB_NATIVE_ID,
                listOf(NativeAd.NativeAdType.NATIVE)
            ).build()
            NativeAdLoader.load(request, object : NativeAdLoaderCallback {
                override fun onNativeAdLoaded(nativeAd: NativeAd) {
                    AdManager.runOnMain {
                        if (disposed) {
                            runCatching { nativeAd.destroy() }
                        } else {
                            loadedNativeAd = nativeAd
                        }
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    AdManager.runOnMain {
                        if (!disposed) loadedNativeAd = null
                    }
                }
            })
        } catch (_: Exception) {
        }
        onDispose {
            disposed = true
            runCatching { loadedNativeAd?.destroy() }
            loadedNativeAd = null
        }
    }

    val nativeAd = loadedNativeAd ?: return
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary.toArgb()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            factory = { ctx ->
                NativeAdView(ctx).apply {
                    val container = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }

                    val badgeView = TextView(ctx).apply {
                        text = nativeBadgeText
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                        setTextColor(onSurfaceVariantColor)
                    }
                    container.addView(badgeView)

                    val headline = TextView(ctx).apply {
                        id = android.R.id.text1
                        text = nativeAd.headline ?: "Sponsored"
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                        setTextColor(onSurfaceColor)
                        setPadding(0, 6, 0, 4)
                    }
                    container.addView(headline)
                    headlineView = headline

                    if (!nativeAd.body.isNullOrBlank()) {
                        val body = TextView(ctx).apply {
                            id = android.R.id.text2
                            text = nativeAd.body
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                            setTextColor(onSurfaceVariantColor)
                            setPadding(0, 0, 0, 10)
                        }
                        container.addView(body)
                        bodyView = body
                    }

                    if (!nativeAd.callToAction.isNullOrBlank()) {
                        val cta = Button(ctx).apply {
                            text = nativeAd.callToAction
                            setBackgroundColor(primaryColor)
                            setTextColor(onPrimaryColor)
                            gravity = Gravity.CENTER
                        }
                        container.addView(cta)
                        callToActionView = cta
                    }

                    addView(container)
                    registerNativeAd(nativeAd, null)
                }
            }
        )
    }
}
