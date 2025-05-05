package project.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import project.websocket.HomeScreenServer;
import project.websocket.UserUpdateServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/*\

Websocket Server for the AdminScreen

 */

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger LOGGER = Logger.getLogger(UserController.class.getName());

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // GET all users
    @GetMapping({"", "/"})
    public List<User> getAllUsers() {
        LOGGER.info("Fetching all users");
        return userRepository.findAll();
    }

    // GET user by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable int id) {
        LOGGER.info("Fetching user with ID: " + id);
        User user = userRepository.findById(id);
        if (user == null) {
            LOGGER.warning("User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }
        user.setPassword(null); // hide password
        return ResponseEntity.ok(user);
    }

    // POST /signup
    @PostMapping("/register")
    public ResponseEntity<?> signup(@RequestBody User user) {
        LOGGER.info("Received signup request for username: " + user.getUsername());

        if (user == null || user.getUsername() == null || user.getEmail() == null || user.getPassword() == null) {
            LOGGER.warning("Missing required fields");
            return ResponseEntity.badRequest().body(Map.of("message", "Missing required fields"));
        }

        User existingUsername = userRepository.findByUsername(user.getUsername());
        User existingEmail = userRepository.findByEmail(user.getEmail());

        if (existingUsername != null || existingEmail != null) {
            LOGGER.warning("Username or email already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Username or email already exists"));
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        LOGGER.info("User registered successfully");

        // Include ID + data for frontend SharedPreferences
        Map<String, Object> response = new HashMap<>();
        response.put("message", "success");
        response.put("userId", user.getId());
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("profileImage", user.getProfileImage());


        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    // POST /login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        LOGGER.info("Received login request for username: " + loginRequest.getUsername());

        User user = userRepository.findByUsername(loginRequest.getUsername());
        if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            LOGGER.warning("Invalid credentials for: " + loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "failure"));
        }

        // sets user as active
        user.setActive(true);
        userRepository.save(user);

        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("type", "USER_UPDATED");
        updatePayload.put("userId", user.getId());
        updatePayload.put("username", user.getUsername());
        updatePayload.put("email", user.getEmail());
        updatePayload.put("profileImage", user.getProfileImage());
        updatePayload.put("active", true);

        try {
            String json = new ObjectMapper().writeValueAsString(updatePayload);
            UserUpdateServer.broadcastUpdate(json);
        } catch (Exception e) {
            LOGGER.warning("Failed to send login websocket update: " + e.getMessage());
        }


        LOGGER.info("Login successful for: " + user.getUsername());
        Map<String, Object> response = new HashMap<>();
        response.put("message", "success");
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("userId", user.getId());
        response.put("profileImage", user.getProfileImage());
        String badgeName = user.getBadgeName();
        response.put("badgeName", badgeName);
        response.put("customBadgeName", badgeName);
        response.put("badgeNumber", user.getBadgeNumber());



        return ResponseEntity.ok(response);
    }

// PUT /logout/{username}
    @PutMapping("/logout/{username}")
    public ResponseEntity<?> logoutUser(@PathVariable String username) {
        LOGGER.info("Logging out user @" + username);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }

        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "logout success"));
    }


    // PUT /{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable int id, @RequestBody User updatedUser) {
        LOGGER.info("Updating user with ID: " + id);

        User user = userRepository.findById(id);
        if (user == null) {
            LOGGER.warning("User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        if (updatedUser.getUsername() != null) user.setUsername(updatedUser.getUsername());
        if (updatedUser.getEmail() != null) user.setEmail(updatedUser.getEmail());
        if (updatedUser.getPassword() != null) user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        if (updatedUser.getProfileImage() != null) user.setProfileImage(updatedUser.getProfileImage());
        if (updatedUser.getGamesWon() != null) user.setGamesWon(updatedUser.getGamesWon());

        LOGGER.info("Incoming badge name: " + updatedUser.getBadgeName());
        if (updatedUser.getBadgeNumber() != null) user.setBadgeNumber(updatedUser.getBadgeNumber());
        if (updatedUser.getBadgeName() != null) user.setBadgeName(updatedUser.getBadgeName());
        user.setActive(updatedUser.isActive());

        userRepository.save(user);
        LOGGER.info("User updated");

        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("type", "USER_UPDATED");
        updatePayload.put("userId", user.getId());
        updatePayload.put("username", user.getUsername());
        updatePayload.put("email", user.getEmail());
        updatePayload.put("profileImage", user.getProfileImage());
        updatePayload.put("active", user.isActive());
        updatePayload.put("badgeNumber", user.getBadgeNumber());
        updatePayload.put("badgeName", user.getBadgeName());

        try {
            String json = new ObjectMapper().writeValueAsString(updatePayload);
            UserUpdateServer.broadcastUpdate(json);
            HomeScreenServer.sendUpdateToUser(user.getUsername(), json);
        } catch (Exception e) {
            LOGGER.warning("Failed to send websocket update: " + e.getMessage());
        }

        return ResponseEntity.ok(Map.of("message", "success"));
    }


//    // PUT /{id}
//    @PutMapping("/{id}")
//    public ResponseEntity<?> updateUser(@PathVariable int id, @RequestBody User updatedUser) {
//        LOGGER.info("Updating user with ID: " + id);
//
//        User user = userRepository.findById(id);
//        if (user == null) {
//            LOGGER.warning("User not found");
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
//        }
//
//        if (updatedUser.getUsername() != null) user.setUsername(updatedUser.getUsername());
//        if (updatedUser.getEmail() != null) user.setEmail(updatedUser.getEmail());
//        if (updatedUser.getPassword() != null) user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
//        if (updatedUser.getProfileImage() != null) user.setProfileImage(updatedUser.getProfileImage());
//        if (updatedUser.getGamesWon() != null) user.setGamesWon(updatedUser.getGamesWon());
//        user.setActive(updatedUser.isActive());
//
//
//        userRepository.save(user);
//        LOGGER.info("User updated");
//
//        Map<String, Object> updatePayload = new HashMap<>();
//        updatePayload.put("type", "USER_UPDATED");
//        updatePayload.put("userId", user.getId());
//        updatePayload.put("username", user.getUsername());
//        updatePayload.put("email", user.getEmail());
//        updatePayload.put("profileImage", user.getProfileImage());
//        updatePayload.put("active", user.isActive());
//
//
//        try {
//            String json = new ObjectMapper().writeValueAsString(updatePayload);
//            UserUpdateServer.broadcastUpdate(json);
//            HomeScreenServer.sendUpdateToUser(user.getUsername(), json);
//        } catch (Exception e) {
//            LOGGER.warning("Failed to send websocket update: " + e.getMessage());
//        }
//
//        return ResponseEntity.ok(Map.of("message", "success"));
//    }

    // DELETE /{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable int id) {
        LOGGER.info("Deleting user with ID: " + id);

        User user = userRepository.findById(id);
        if (user == null) {
            LOGGER.warning("User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        // Clear the user_roles first to prevent FK constraint violation
        user.getRoles().clear();
        userRepository.save(user);  // persist the cleared roles

        userRepository.deleteById(id);
        LOGGER.info("User deleted");
        return ResponseEntity.ok(Map.of("message", "success"));
    }

    // GET user by username
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        LOGGER.info("Fetching user @" + username);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            LOGGER.warning("User not found: " + username);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("profileImage", user.getProfileImage());
        response.put("gamesWon", user.getGamesWon());
        response.put("badgeNumber", user.getBadgeNumber());
        response.put("badgeName", user.getBadgeName());

        return ResponseEntity.ok(response);
    }



    @GetMapping("/leaderboard/top5")
    public List<Map<String, Object>> getTop5Leaderboard() {
        List<User> topUsers = userRepository.findTop5ByOrderByGamesWonDesc();

        List<Map<String, Object>> leaderboard = new ArrayList<>();
        int lastWins = -1;
        int rank = 0;
        int position = 1;

        for (User user : topUsers) {
            if (user.getGamesWon() != lastWins) {
                rank = position;
                lastWins = user.getGamesWon();
            }

            Map<String, Object> dto = new HashMap<>();
            dto.put("username", user.getUsername());
            dto.put("gamesWon", user.getGamesWon());
            dto.put("profileImage", user.getProfileImage());
            dto.put("rank", rank); 

            leaderboard.add(dto);
            position++;
        }

        return leaderboard;
    }


    @GetMapping("/leaderboard/rank/{username}")
    public ResponseEntity<?> getUserRank(@PathVariable String username) {
        LOGGER.info("Calculating rank for @" + username);
        User user = userRepository.findByUsername(username);

        if (user == null) {
            LOGGER.warning("User not found for rank calculation: " + username);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }

        // Count how many users have more wins
        int higherRankCount = userRepository.countByGamesWonGreaterThan(user.getGamesWon());

        Map<String, Object> response = new HashMap<>();
        response.put("rank", higherRankCount + 1); // Rank is 1-indexed
        response.put("username", user.getUsername());
        response.put("gamesWon", user.getGamesWon());
        response.put("profileImage", user.getProfileImage());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/updateBadgeLetters/{username}")
    public ResponseEntity<?> updateBadgeLetters(@PathVariable String username, @RequestBody Map<String, String> body) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        String customBadgeName = body.get("customBadgeLetters");
        if (customBadgeName != null && customBadgeName.length() == 3) {
            user.setBadgeName(customBadgeName);   // store custom letters (EX - "ISU")
            user.setBadgeNumber(1);               // custom badge is always 1
            userRepository.save(user);
            return ResponseEntity.ok("Custom badge updated");
        }

        return ResponseEntity.badRequest().body("Invalid badge letters");
    }

}

