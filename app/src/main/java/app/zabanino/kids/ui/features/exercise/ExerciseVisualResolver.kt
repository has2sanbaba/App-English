package app.zabanino.kids.ui.features.exercise

import app.zabanino.kids.data.model.VocabularyItem

/**
 * Resolves a visible answer choice to its vocabulary picture without marking which choice is correct.
 * Only exact word/meaning matches are used, so sentence options do not get misleading thumbnails.
 */
internal fun resolveExerciseOptionIllustration(
    option: String,
    vocabulary: List<VocabularyItem>,
): VocabularyItem? {
    val normalized = option.trim().trimEnd('.', ',', '!', '?').trim()
    if (normalized.isBlank()) return null
    return vocabulary.firstOrNull { item ->
        item.wordEn.trim().equals(normalized, ignoreCase = true) ||
            item.meaningFa.trim() == normalized
    }
}

internal fun resolveExerciseOptionIllustrations(
    options: List<String>,
    vocabulary: List<VocabularyItem>,
): Map<String, VocabularyItem> = buildMap {
    options.forEach { option ->
        resolveExerciseOptionIllustration(option, vocabulary)?.let { put(option, it) }
    }
}
