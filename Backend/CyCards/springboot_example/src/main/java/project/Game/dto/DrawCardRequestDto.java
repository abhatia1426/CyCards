package project.Game.dto;

public class DrawCardRequestDto {
    private String invitationCode; // or gameId, ensure consistency

    public DrawCardRequestDto() {
    }

    public String getInvitationCode() { return invitationCode; }
    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
}