package project.websocket;

public class ChatMessage {
    private String sender;
    private String message;
    private Long gameId;
    private Long timestamp;

    // Constructor
    public ChatMessage() {
    }

    // Optional constructor with fields
    public ChatMessage(String sender, String message, Long gameId) {
        this.sender = sender;
        this.message = message;
        this.gameId = gameId;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and setters
    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}