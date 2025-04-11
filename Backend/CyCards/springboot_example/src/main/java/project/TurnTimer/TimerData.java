package project.TurnTimer;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.Duration;

@Entity
@Table(name = "table_timer")
public class TimerData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private LocalDateTime turnStartTime;
    private LocalDateTime turnEndTime;
    private Long turnDurationsSeconds;

    public TimerData() {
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

    public Duration getTurnDuration() {
        if (turnStartTime != null && turnEndTime != null) {
            return Duration.between(turnStartTime, turnEndTime);
        }
        return Duration.ZERO;
    }

    public void setTurnDurationSeconds(Long turnDurationSeconds) {
        this.turnDurationsSeconds = turnDurationSeconds;
    }

}
