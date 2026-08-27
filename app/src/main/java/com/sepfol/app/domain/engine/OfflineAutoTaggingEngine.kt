package com.sepfol.app.domain.engine

object OfflineAutoTaggingEngine {

    private val formulaPattern = Regex("(=|\\+|-|\\*|/|\\^|\\\\frac|\\\\sqrt|\\\\sum|equation|formula|theorem)", RegexOption.IGNORE_CASE)
    private val definitionPattern = Regex("(defined as|means|refers to|definition|is the study of|is called)", RegexOption.IGNORE_CASE)
    private val highYieldPattern = Regex("(important|key|crucial|essential|exam|frequently asked|high yield)", RegexOption.IGNORE_CASE)
    private val grammarPattern = Regex("(verb|noun|adjective|tense|syntax|preposition|pronoun)", RegexOption.IGNORE_CASE)
    private val historicalPattern = Regex("(\\b(18|19|20)\\d{2}\\b|century|war|treaty|revolution|empire|dynasty)", RegexOption.IGNORE_CASE)
    private val sciencePattern = Regex("(cell|atom|reaction|molecule|force|energy|organism|protein|dna|rna)", RegexOption.IGNORE_CASE)

    /**
     * Inspects question, answer, and optional existing tags offline to derive categorized tags.
     */
    fun classifyContent(
        question: String,
        answer: String,
        existingTags: List<String> = emptyList()
    ): List<String> {
        val combinedText = "$question $answer"
        val generatedTags = mutableListOf<String>()

        if (formulaPattern.containsMatchIn(combinedText)) {
            generatedTags.add("#Formulas")
        }
        if (definitionPattern.containsMatchIn(combinedText)) {
            generatedTags.add("#Definitions")
        }
        if (highYieldPattern.containsMatchIn(combinedText)) {
            generatedTags.add("#HighYield")
        }
        if (grammarPattern.containsMatchIn(combinedText)) {
            generatedTags.add("#Grammar")
        }
        if (historicalPattern.containsMatchIn(combinedText)) {
            generatedTags.add("#Historical")
        }
        if (sciencePattern.containsMatchIn(combinedText)) {
            generatedTags.add("#Science")
        }

        // Clean and normalize existing tags
        val normalizedExisting = existingTags
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { tag -> if (tag.startsWith("#")) tag else "#$tag" }

        val allTags = (normalizedExisting + generatedTags).distinct()

        return if (allTags.isEmpty()) {
            listOf("#NeedsRevision")
        } else {
            allTags
        }
    }

    /**
     * Normalizes a single tag input with '#' prefix and proper formatting.
     */
    fun normalizeTag(input: String): String {
        val clean = input.trim().replace(" ", "-")
        if (clean.isEmpty()) return ""
        return if (clean.startsWith("#")) clean else "#$clean"
    }
}
