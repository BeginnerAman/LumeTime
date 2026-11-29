package com.lumetime.app.widget

import android.content.Context
import com.lumetime.app.R
import com.lumetime.app.ui.ThemeManager

/**
 * Appearance and behavior preferences for LumeTime Home Screen Widgets.
 */
object WidgetPrefs {

    private const val PREFS_NAME = "lumetime_widget_prefs"
    private const val KEY_GLASS_STYLE = "widget_glass_style"
    private const val KEY_OPACITY = "widget_opacity"
    private const val KEY_LIVE_CHRONOMETER = "widget_live_chronometer"
    private const val KEY_HERO_TARGET_PREFIX = "hero_target_"

    enum class WidgetGlassStyle(val id: String, val label: String) {
        DARK("dark", "Dark Glass"),
        AMOLED("amoled", "AMOLED"),
        FROST("frost", "Frost Light");

        fun isDarkSurface(): Boolean = this == DARK || this == AMOLED

        companion object {
            fun fromId(id: String?): WidgetGlassStyle =
                entries.firstOrNull { it.id == id } ?: DARK
        }
    }

    enum class WidgetOpacity(val id: String, val label: String) {
        FROSTED("frosted", "85%"),
        BALANCED("balanced", "65%"),
        CLEAR("clear", "35%");

        companion object {
            fun fromId(id: String?): WidgetOpacity =
                entries.firstOrNull { it.id == id } ?: BALANCED
        }
    }

    fun getGlassStyle(context: Context): WidgetGlassStyle {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WidgetGlassStyle.fromId(prefs.getString(KEY_GLASS_STYLE, WidgetGlassStyle.DARK.id))
    }

    fun setGlassStyle(context: Context, style: WidgetGlassStyle) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GLASS_STYLE, style.id)
            .apply()
    }

    fun getOpacity(context: Context): WidgetOpacity {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WidgetOpacity.fromId(prefs.getString(KEY_OPACITY, WidgetOpacity.BALANCED.id))
    }

    fun setOpacity(context: Context, opacity: WidgetOpacity) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_OPACITY, opacity.id)
            .apply()
    }

    fun isLiveChronometerEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_LIVE_CHRONOMETER, true)
    }

    fun setLiveChronometerEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_LIVE_CHRONOMETER, enabled)
            .apply()
    }

    fun getHeroTargetId(context: Context, appWidgetId: Int): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("$KEY_HERO_TARGET_PREFIX$appWidgetId", null)
            ?.takeIf { it.isNotBlank() }
    }

    fun setHeroTargetId(context: Context, appWidgetId: Int, countdownId: String?) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (countdownId.isNullOrBlank()) {
            editor.remove("$KEY_HERO_TARGET_PREFIX$appWidgetId")
        } else {
            editor.putString("$KEY_HERO_TARGET_PREFIX$appWidgetId", countdownId)
        }
        editor.apply()
    }

    fun clearHeroTargetId(context: Context, appWidgetId: Int) {
        setHeroTargetId(context, appWidgetId, null)
    }

    fun resolveAccentColor(context: Context, style: WidgetGlassStyle): Int {
        val theme = ThemeManager.getSavedTheme(context)
        return if (style.isDarkSurface()) theme.darkAccent else theme.lightAccent
    }

    fun resolveIconBadgeRes(style: WidgetGlassStyle): Int = when (style) {
        WidgetGlassStyle.AMOLED -> R.drawable.bg_widget_icon_amoled
        WidgetGlassStyle.DARK -> R.drawable.bg_widget_icon_dark
        WidgetGlassStyle.FROST -> R.drawable.bg_widget_icon_light
    }

    fun resolveRowBackgroundRes(style: WidgetGlassStyle): Int = when (style) {
        WidgetGlassStyle.AMOLED -> R.drawable.bg_widget_row_amoled
        WidgetGlassStyle.DARK -> R.drawable.bg_widget_row_dark
        WidgetGlassStyle.FROST -> R.drawable.bg_widget_row_light
    }

    fun resolveBackgroundRes(style: WidgetGlassStyle, opacity: WidgetOpacity): Int {
        return when (style) {
            WidgetGlassStyle.DARK -> when (opacity) {
                WidgetOpacity.FROSTED -> R.drawable.bg_widget_dark_frosted
                WidgetOpacity.BALANCED -> R.drawable.bg_widget_dark_balanced
                WidgetOpacity.CLEAR -> R.drawable.bg_widget_dark_clear
            }
            WidgetGlassStyle.AMOLED -> when (opacity) {
                WidgetOpacity.FROSTED -> R.drawable.bg_widget_amoled_frosted
                WidgetOpacity.BALANCED -> R.drawable.bg_widget_amoled_balanced
                WidgetOpacity.CLEAR -> R.drawable.bg_widget_amoled_clear
            }
            WidgetGlassStyle.FROST -> when (opacity) {
                WidgetOpacity.FROSTED -> R.drawable.bg_widget_light_frosted
                WidgetOpacity.BALANCED -> R.drawable.bg_widget_light_balanced
                WidgetOpacity.CLEAR -> R.drawable.bg_widget_light_clear
            }
        }
    }
}
