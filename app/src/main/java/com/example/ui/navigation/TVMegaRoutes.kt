package com.example.ui.navigation

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri

object TVMegaRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING_1 = "onboarding_1"
    const val ONBOARDING_2 = "onboarding_2"
    const val ONBOARDING_3 = "onboarding_3"
    const val ENTER_NAME = "enter_name"
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIVE_TV = "live_tv"
    const val LIVE_PLAYER = "live_player"
    const val SERIES = "series"
    const val MOVIES = "movies"
    const val DETAILS = "details/{contentType}/{contentId}"
    const val VIDEO_PLAYER = "video_player"
    const val WATCHLIST = "watchlist"
    const val WATCH_HISTORY = "watch_history"
    const val PROFILE = "profile"
    const val MUSIC_HOME = "music_home"
    const val MUSIC_PLAYER = "music_player"
    const val MUSIC_PLAYLISTS = "music_playlists"
    const val MUSIC_FAVORITES = "music_favorites"

    fun detailsRoute(contentType: String, contentId: String): String =
        "details/${Uri.encode(contentType)}/${Uri.encode(contentId)}"
}

/**
 * Detects Android TV / Leanback Smart TV devices strictly so the TV Navigation Drawer
 * NEVER appears on smartphones or tablets.
 */
fun isAndroidTvDevice(context: Context): Boolean {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTelevisionUi = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    val pm = context.packageManager
    val hasLeanback = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    val hasNoTouch = !pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
    return isTelevisionUi || (hasLeanback && hasNoTouch)
}
