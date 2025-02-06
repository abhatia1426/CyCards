package coms309;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Random;

@SpringBootApplication
public class RandomNumberGenerator {
    public static void main(String args[]){
        SpringApplication.run(RandomNumberGenerator.class, args);

        Random random = new Random();
        int min = 1;
        int max = 100;
        int randomNumber = random.nextInt(max - min + 1) + min;
        System.out.print("Random Number: " + randomNumber);
    }
}
