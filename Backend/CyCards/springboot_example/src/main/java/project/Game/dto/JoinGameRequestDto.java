package project.Game.dto;

public class JoinGameRequestDto {
    private String invitationCode;

    public JoinGameRequestDto() {
    }

    public JoinGameRequestDto(String invitationCode) {
        this.invitationCode = invitationCode;
    }

    public String getInvitationCode() {
        return invitationCode;
    }

    public void setInvitationCode(String invitationCode) {
        this.invitationCode = invitationCode;
    }
}