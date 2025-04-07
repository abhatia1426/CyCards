package project.TurnTimer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class TimerData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String username;
    private String password;
    private LocalDateTime turnStartTime; // new field for turn start time
    private LocalDateTime turnEndTime;   // new field for turn end time

    // Constructors
    public TimerData() {}

    public TimerData(String email, String username, String password) {
        this.email = email;
        this.username = username;
        this.password = password;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getTurnStartTime() {
        return turnStartTime;
    }

    public void setTurnStartTime(LocalDateTime turnStartTime) {
        this.turnStartTime = turnStartTime;
    }

    public LocalDateTime getTurnEndTime() {
        return turnEndTime;
    }

    public void setTurnEndTime(LocalDateTime turnEndTime) {
        this.turnEndTime = turnEndTime;
    }
}
