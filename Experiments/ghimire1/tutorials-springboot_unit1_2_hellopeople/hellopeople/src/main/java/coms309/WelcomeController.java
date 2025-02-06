package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to the Spring Boot application!";
    }

    @GetMapping("/greetings")
    public String customGreeting() {
        return "How are you doing today!";
    }
}
