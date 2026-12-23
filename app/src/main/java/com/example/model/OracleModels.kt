package com.example.model

import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String) {
    FA("fa"),
    EN("en");

    fun toggled(): AppLanguage = if (this == FA) EN else FA

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == "en") EN else FA
    }
}

@Immutable
data class OracleEntry(
    val id: Int,
    val origin: String,
    val en: String,
    val fa: String
) {
    fun textFor(language: AppLanguage): String =
        when (language) {
            AppLanguage.FA -> fa
            AppLanguage.EN -> en
        }
}

sealed interface OracleStage {
    data object Loading : OracleStage
    data object Menu : OracleStage
    data object Orb : OracleStage
    data object Revealing : OracleStage
    data object Answer : OracleStage
}

@Immutable
data class OracleStrings(
    val appTitle: String,
    val subtitle: String,
    val startButton: String,
    val shakeMe: String,
    val holdHint: String,
    val repeatButton: String,
    val answerHeader: String,
    val languageToggleLabel: String,
    val muteDescription: String,
    val unmuteDescription: String,
    val orbDescription: String
)

fun stringsFor(language: AppLanguage): OracleStrings = when (language) {
    AppLanguage.FA -> OracleStrings(
        appTitle = "اوراکل شبانه",
        subtitle = "پرسش را در دل نگه دار",
        startButton = "شروع",
        shakeMe = "تکانم بده",
        holdHint = "گوشی را تکان بده یا لمس و نگه دار",
        repeatButton = "تکرار",
        answerHeader = "پاسخ شب",
        languageToggleLabel = "EN",
        muteDescription = "قطع صدا",
        unmuteDescription = "پخش صدا",
        orbDescription = "گوی ژلاتینی بنفش درخشان. گوشی را تکان دهید یا نگه دارید تا پاسخ آشکار شود."
    )

    AppLanguage.EN -> OracleStrings(
        appTitle = "Nocturne Oracle",
        subtitle = "Hold your question in silence",
        startButton = "START",
        shakeMe = "SHAKE ME",
        holdHint = "Shake your phone or press and hold",
        repeatButton = "REPEAT",
        answerHeader = "The Answer",
        languageToggleLabel = "فا",
        muteDescription = "Mute audio",
        unmuteDescription = "Unmute audio",
        orbDescription = "Glowing purple gelatinous orb. Shake your phone or press and hold to reveal an answer."
    )
}

@Immutable
data class OrbImpulse(
    val x: Float = 0f,
    val y: Float = 0f,
    val seq: Long = 0L
)

@Immutable
data class OracleUiState(
    val stage: OracleStage = OracleStage.Loading,
    val language: AppLanguage = AppLanguage.FA,
    val isMuted: Boolean = false,
    val isDatasetReady: Boolean = false,
    val shakeProgress: Float = 0f,
    val isHoldingOrb: Boolean = false,
    val orbImpulse: OrbImpulse = OrbImpulse(),
    val currentAnswer: OracleEntry? = null,
    val revealPhase: Float = 0f, // 0..1 across ripple -> crack -> vanish
    val repeatVisible: Boolean = false,
    val totalAnswersCount: Int = 0
)
