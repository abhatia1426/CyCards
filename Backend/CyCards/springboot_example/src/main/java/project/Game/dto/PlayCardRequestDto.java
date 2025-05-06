package project.Game.dto;

import project.card.CardColor;

public class PlayCardRequestDto {
    private String invitationCode; // or gameId
    private Long cardId;
    private CardColor chosenColor; // For Wild cards; can be null for other cards

    public PlayCardRequestDto() {
    }

    public String getInvitationCode() { return invitationCode; }
    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
    public Long getCardId() { return cardId; }
    public void setCardId(Long cardId) { this.cardId = cardId; }
    public CardColor getChosenColor() { return chosenColor; }
    public void setChosenColor(CardColor chosenColor) { this.chosenColor = chosenColor; }
}