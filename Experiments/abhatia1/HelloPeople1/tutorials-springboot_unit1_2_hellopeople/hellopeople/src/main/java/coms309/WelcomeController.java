package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * Simple Hello World Controller to display the string returned
 *
 * @author Vivek Bengre
 */

@RestController
class WelcomeController {



    @GetMapping("/welcome")
    public String welcome(@RequestParam(name = "name", defaultValue = "Guest") String name) {
        return "Hello, " + name + "! Welcome to COMS 309";
    }



    @GetMapping("/quote")
    public String randomQuote(){
        String[] quotes = {
                "The only way to do great work is to love what you do. -Steve Jobs",
                "Procrastination is the assassination of your destination - TikTok",
                "Believe you can and you're halfway there. -Theodore Roosevelt"

        };
        Random random = new Random();
        return quotes[random.nextInt(quotes.length)];

    }
    



}
