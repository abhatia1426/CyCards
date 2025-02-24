package project.Users;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger LOGGER = Logger.getLogger(UserController.class.getName());

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/signup")
    public String signup(@RequestBody User user) {
        LOGGER.info("Received signup request: " + user);
        if (user == null || user.getUsername() == null || user.getEmail() == null || user.getPassword() == null) {
            LOGGER.warning("Invalid user data");
            return failure;
        }
        try {
            LOGGER.info("Checking for existing username: " + user.getUsername());
            User existingByUsername = userRepository.findByUsername(user.getUsername());
            LOGGER.info("Checking for existing email: " + user.getEmail());
            User existingByEmail = userRepository.findByEmail(user.getEmail());

            if (existingByUsername != null || existingByEmail != null) {
                LOGGER.info("Username or email already exists");
                return "{\"message\":\"Username or email already exists\"}";
            }
            LOGGER.info("Encoding password and saving user");
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);
            LOGGER.info("User saved successfully");
            return success;
        } catch (Exception e) {
            LOGGER.severe("Error during signup: " + e.getMessage());
            throw e;
        }
    }

    @PostMapping("/login")
    public String login(@RequestBody User loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername());
        if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return failure;
        }
        return success;
    }
}
