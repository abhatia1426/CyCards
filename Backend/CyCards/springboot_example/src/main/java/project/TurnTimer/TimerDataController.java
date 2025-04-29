package project.TurnTimer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/timerdata")
public class TimerDataController {

    private final TimerDataRepository timerDataRepository;

    @Autowired
    public TimerDataController(TimerDataRepository timerDataRepository) {
        this.timerDataRepository = timerDataRepository;
    }

    @PostMapping("/create")
    public ResponseEntity<?> create() {
        try {
            if (timerDataRepository.count() > 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("TimerData already exists.");
            }

            TimerData newTimer = new TimerData();
            timerDataRepository.save(newTimer);
            return ResponseEntity.status(HttpStatus.CREATED).body("TimerData created.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error during creation: " + e.getMessage());
        }
    }

    @PostMapping("/start-turn")
    public ResponseEntity<?> startTurn() {
        try {
            Optional<TimerData> optionalData = timerDataRepository.findAll().stream().findFirst();
            if (optionalData.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("TimerData not found.");
            }

            TimerData timerData = optionalData.get();
            timerData.setTurnStartTime(LocalDateTime.now());
            timerDataRepository.save(timerData);

            return ResponseEntity.ok("Turn has started.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error starting turn: " + e.getMessage());
        }
    }

    @PostMapping("/end-turn")
    public ResponseEntity<?> endTurn() {
        try {
            Optional<TimerData> optionalData = timerDataRepository.findAll().stream().findFirst();
            if (optionalData.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("TimerData not found.");
            }

            TimerData timerData = optionalData.get();
            if (timerData.getTurnStartTime() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Turn has not started yet.");
            }

            // Set end time
            timerData.setTurnEndTime(LocalDateTime.now());

            Duration duration = Duration.between(timerData.getTurnStartTime(), timerData.getTurnEndTime());
            timerData.setTurnDurationSeconds(duration.getSeconds());

            // Save to DB
            timerDataRepository.save(timerData);

            return ResponseEntity.ok("Turn has ended.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error ending turn: " + e.getMessage());
        }
    }


    @GetMapping("/turn-duration")
    public ResponseEntity<?> getTurnDuration() {
        try {
            Optional<TimerData> optionalData = timerDataRepository.findAll().stream().findFirst();
            if (optionalData.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("TimerData not found.");
            }

            TimerData timerData = optionalData.get();
            if (timerData.getTurnStartTime() == null || timerData.getTurnEndTime() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Turn has not started and ended properly.");
            }

            Duration duration = timerData.getTurnDuration();
            return ResponseEntity.ok("Turn duration: " + duration.toMinutesPart() + "m " + duration.toSecondsPart() + "s");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error retrieving turn duration: " + e.getMessage());
        }
    }
}