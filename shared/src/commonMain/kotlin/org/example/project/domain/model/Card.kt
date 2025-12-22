package org.example.project.domain.model

import kotlinx.serialization.Serializable
import org.example.project.util.currentTimeMillis

@Serializable
enum class CardType(val value: Int, val displayName: String, val description: String) {
    GUARD(1, "Guard", "Guess a player's hand (not Guard)"),
    PRIEST(2, "Priest", "Look at a player's hand"),
    BARON(3, "Baron", "Compare hands with a player"),
    HANDMAID(4, "Handmaid", "Protection until your next turn"),
    PRINCE(5, "Prince", "Force a player to discard and draw"),
    KING(6, "King", "Trade hands with a player"),
    COUNTESS(7, "Countess", "Must discard if King or Prince in hand"),
    PRINCESS(8, "Princess", "Lose if discarded");

    companion object {
        fun fromValue(value: Int): CardType? = entries.find { it.value == value }
    }
}

@Serializable
data class Card(
    val type: CardType,
    val id: String = "${type.name}_${currentTimeMillis()}_${(0..9999).random()}"
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as Card
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}

object DeckBuilder {
    fun createStandardDeck(): List<Card> {
        return buildList {
            add(Card(CardType.PRINCESS))
            add(Card(CardType.COUNTESS))
            add(Card(CardType.KING))
            repeat(2) { add(Card(CardType.PRINCE)) }
            repeat(2) { add(Card(CardType.HANDMAID)) }
            repeat(2) { add(Card(CardType.BARON)) }
            repeat(2) { add(Card(CardType.PRIEST)) }
            repeat(5) { add(Card(CardType.GUARD)) }
        }.shuffled()
    }
}
