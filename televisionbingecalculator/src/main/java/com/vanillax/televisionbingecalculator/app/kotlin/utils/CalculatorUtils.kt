package com.vanillax.televisionbingecalculator.app.kotlin.utils

import com.vanillax.televisionbingecalculator.app.kotlin.network.response.Episode
import com.vanillax.televisionbingecalculator.app.tbc.Constants

data class RuntimeTotal(val minutes: Int, val knownEpisodes: Int, val incomplete: Boolean) {
    val average: Int? get() = if (knownEpisodes > 0) minutes / knownEpisodes else null

    val duration: String
        get() = "${minutes / 1440}d ${minutes / 60 % 24}h ${minutes % 60}m"

    companion object {
        fun season(episodes: List<Episode>?, expected: Int): RuntimeTotal {
            val minutes = episodes.orEmpty().mapNotNull { it.runtime?.takeIf { value -> value > 0 } }
            val missing = minutes.isEmpty() || minutes.size < expected || minutes.size != episodes?.size
            return RuntimeTotal(minutes.sum(), minutes.size, missing)
        }
    }
}

object CalculatorUtils {
    fun getShowPosterThumbnail(path: String?, large: Boolean): String {
        if (path.isNullOrBlank()) return ""
        val base = if (large) Constants.TVBC_Constants.BASE_IMAGE_PATH_LARGE else Constants.TVBC_Constants.BASE_IMAGE_PATH
        return base + path
    }
}
