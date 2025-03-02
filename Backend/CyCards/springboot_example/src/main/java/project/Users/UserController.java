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

    @GetMapping // Maps to /api/users
    public List<User> getAllUsers() {
        LOGGER.info("Fetching all users (no path)");
        return userRepository.findAll();
    }

    @GetMapping("/")
    public List<User> getAllUsersWithSlash() {
        LOGGER.info("Fetching all users (with slash)");
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable int id) {
        LOGGER.info("Fetching user with ID: " + id);
        User user = userRepository.findById(id);
        if (user == null) {
            LOGGER.warning("User with ID " + id + " not found");
            throw new RuntimeException("User not found");
        }
        return user;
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
        LOGGER.info("Received login request for username: " + loginRequest.getUsername());
        User user = userRepository.findByUsername(loginRequest.getUsername());
        if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            LOGGER.warning("Login failed for username: " + loginRequest.getUsername());
            return failure;
        }
        LOGGER.info("Login successful for username: " + loginRequest.getUsername());
        return success;
    }

    @PutMapping("/{id}")
    public String updateUser(@PathVariable int id, @RequestBody User updatedUser){
        LOGGER.info("Attempting to update user with ID: " + id);
        User user = userRepository.findById(id);
        if(user == null){
            LOGGER.warning ("User with Id " + id + " not found for update");
            return failure;
        }
        if(updatedUser.getUsername() != null){
            user.setUsername(updatedUser.getUsername());
        }
        if(updatedUser.getEmail() != null){
            user.setEmail(updatedUser.getEmail());
        }
        if(updatedUser.getPassword() != null){
            user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }
        userRepository.save(user);
        LOGGER.info("User with ID " + id + " updated successfully");
        return success;
    }

    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable int id) {
        LOGGER.info("Attempting to delete user with ID: " + id);
        User user = userRepository.findById(id);
        if (user == null) {
            LOGGER.warning("User with ID " + id + " not found for deletion");
            return failure;
        }
        userRepository.deleteById(id);
        LOGGER.info("User with ID " + id + " deleted successfully");
        return success;
    }
}