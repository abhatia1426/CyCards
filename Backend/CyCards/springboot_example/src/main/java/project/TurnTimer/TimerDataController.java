package project.TurnTimer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/timerdata")
public class TimerDataController {

    private final TimerDataRepository timerDataRepository;

    @Autowired
    public TimerDataController(TimerDataRepository timerDataRepository) {
        this.timerDataRepository = timerDataRepository;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody TimerData timerDat) {
        try {
            if (timerDataRepository.existsByEmail(timerDat.getEmail())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
            }

            if (timerDataRepository.existsByUsername(timerDat.getUsername())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already Exists");
            }

            TimerData savedTimerDat = timerDataRepository.save(timerDat);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTimerDat);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error during signup: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/start-turn")
    public ResponseEntity<?> startTurn(@PathVariable Long id) {
        try {
            TimerData user = timerDataRepository.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
            }

            user.setTurnStartTime(LocalDateTime.now());
            timerDataRepository.save(user);

            return ResponseEntity.ok("Turn started for user " + user.getUsername());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error starting turn: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/end-turn")
    public ResponseEntity<?> endTurn(@PathVariable Long id) {
        try {
            TimerData user = timerDataRepository.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
            }

            if (user.getTurnStartTime() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Turn has not started yet.");
            }

            user.setTurnEndTime(LocalDateTime.now());
            timerDataRepository.save(user);

            return ResponseEntity.ok("Turn ended for user " + user.getUsername());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error ending turn: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/average-turn-time")
    public ResponseEntity<?> getAverageTurnTime(@PathVariable Long id) {
        try {
            TimerData user = timerDataRepository.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
            }

            if (user.getTurnStartTime() == null || user.getTurnEndTime() == null) {
                return ResponseEntity.ok("No turns recorded for this user.");
            }

            long turnDurationInSeconds = java.time.Duration.between(user.getTurnStartTime(), user.getTurnEndTime()).getSeconds();

            return ResponseEntity.ok("Average turn time: " + turnDurationInSeconds + " seconds");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error calculating average turn time: " + e.getMessage());
        }
    }
}
