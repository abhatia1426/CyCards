package project.Game.dto;

public class StartGameRequestDto {
    private String invitationCode; // Or gameId, be consistent

    public StartGameRequestDto() {}

    public StartGameRequestDto(String invitationCode) {
        this.invitationCode = invitationCode;
    }

    public String getInvitationCode() { return invitationCode; }
    public void setInvitationCode(String invitationCode) { this.invitationCode = invitationCode; }
}