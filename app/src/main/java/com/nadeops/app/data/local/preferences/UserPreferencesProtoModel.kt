package com.nadeops.app.data.local.preferences

import kotlinx.serialization.Serializable

@Serializable
data class UserPreferencesProto(
    val theme: ThemePreferenceProto = ThemePreferenceProto.DARK,
    val autoplayVideo: Boolean = true,
    val muteVideo: Boolean = true,
    val defaultSide: DefaultSideProto = DefaultSideProto.ANY,
    val sortMode: SortModeProto = SortModeProto.MAP_ORDER,
    val defaultOnlyInstants: Boolean = false,
    val defaultContextTags: List<String> = emptyList(),
)

@Serializable
enum class ThemePreferenceProto {
    SYSTEM,
    LIGHT,
    DARK
}

@Serializable
enum class DefaultSideProto {
    ANY,
    T,
    CT,
    GENERAL
}

@Serializable
enum class SortModeProto {
    MAP_ORDER,
    NAME,
    DIFFICULTY,
    RECENT
}

