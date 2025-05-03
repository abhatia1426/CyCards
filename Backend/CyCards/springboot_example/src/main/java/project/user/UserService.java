package project.user;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.Optional;
//
//@Service
public class UserService {
}

//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    @Autowired
//    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
//        this.userRepository = userRepository;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    public Optional<User> getUserByUsername(String username) {
//        return userRepository.findByUsername(username);
//    }
//
//    public boolean isUsernameTaken(String username) {
//        return userRepository.existsByUsername(username);
//    }
//
//    public boolean isEmailTaken(String email) {
//        return userRepository.existsByEmail(email);
//    }
//
//    @Transactional
//    public User registerUser(User user) {
//        if (isUsernameTaken(user.getUsername())) {
//            throw new UsernameTakenException("Username already taken: " + user.getUsername());
//        }
//        if (isEmailTaken(user.getEmail())) {
//            throw new EmailTakenException("Email already in use: " + user.getEmail());
//        }
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//        user.setActive(true);
//        return userRepository.save(user);
//    }
//
//}
//
//class UsernameTakenException extends RuntimeException {
//    public UsernameTakenException(String message) { super(message); }
//}
//
//class EmailTakenException extends RuntimeException {
//    public EmailTakenException(String message) { super(message); }
//}