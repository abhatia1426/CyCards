package project.DiscardPileCard;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DiscardPileService {
    @Autowired
    private DiscardPileRepository discardPileRepository;

    public DiscardPile addToPile(DiscardPile card) {
        return discardPileRepository.save(card);
    }
}
