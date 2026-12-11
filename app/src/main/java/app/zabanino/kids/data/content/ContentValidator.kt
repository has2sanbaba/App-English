package app.zabanino.kids.data.content

import app.zabanino.kids.data.model.CheckpointContent
import app.zabanino.kids.data.model.CurriculumBundle
import app.zabanino.kids.data.model.Exercise
import app.zabanino.kids.data.model.UnitContent

object ContentValidator {

    data class ValidationReport(
        val isValid: Boolean,
        val issues: List<String>,
        val totalUniqueIds: Int,
    )

    fun validate(bundle: CurriculumBundle): ValidationReport {
        val issues = mutableListOf<String>()
        val seenIds = HashSet<String>()

        fun registerId(id: String, context: String) {
            if (id.isBlank()) {
                issues.add("Blank ID in $context")
            } else if (!seenIds.add(id)) {
                issues.add("Duplicate ID '$id' in $context")
            }
        }

        if (bundle.units.isEmpty()) {
            issues.add("Curriculum contains zero units")
        }

        bundle.units.forEach { unit ->
            validateUnit(unit, ::registerId, issues)
        }

        bundle.checkpoints.forEach { cp ->
            validateCheckpoint(cp, ::registerId, issues)
        }

        bundle.starters.papers.forEach { paper ->
            registerId(paper.id, "starters.paper")
            paper.exercises.forEach { exercise ->
                validateExercise(exercise, paper.id, ::registerId, issues, checkUnitMatch = false)
            }
        }

        bundle.cutouts.items.forEach { item ->
            registerId(item.id, "cutouts")
            if (item.pdfAsset.isBlank()) {
                issues.add("Missing pdfAsset in cutout '${item.id}'")
            }
        }

        return ValidationReport(
            isValid = issues.isEmpty(),
            issues = issues,
            totalUniqueIds = seenIds.size,
        )
    }

    private fun validateUnit(
        unit: UnitContent,
        registerId: (String, String) -> Unit,
        issues: MutableList<String>,
    ) {
        registerId(unit.id, "unit")
        if (unit.titleEn.isBlank() || unit.titleFa.isBlank()) {
            issues.add("Missing title in unit '${unit.id}'")
        }
        val vocabIds = HashSet<String>()
        unit.vocabulary.forEach { v ->
            registerId(v.id, "${unit.id}.vocabulary")
            vocabIds.add(v.id)
            if (v.wordEn.isBlank() || v.meaningFa.isBlank()) {
                issues.add("Blank word or translation in '${v.id}'")
            }
            if (v.pronunciationHintFa.isBlank()) {
                if (v.sourceTag != app.zabanino.kids.data.model.SourceTag.EXTRA_PRACTICE) {
                    issues.add("Missing Persian pronunciation hint in '${v.id}'")
                }
            } else {
                // «آی» is the conventional long-vowel spelling of eye in Persian, so it needs no short-vowel mark.
                v.pronunciationHintFa.replace('\u200C', ' ').split(Regex("\\s+"))
                    .filter { token -> token.any { it in '\u0600'..'\u06FF' } }
                    .filter { token -> token.none { it in '\u064B'..'\u065F' } && token != "آی" }
                    .forEach { token -> issues.add("Pronunciation hint needs vowel marks in '${v.id}': $token") }
            }
            if (v.unitId != unit.id) {
                issues.add("Unit mismatch for vocabulary '${v.id}': expected '${unit.id}', found '${v.unitId}'")
            }
        }
        val exerciseIds = HashSet<String>()
        unit.exercises.forEach { e ->
            validateExercise(e, unit.id, registerId, issues, checkUnitMatch = true)
            exerciseIds.add(e.id)
        }
        unit.lessons.forEach { lesson ->
            registerId(lesson.id, "${unit.id}.lesson")
            if (lesson.titleEn.isBlank() || lesson.titleFa.isBlank()) {
                issues.add("Missing title in lesson '${lesson.id}'")
            }
            lesson.vocabularyIds.forEach { vid ->
                if (vid !in vocabIds) {
                    issues.add("Unknown vocabulary ref '$vid' in lesson '${lesson.id}'")
                }
            }
            lesson.exerciseIds.forEach { eid ->
                if (eid !in exerciseIds) {
                    issues.add("Unknown exercise ref '$eid' in lesson '${lesson.id}'")
                }
            }
        }
    }

    private fun validateCheckpoint(
        cp: CheckpointContent,
        registerId: (String, String) -> Unit,
        issues: MutableList<String>,
    ) {
        registerId(cp.id, "checkpoint")
        if (cp.exercises.isEmpty()) {
            issues.add("Checkpoint '${cp.id}' has no exercises")
        }
        cp.exercises.forEach { e ->
            validateExercise(e, cp.id, registerId, issues, checkUnitMatch = true)
        }
    }

    private fun validateExercise(
        exercise: Exercise,
        ownerId: String,
        registerId: (String, String) -> Unit,
        issues: MutableList<String>,
        checkUnitMatch: Boolean,
    ) {
        registerId(exercise.id, "$ownerId.exercise")
        if (exercise.correctAnswer.isBlank()) {
            issues.add("Missing correctAnswer in '${exercise.id}'")
        }
        if (exercise.promptEn.isBlank() || exercise.promptFa.isBlank()) {
            issues.add("Missing bilingual prompt in '${exercise.id}'")
        }
        if (exercise.explanationFa.isBlank()) {
            issues.add("Missing Persian explanation in '${exercise.id}'")
        }
        if (checkUnitMatch && exercise.unitId != ownerId) {
            issues.add("Exercise '${exercise.id}' unitId '${exercise.unitId}' != '$ownerId'")
        }
    }
}
