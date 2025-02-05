package coms309;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple Hello World Controller to display the string returned
 *
 * @author Vivek Bengre
 */
@SpringBootApplication
@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }


    @GetMapping("/welcomeWithNames")
    public String welcome(@RequestParam(value = "firstName", defaultValue = "Guest") String firstName,
                          @RequestParam(value = "lastName", defaultValue = "") String lastName) {
        return "Hello, " + firstName + " " + lastName + "!";
    }
}
