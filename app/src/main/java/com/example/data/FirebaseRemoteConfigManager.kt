package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RemoteConfigData(
    val bannerAnnouncement: String = "",
    val bannerEnabled: Boolean = false,
    val featuredToolId: String = "merge_pdf",
    val adNetworkProvider: String = "AdMob Direct",
    val adBannerUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    val adInterstitialUnitId: String = "ca-app-pub-3940256099942544/1033173712",
    val monetizationEnabled: Boolean = false,
    val disabledTools: List<String> = emptyList(),
    val uiBrandTagline: String = "100% Offline Native Document Platform",
    val websiteUrl: String = "https://dudipdfeditor.in",
    val showAd: Boolean = false,
    val buttonText: String = "Dudi PDF Editor",
    val isCloudConnected: Boolean = false,
    val lastSyncStatus: String = "Initialized with Local Offline Defaults"
)

class FirebaseRemoteConfigManager(private val context: Context) {

    private val _configState = MutableStateFlow(RemoteConfigData())
    val configState: StateFlow<RemoteConfigData> = _configState.asStateFlow()

    private var firebaseRemoteConfig: FirebaseRemoteConfig? = null

    init {
        CoroutineScope(Dispatchers.IO).launch {
            initialize()
        }
    }

    fun initialize() {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val remoteConfig = FirebaseRemoteConfig.getInstance()
            this.firebaseRemoteConfig = remoteConfig

            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0)
                .build()
            remoteConfig.setConfigSettingsAsync(configSettings)

            val defaults = mapOf(
                KEY_BANNER_ANNOUNCEMENT to "⚡ Dudi PDF Engine Active: 100% On-Device Processing • Zero Uploads",
                KEY_BANNER_ENABLED to true,
                KEY_FEATURED_TOOL_ID to "merge_pdf",
                KEY_AD_NETWORK_PROVIDER to "AdMob Direct",
                KEY_AD_BANNER_UNIT_ID to "ca-app-pub-3940256099942544/6300978111",
                KEY_AD_INTERSTITIAL_UNIT_ID to "ca-app-pub-3940256099942544/1033173712",
                KEY_MONETIZATION_ENABLED to false,
                KEY_DISABLED_TOOLS to "",
                KEY_UI_BRAND_TAGLINE to "100% Offline Native Document Platform",
                KEY_WEBSITE_URL to "https://dudipdfeditor.in",
                KEY_SHOW_AD to false,
                KEY_BUTTON_TEXT to "Dudi PDF Editor"
            )
            remoteConfig.setDefaultsAsync(defaults)

            // Realtime Remote Config update listener: activates instantly when published in Firebase Console!
            remoteConfig.addOnConfigUpdateListener(object : com.google.firebase.remoteconfig.ConfigUpdateListener {
                override fun onUpdate(configUpdate: com.google.firebase.remoteconfig.ConfigUpdate) {
                    Log.d("RemoteConfig", "Cloud update event: ${configUpdate.updatedKeys}")
                    remoteConfig.activate().addOnCompleteListener {
                        applyConfigValues(remoteConfig, "Realtime Cloud Update Applied")
                    }
                }

                override fun onError(error: com.google.firebase.remoteconfig.FirebaseRemoteConfigException) {
                    Log.w("RemoteConfig", "Realtime listener notice: ${error.message}")
                }
            })

            fetchAndActivate()
        } catch (e: Exception) {
            Log.w("RemoteConfig", "Firebase initialization fallback to offline defaults: ${e.message}")
            _configState.value = _configState.value.copy(
                isCloudConnected = false,
                lastSyncStatus = "Offline Mode (Local Defaults Applied)"
            )
        }
    }

    private fun applyConfigValues(config: FirebaseRemoteConfig, syncMsg: String) {
        val announcement = config.getString(KEY_BANNER_ANNOUNCEMENT)
            .ifBlank { _configState.value.bannerAnnouncement }
        val bannerEnabled = config.getBoolean(KEY_BANNER_ENABLED)
        val featuredTool = config.getString(KEY_FEATURED_TOOL_ID)
            .ifBlank { "merge_pdf" }
        val adProvider = config.getString(KEY_AD_NETWORK_PROVIDER)
            .ifBlank { "AdMob Direct" }
        val bannerAd = config.getString(KEY_AD_BANNER_UNIT_ID)
        val interstitialAd = config.getString(KEY_AD_INTERSTITIAL_UNIT_ID)
        val monetization = config.getBoolean(KEY_MONETIZATION_ENABLED)
        val disabledToolsStr = config.getString(KEY_DISABLED_TOOLS)
        val tagline = config.getString(KEY_UI_BRAND_TAGLINE)
            .ifBlank { "100% Offline Native Document Platform" }
        val website = config.getString(KEY_WEBSITE_URL)
            .ifBlank { "https://dudipdfeditor.in" }
        val showAd = config.getBoolean(KEY_SHOW_AD)
        val buttonText = config.getString(KEY_BUTTON_TEXT)
            .ifBlank { "Dudi PDF Editor" }

        val disabledList = disabledToolsStr.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        _configState.value = RemoteConfigData(
            bannerAnnouncement = announcement,
            bannerEnabled = bannerEnabled,
            featuredToolId = featuredTool,
            adNetworkProvider = adProvider,
            adBannerUnitId = bannerAd,
            adInterstitialUnitId = interstitialAd,
            monetizationEnabled = monetization,
            disabledTools = disabledList,
            uiBrandTagline = tagline,
            websiteUrl = website,
            showAd = showAd,
            buttonText = buttonText,
            isCloudConnected = true,
            lastSyncStatus = syncMsg
        )
    }

    fun fetchAndActivate(onComplete: ((Boolean, String) -> Unit)? = null) {
        val config = firebaseRemoteConfig
        if (config == null) {
            _configState.value = _configState.value.copy(
                lastSyncStatus = "Offline (Local Defaults Active)"
            )
            onComplete?.invoke(false, "Offline: Using pre-configured local parameters")
            return
        }

        config.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    applyConfigValues(config, "Connected to dudi-pdf-editor Firebase Cloud")
                    onComplete?.invoke(true, "Cloud parameters synchronized successfully from Firebase")
                } else {
                    _configState.value = _configState.value.copy(
                        lastSyncStatus = "Using Cached Parameters (${task.exception?.message ?: "Network offline"})"
                    )
                    onComplete?.invoke(false, "Offline: Using cached configuration")
                }
            }
    }

    // Direct developer override / simulated cloud push in app
    fun updateSimulatedConfig(
        announcement: String,
        bannerEnabled: Boolean,
        adProvider: String,
        bannerAdId: String,
        interstitialAdId: String,
        monetization: Boolean,
        showAd: Boolean = false,
        buttonText: String = "Dudi PDF Editor"
    ) {
        _configState.value = _configState.value.copy(
            bannerAnnouncement = announcement,
            bannerEnabled = bannerEnabled,
            adNetworkProvider = adProvider,
            adBannerUnitId = bannerAdId,
            adInterstitialUnitId = interstitialAdId,
            monetizationEnabled = monetization,
            showAd = showAd,
            buttonText = buttonText,
            lastSyncStatus = "Updated dynamically via Console Override"
        )
    }

    companion object {
        const val KEY_BANNER_ANNOUNCEMENT = "banner_announcement"
        const val KEY_BANNER_ENABLED = "banner_enabled"
        const val KEY_FEATURED_TOOL_ID = "featured_tool_id"
        const val KEY_AD_NETWORK_PROVIDER = "ad_network_provider"
        const val KEY_AD_BANNER_UNIT_ID = "ad_banner_unit_id"
        const val KEY_AD_INTERSTITIAL_UNIT_ID = "ad_interstitial_unit_id"
        const val KEY_MONETIZATION_ENABLED = "monetization_enabled"
        const val KEY_DISABLED_TOOLS = "disabled_tools"
        const val KEY_UI_BRAND_TAGLINE = "ui_brand_tagline"
        const val KEY_WEBSITE_URL = "website_url"
        const val KEY_SHOW_AD = "show_ad"
        const val KEY_BUTTON_TEXT = "button_text"
    }
}
