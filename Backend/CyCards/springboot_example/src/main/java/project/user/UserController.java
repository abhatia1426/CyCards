package project.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import project.websocket.HomeScreenServer;
import project.websocket.UserUpdateServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SecurityContextRepository securityContextRepository;

    @GetMapping({"", "/"})
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable int id) {
        User user = userRepository.findById(id)
                .orElse(null);
        if (user == null) {
            LOGGER.warn("User not found with ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/register")
    public ResponseEntity<?> signup(@RequestBody User user) {
        if (user == null || user.getUsername() == null || user.getEmail() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Missing required fields"));
        }
        User existingUsername = userRepository.findByUsername(user.getUsername());
        User existingEmail = userRepository.findByEmail(user.getEmail());
        if (existingUsername != null || existingEmail != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Username or email already exists"));
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(true);
        userRepository.save(user);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "success");
        response.put("userId", user.getId());
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("profileImage", user.getProfileImage());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest, HttpServletRequest request, HttpServletResponse httpServletResponse) {
        LOGGER.info("Received login request for username: {}", loginRequest.getUsername());
        try {
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(), loginRequest.getPassword());
            Authentication authentication = authenticationManager.authenticate(authToken);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            request.getSession().invalidate();
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

            LOGGER.info("Authentication successful for {}. SecurityContext explicitly saved to new session {}.", loginRequest.getUsername(), newSession.getId());

            User user = userRepository.findByUsername(authentication.getName());
            if (user == null) {
                LOGGER.error("Authenticated user not found in DB (should not happen): {}", authentication.getName());
                SecurityContextHolder.clearContext();
                newSession.invalidate();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Login processing error."));
            }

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
                LOGGER.warn("Failed to send login websocket update: {}", e.getMessage());
            }

            LOGGER.info("Login successful for: {}", user.getUsername());
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("message", "success");
            responseBody.put("username", user.getUsername());
            responseBody.put("email", user.getEmail());
            responseBody.put("userId", user.getId());
            responseBody.put("profileImage", user.getProfileImage());
            responseBody.put("badgeName", user.getBadgeName());
            responseBody.put("badgeNumber", user.getBadgeNumber());
            return ResponseEntity.ok(responseBody);

        } catch (BadCredentialsException e) {
            LOGGER.warn("Invalid credentials for: {}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "failure - invalid credentials"));
        } catch (AuthenticationException e) {
            LOGGER.warn("Authentication failed for {}: {}", loginRequest.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "failure - authentication error"));
        }
    }

    @PutMapping("/logout/{username}")
    public ResponseEntity<?> logoutUser(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }
        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "logout success"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable int id, @RequestBody User updatedUserFromRequest) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        User userToUpdate = userOptional.get();

        if (updatedUserFromRequest.getUsername() != null) {
            userToUpdate.setUsername(updatedUserFromRequest.getUsername());
        }
        if (updatedUserFromRequest.getEmail() != null) {
            userToUpdate.setEmail(updatedUserFromRequest.getEmail());
        }
        if (updatedUserFromRequest.getPassword() != null && !updatedUserFromRequest.getPassword().isEmpty()) {
            userToUpdate.setPassword(passwordEncoder.encode(updatedUserFromRequest.getPassword()));
        }
        if (updatedUserFromRequest.getProfileImage() != null) {
            userToUpdate.setProfileImage(updatedUserFromRequest.getProfileImage());
        }
        if (updatedUserFromRequest.getGamesWon() != null) {
            userToUpdate.setGamesWon(updatedUserFromRequest.getGamesWon());
        }
        if (updatedUserFromRequest.getBadgeNumber() != null) {
            userToUpdate.setBadgeNumber(updatedUserFromRequest.getBadgeNumber());
        }
        if (updatedUserFromRequest.getBadgeName() != null) {
            userToUpdate.setBadgeName(updatedUserFromRequest.getBadgeName());
        }
        if (updatedUserFromRequest.isActive() != null) {
            userToUpdate.setActive(updatedUserFromRequest.isActive());
        }

        // Preserve roles and other fields
        userRepository.save(userToUpdate);

        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("type", "USER_UPDATED");
        updatePayload.put("userId", userToUpdate.getId());
        updatePayload.put("username", userToUpdate.getUsername());
        updatePayload.put("email", userToUpdate.getEmail());
        updatePayload.put("profileImage", userToUpdate.getProfileImage());
        updatePayload.put("active", userToUpdate.isActive());
        updatePayload.put("badgeNumber", userToUpdate.getBadgeNumber());
        updatePayload.put("badgeName", userToUpdate.getBadgeName());

        try {
            String json = new ObjectMapper().writeValueAsString(updatePayload);
            UserUpdateServer.broadcastUpdate(json);
            HomeScreenServer.sendUpdateToUser(userToUpdate.getUsername(), json);
        } catch (Exception e) {
            LOGGER.warn("Failed to send websocket update: {}", e.getMessage());
        }

        return ResponseEntity.ok(Map.of("message", "success"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable int id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        User userToDelete = userOptional.get();

        // Prevent cascading deletes if roles are mapped with orphanRemoval = true
        if (userToDelete.getRoles() != null && !userToDelete.getRoles().isEmpty()) {
            userToDelete.getRoles().clear();
            userRepository.save(userToDelete);
        }

        userRepository.delete(userToDelete);

        return ResponseEntity.ok(Map.of("message", "success"));
    }



//    @PutMapping("/{id}")
//    public ResponseEntity<?> updateUser(@PathVariable int id, @RequestBody User updatedUserFromRequest) {
//        Optional<User> userOptional = userRepository.findById(id);
//        if (userOptional.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
//        }
//        User userToUpdate = userOptional.get();
//        if (updatedUserFromRequest.getUsername() != null) userToUpdate.setUsername(updatedUserFromRequest.getUsername());
//        if (updatedUserFromRequest.getEmail() != null) userToUpdate.setEmail(updatedUserFromRequest.getEmail());
//        if (updatedUserFromRequest.getPassword() != null && !updatedUserFromRequest.getPassword().isEmpty()) {
//            userToUpdate.setPassword(passwordEncoder.encode(updatedUserFromRequest.getPassword()));
//        }
//        if (updatedUserFromRequest.getProfileImage() != null) userToUpdate.setProfileImage(updatedUserFromRequest.getProfileImage());
//        if (updatedUserFromRequest.getGamesWon() != null) userToUpdate.setGamesWon(updatedUserFromRequest.getGamesWon());
//        if (updatedUserFromRequest.getBadgeNumber() != null) userToUpdate.setBadgeNumber(updatedUserFromRequest.getBadgeNumber());
//        if (updatedUserFromRequest.getBadgeName() != null) userToUpdate.setBadgeName(updatedUserFromRequest.getBadgeName());
//        userRepository.save(userToUpdate);
//        Map<String, Object> updatePayload = new HashMap<>();
//        updatePayload.put("type", "USER_UPDATED");
//        updatePayload.put("userId", userToUpdate.getId());
//        updatePayload.put("username", userToUpdate.getUsername());
//        updatePayload.put("email", userToUpdate.getEmail());
//        updatePayload.put("profileImage", userToUpdate.getProfileImage());
//        updatePayload.put("active", userToUpdate.isActive());
//        updatePayload.put("badgeNumber", userToUpdate.getBadgeNumber());
//        updatePayload.put("badgeName", userToUpdate.getBadgeName());
//        try {
//            String json = new ObjectMapper().writeValueAsString(updatePayload);
//            UserUpdateServer.broadcastUpdate(json);
//            HomeScreenServer.sendUpdateToUser(userToUpdate.getUsername(), json);
//        } catch (Exception e) {
//            LOGGER.warn("Failed to send websocket update: {}", e.getMessage());
//        }
//        return ResponseEntity.ok(Map.of("message", "success"));
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<?> deleteUser(@PathVariable int id) {
//        Optional<User> userOptional = userRepository.findById(id);
//        if (userOptional.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
//        }
//        User userToDelete = userOptional.get();
//        if (userToDelete.getRoles() != null) {
//            userToDelete.getRoles().clear();
//            userRepository.save(userToDelete);
//        }
//        userRepository.deleteById(id);
//        return ResponseEntity.ok(Map.of("message", "success"));
//    }

    @GetMapping("/username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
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
            if (user.getGamesWon() != null && user.getGamesWon() != lastWins) {
                rank = position;
                lastWins = user.getGamesWon();
            } else if (user.getGamesWon() == null && lastWins != -2) {
                rank = position;
                lastWins = -2;
            }
            Map<String, Object> dto = new HashMap<>();
            dto.put("username", user.getUsername());
            dto.put("gamesWon", user.getGamesWon() == null ? 0 : user.getGamesWon());
            dto.put("profileImage", user.getProfileImage());
            dto.put("rank", rank);
            leaderboard.add(dto);
            position++;
        }
        return leaderboard;
    }

    @GetMapping("/leaderboard/rank/{username}")
    public ResponseEntity<?> getUserRank(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }
        int userGamesWon = user.getGamesWon() == null ? -1 : user.getGamesWon();
        int higherRankCount = userRepository.countByGamesWonGreaterThan(userGamesWon);
        Map<String, Object> response = new HashMap<>();
        response.put("rank", higherRankCount + 1);
        response.put("username", user.getUsername());
        response.put("gamesWon", user.getGamesWon() == null ? 0 : user.getGamesWon());
        response.put("profileImage", user.getProfileImage());
        return ResponseEntity.ok(response);
    }
}