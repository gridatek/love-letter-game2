package org.example.project.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Player(
    val id: String,
    val username: String,
    val order: Int,
    val hand: List<Card> = emptyList(),
    val discardedCards: List<Card> = emptyList(),
    val isActive: Boolean = true,
    val isProtected: Boolean = false,
    val tokens: Int = 0
) {
    fun hasCard(cardType: CardType): Boolean = hand.any { it.type == cardType }

    fun mustDiscardCountess(): Boolean {
        return hand.any { it.type == CardType.COUNTESS } &&
               hand.any { it.type == CardType.KING || it.type == CardType.PRINCE }
    }
}
