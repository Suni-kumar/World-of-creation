package com.sepfol.app.domain.usecase

import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.domain.model.TagAnalyticsResult
import com.sepfol.app.domain.model.TagMasteryStat

class CalculateTagAnalyticsUseCase {

    operator fun invoke(decks: List<FlashDeck>): TagAnalyticsResult {
        val tagTotals = mutableMapOf<String, Int>()
        val tagMastered = mutableMapOf<String, Int>()

        var grandTotalCards = 0
        var grandMasteredCards = 0

        for (deck in decks) {
            for (card in deck.cards) {
                grandTotalCards++
                if (card.isMastered) {
                    grandMasteredCards++
                }

                val normalizedCardTags = card.tags
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .map { tag ->
                        if (tag.startsWith("#")) tag.lowercase() else "#${tag.lowercase()}"
                    }
                    .distinct()

                for (tag in normalizedCardTags) {
                    tagTotals[tag] = (tagTotals[tag] ?: 0) + 1
                    if (card.isMastered) {
                        tagMastered[tag] = (tagMastered[tag] ?: 0) + 1
                    }
                }
            }
        }

        val tagStats = tagTotals.map { (tag, total) ->
            val mastered = tagMastered[tag] ?: 0
            val percentage = if (total > 0) {
                Math.round((mastered.toDouble() / total) * 100).toInt()
            } else {
                0
            }
            val isWeak = (total >= 3) && (percentage < 60)

            TagMasteryStat(
                tagName = tag,
                totalCards = total,
                masteredCards = mastered,
                masteryPercentage = percentage,
                isWeakArea = isWeak
            )
        }.sortedWith(
            compareByDescending<TagMasteryStat> { it.isWeakArea }
                .thenBy { it.masteryPercentage }
                .thenByDescending { it.totalCards }
        )

        val weakTagsCount = tagStats.count { it.isWeakArea }
        val overallMastery = if (grandTotalCards > 0) {
            Math.round((grandMasteredCards.toDouble() / grandTotalCards) * 100).toInt()
        } else {
            0
        }

        return TagAnalyticsResult(
            tagStats = tagStats,
            totalUniqueTags = tagStats.size,
            weakTagsCount = weakTagsCount,
            overallMasteryPercentage = overallMastery
        )
    }
}
