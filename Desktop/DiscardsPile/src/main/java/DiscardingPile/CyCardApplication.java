package DiscardingPile;

import DiscardingPile.DiscardPile;
import DiscardingPile.DiscardPileRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootApplication
public class CyCardApplication {

    public static void main(String[] args) {
        SpringApplication.run(CyCardApplication.class, args);
        System.out.println("Cycards Application Started");
    }

    // Seed database with example discard pile
    CommandLineRunner initDatabase(DiscardPileRepository discardPileRepository) {
        return args -> {
            DiscardPile pile1 = new DiscardPile(1L);
            DiscardPile pile2 = new DiscardPile(2L);

            pile1.setCards(List.of("Card A", "Card B", "Card C"));
            pile2.setCards(List.of("Card X", "Card Y"));

            pile1.setLastUpdated(LocalDateTime.now());
            pile2.setLastUpdated(LocalDateTime.now());

            discardPileRepository.save(pile1);
            discardPileRepository.save(pile2);

            System.out.println("Sample discard piles saved.");
        };
    }
}
