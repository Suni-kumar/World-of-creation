package com.sepfol.app.domain.model

import com.sepfol.app.data.entity.CustomBadgeEntity
import com.sepfol.app.data.entity.FlashCardEntity
import com.sepfol.app.data.entity.FlashDeckEntity
import com.sepfol.app.data.entity.PdfHighlightEntity
import com.sepfol.app.data.entity.PdfPageNoteEntity
import com.sepfol.app.data.entity.VaultItemEntity
import com.sepfol.app.data.model.DeckWithCards

fun VaultItemEntity.toDomain(): VaultItem = VaultItem(
    id = id,
    name = name,
    isDirectory = isDirectory,
    parentId = parentId,
    sizeBytes = sizeBytes,
    lastModified = lastModified,
    mimeType = mimeType ?: "text/plain",
    extension = extension ?: "",
    tags = tags,
    badgeId = badgeId,
    contentData = contentData
)

fun VaultItem.toEntity(): VaultItemEntity = VaultItemEntity(
    id = id,
    name = name,
    isDirectory = isDirectory,
    parentId = parentId,
    sizeBytes = sizeBytes,
    lastModified = lastModified,
    mimeType = mimeType,
    extension = extension,
    tags = tags,
    badgeId = badgeId,
    contentData = contentData
)

fun FlashDeckEntity.toDomain(cards: List<FlashCard> = emptyList()): FlashDeck = FlashDeck(
    id = id,
    name = name,
    paletteIndex = paletteIndex,
    cards = cards,
    createdAt = createdAt,
    lastStudiedAt = lastStudiedAt
)

fun FlashDeck.toEntity(): FlashDeckEntity = FlashDeckEntity(
    id = id,
    name = name,
    paletteIndex = paletteIndex,
    createdAt = createdAt,
    lastStudiedAt = lastStudiedAt
)

fun FlashCardEntity.toDomain(): FlashCard = FlashCard(
    id = id,
    deckId = deckId,
    question = question,
    answer = answer,
    isMastered = isMastered,
    tags = tags,
    createdAt = createdAt
)

fun FlashCard.toEntity(): FlashCardEntity = FlashCardEntity(
    id = id,
    deckId = deckId,
    question = question,
    answer = answer,
    isMastered = isMastered,
    tags = tags,
    createdAt = createdAt
)

fun DeckWithCards.toDomain(): FlashDeck = FlashDeck(
    id = deck.id,
    name = deck.name,
    paletteIndex = deck.paletteIndex,
    cards = cards.map { it.toDomain() },
    createdAt = deck.createdAt,
    lastStudiedAt = deck.lastStudiedAt
)

fun CustomBadgeEntity.toDomain(): CustomBadge = CustomBadge(
    id = id,
    name = name,
    colorHex = colorHex,
    bgTint = bgTint
)

fun CustomBadge.toEntity(): CustomBadgeEntity = CustomBadgeEntity(
    id = id,
    name = name,
    colorHex = colorHex,
    bgTint = bgTint
)

fun PdfHighlightEntity.toDomain(): PdfHighlight = PdfHighlight(
    id = id,
    fileId = fileId,
    pageNumber = pageNumber,
    x = x,
    y = y,
    width = width,
    height = height,
    color = color
)

fun PdfHighlight.toEntity(): PdfHighlightEntity = PdfHighlightEntity(
    id = id,
    fileId = fileId,
    pageNumber = pageNumber,
    x = x,
    y = y,
    width = width,
    height = height,
    color = color
)

fun PdfPageNoteEntity.toDomain(): PdfPageNote = PdfPageNote(
    id = id,
    fileId = fileId,
    pageNumber = pageNumber,
    noteText = noteText,
    createdAt = createdAt
)

fun PdfPageNote.toEntity(): PdfPageNoteEntity = PdfPageNoteEntity(
    id = id,
    fileId = fileId,
    pageNumber = pageNumber,
    noteText = noteText,
    createdAt = createdAt
)
