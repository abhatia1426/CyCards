package project.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import project.websocket.UserUpdateServer;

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

        LOGGER.info("Login successful for: " + user.getUsername());
        Map<String, Object> response = new HashMap<>();
        response.put("message", "success");
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("userId", user.getId());

        return ResponseEntity.ok(response);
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

        userRepository.save(user);
        LOGGER.info("User updated");

        // Add to the bottom of updateUser()
        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("type", "USER_UPDATED");
        updatePayload.put("userId", user.getId());
        updatePayload.put("username", user.getUsername());
        updatePayload.put("email", user.getEmail());

        try {
            String json = new ObjectMapper().writeValueAsString(updatePayload);
            UserUpdateServer.broadcastUpdate(json);
        } catch (Exception e) {
            LOGGER.warning("Failed to send websocket update: " + e.getMessage());
        }

        return ResponseEntity.ok(Map.of("message", "success"));
    }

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

//    @DeleteMapping("/{id}")
//    public ResponseEntity<?> deleteUser(@PathVariable int id) {
//        LOGGER.info("Deleting user with ID: " + id);
//
//        User user = userRepository.findById(id);
//        if (user == null) {
//            LOGGER.warning("User not found");
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
//        }
//
//        userRepository.deleteById(id);
//        LOGGER.info("User deleted");
//        return ResponseEntity.ok(Map.of("message", "success"));
//    }


}
