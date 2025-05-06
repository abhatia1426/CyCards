package project.Game.dto;

import java.util.List;
import java.util.stream.Collectors;
import project.card.Card;

public class PlayerHandDto {
    private List<CardDto> cards;

    public PlayerHandDto(List<Card> handCards) {
        this.cards = handCards.stream()
                .map(card -> new CardDto(card)) // Use simpler CardDto constructor here
                .collect(Collectors.toList());
    }

    public List<CardDto> getCards() { return cards; }
    public void setCards(List<CardDto> cards) { this.cards = cards; }
}