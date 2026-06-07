package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.ItemProcessor;

public class HorseProcessor implements ItemProcessor<RawHorse, Horse> {

    private static final Logger LOG = LoggerFactory.getLogger(HorseProcessor.class);

    private Horse previous;

    @Override
    public Horse process(RawHorse item) {
        var horse = Horse.parse(
            item.name(), item.date(), item.age(), guessGender(item.sex())
        );

        if (previous != null
            && previous.name().equals(horse.name())
            && previous.country().equals(horse.country())
        ) {
            int diff = previous.birthYear() - horse.birthYear();
            if (diff == 0) {
                return null;
            } else if (diff == -1 || diff == 1) {
                LOG.warn("{} ({}) {} {}",
                    horse.name(), horse.country(),
                    previous.birthYear(), horse.birthYear());
            }
        }

        this.previous = horse;
        return horse;
    }

    private static String guessGender(String value) {
        return switch (value) {
            case "C", "G", "H", "R" -> "XY";
            case "F", "M" -> "XX";
            default -> {
                LOG.warn("Unknown gender value: {}", value);
                yield null;
            }
        };
    }
}
