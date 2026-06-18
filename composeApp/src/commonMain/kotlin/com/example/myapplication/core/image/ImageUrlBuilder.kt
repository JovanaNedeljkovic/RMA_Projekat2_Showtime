package com.example.myapplication.core.image

object ImageUrlBuilder {

    private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"

    fun poster(path: String?, size: String = "w500"): String {
        return build(path = path, size = size)
    }

    fun backdrop(path: String?, size: String = "w780"): String {
        return build(path = path, size = size)
    }

    fun profile(path: String?, size: String = "w185"): String {
        return build(path = path, size = size)
    }

    private fun build(path: String?, size: String): String {
        if (path.isNullOrBlank()) return ""

        val normalizedPath = if (path.startsWith("/")) {
            path
        } else {
            "/$path"
        }

        return "$IMAGE_BASE_URL$size$normalizedPath"
    }
}