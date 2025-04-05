package project.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean isUsernameTaken(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean isEmailTaken(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public User registerUser(User user) {
        if (isUsernameTaken(user.getUsername())) {
            throw new UsernameTakenException("Username already taken: " + user.getUsername());
        }
        if (isEmailTaken(user.getEmail())) {
            throw new EmailTakenException("Email already in use: " + user.getEmail());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public boolean authenticateUser(String username, String rawPassword) {
        Optional<User> userOpt = getUserByUsername(username);
        return userOpt.map(user ->
                user.isActive() && passwordEncoder.matches(rawPassword, user.getPassword())
        ).orElse(false);
    }

    @Transactional
    public Optional<User> updateUser(Long id, User updatedUser) {
        return userRepository.findById(id).map(existingUser -> {
            if (updatedUser.getUsername() != null
                    && !updatedUser.getUsername().equals(existingUser.getUsername())
                    && isUsernameTaken(updatedUser.getUsername())) {
                throw new UsernameTakenException("Username already taken: " + updatedUser.getUsername());
            }
            if (updatedUser.getEmail() != null
                    && !updatedUser.getEmail().equals(existingUser.getEmail())
                    && isEmailTaken(updatedUser.getEmail())) {
                throw new EmailTakenException("Email already in use: " + updatedUser.getEmail());
            }
            if (updatedUser.getUsername() != null) {
                existingUser.setUsername(updatedUser.getUsername());
            }
            if (updatedUser.getEmail() != null) {
                existingUser.setEmail(updatedUser.getEmail());
            }
            if (updatedUser.getPassword() != null) {
                existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }
            if (updatedUser.getRoles() != null) {
                existingUser.setRoles(updatedUser.getRoles());
            }
            return userRepository.save(existingUser);
        });
    }

    @Transactional
    public boolean deactivateUser(Long id) {
        return userRepository.findById(id).map(user -> {
            user.setActive(false);
            userRepository.save(user);
            return true;
        }).orElse(false);
    }

    @Transactional
    public boolean activateUser(Long id) {
        return userRepository.findById(id).map(user -> {
            user.setActive(true);
            userRepository.save(user);
            return true;
        }).orElse(false);
    }

    @Transactional
    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional
    public void updateUserStats(Long userId, boolean won) {
        userRepository.findById(userId).ifPresent(user -> {
            user.incrementGamesPlayed();
            if (won) {
                user.incrementGamesWon();
            }
            userRepository.save(user);
        });
    }

    public List<User> getActiveUsers() {
        return userRepository.findByActiveTrue();
    }

    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRolesContaining(role);
    }
}

// Custom exceptions for better error handling
class UsernameTakenException extends RuntimeException {
    public UsernameTakenException(String message) {
        super(message);
    }
}

class EmailTakenException extends RuntimeException {
    public EmailTakenException(String message) {
        super(message);
    }
}