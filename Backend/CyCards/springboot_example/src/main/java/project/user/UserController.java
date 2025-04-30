package project.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger LOGGER = Logger.getLogger(UserController.class.getName());

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    // Change return type to ResponseEntity<Object>
    public ResponseEntity<Object> registerUser(@RequestBody User user) {
        if (user == null || user.getUsername() == null || user.getEmail() == null || user.getPassword() == null) {
            LOGGER.warning("Invalid registration data received.");
            // Map<String, String> fits within Object
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid user data provided."));
        }
        try {
            LOGGER.info("Attempting registration for username: " + user.getUsername());
            User registeredUser = userService.registerUser(user);
            registeredUser.setPassword(null);
            LOGGER.info("Registration successful for username: " + registeredUser.getUsername());
            // User fits within Object
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
        } catch (UsernameTakenException | EmailTakenException e) {
            LOGGER.log(Level.WARNING, "Registration failed: " + e.getMessage());
            // Map<String, String> fits within Object
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during registration for " + user.getUsername(), e);
            // Map<String, String> fits within Object
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "An unexpected error occurred during registration."));
        }
    }

    @PostMapping("/login")
    // Change return type to ResponseEntity<Object>
    public ResponseEntity<Object> loginUser(@RequestBody LoginRequest loginRequest) {
        if (loginRequest == null || loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            LOGGER.warning("Invalid login data received.");
            // Map<String, String> fits within Object
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required."));
        }
        try {
            LOGGER.info("Attempting login for username: " + loginRequest.getUsername());
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found after successful authentication - unexpected state"));

            user.setPassword(null);

            LOGGER.info("Login successful for username: " + loginRequest.getUsername());
            // User fits within Object
            return ResponseEntity.ok(user);

        } catch (AuthenticationException e) {
            LOGGER.log(Level.WARNING, "Login failed for username: " + loginRequest.getUsername() + " - " + e.getMessage());
            // Map<String, String> fits within Object
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid username or password"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during login for " + loginRequest.getUsername(), e);
            // Map<String, String> fits within Object
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "An unexpected error occurred during login."));
        }
    }

    @GetMapping("/me")
    // Change return type to ResponseEntity<Object>
    public ResponseEntity<Object> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            LOGGER.warning("Attempt to access /me without authentication.");
            // Map<String, String> fits within Object
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Not authenticated"));
        }

        String username = authentication.getName();
        LOGGER.info("Fetching details for current user: " + username);
        return userRepository.findByUsername(username)
                .map(user -> {
                    user.setPassword(null);
                    // User fits within Object
                    return ResponseEntity.ok((Object)user); // Cast for clarity if needed, though usually implicit
                })
                .orElseGet(() -> {
                    LOGGER.severe("Authenticated user not found in repository: " + username + " - unexpected state");
                    // Map<String, String> fits within Object
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User details not found"));
                });
    }
}