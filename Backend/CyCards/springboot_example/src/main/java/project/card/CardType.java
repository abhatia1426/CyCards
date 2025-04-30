package project.card;

/**
 * Enum representing the different types of cards in an UNO card deck.
 */
public enum CardType {
    NUMBER,     // Regular number cards (0-9)
    SKIP,       // Skip the next player's turn
    REVERSE,    // Reverse the direction of play
    DRAW_TWO,   // Next player draws two cards and loses their turn
    WILD,       // Player can choose the color to be played
    WILD_DRAW_FOUR  // Player can choose the color and next player draws four cards
}