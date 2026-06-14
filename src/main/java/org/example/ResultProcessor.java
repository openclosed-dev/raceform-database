package org.example;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.ItemProcessor;

public class ResultProcessor implements ItemProcessor<RawResult, Runner> {

    @SuppressWarnings("unused")
    private static final Logger LOG = LoggerFactory.getLogger(ResultProcessor.class);

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");
    private static final Pattern DIGITS = Pattern.compile("\\d+");

    private RawResult previous;
    private Race race;

    @Override
    public Runner process(RawResult item) {

        if (!item.isInSameRace(this.previous)) {
            this.race = createRace(item);
        }

        this.previous = item;

        return createRunner(this.race, item);
    }

    private static Race createRace(RawResult item) {
        var raceClass = parseClass(item.clazz());
        var course = Racecourse.parse(item.course());
        return new Race(
            UUID.randomUUID(),
            fixRacecourse(course, item.date(), item.type()),
            item.date(),
            LocalTime.parse(item.off(), TIME_FORMATTER),
            item.name(),
            item.type(),
            raceClass,
            fixPattern(raceClass, item.pattern()),
            item.dist(),
            item.going(),
            item.ran()
        );
    }

    private static Runner createRunner(Race race, RawResult item) {
        Integer order = null;
        String reason = "";

        if (DIGITS.matcher(item.pos()).matches()) {
            int value = Integer.parseInt(item.pos());
            if (value > 0) {
                order = value;
            }
        } else {
            reason = item.pos();
        }

        return new Runner(
            race,
            Horse.parse(item.horse(), race.date(), item.age()),
            toInt(item.num()),
            toInt(item.draw()),
            order,
            reason,
            item.jockey(),
            item.trainer(),
            item.age(),
            item.sex()
        );
    }

    private static Integer toInt(BigDecimal value) {
        return value != null ? value.intValue() : null;
    }

    private static Integer parseClass(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return Integer.parseInt(value.substring(6));
    }

    private static String fixPattern(Integer clazz, String pattern) {
        if (clazz != null && clazz.intValue() > 1) {
            return null;
        }
        return pattern;
    }

    private static final LocalDate ASCOT_JUMP_SEASON_START_2025 = LocalDate.of(2025, 11, 01);

    private static Racecourse fixRacecourse(Racecourse course, LocalDate date, String type) {
        if (course.equals(Racecourse.ASCOT_GB) && "Flat".equals(type)
            && date.getYear() == 2025
            && !date.isBefore(ASCOT_JUMP_SEASON_START_2025)) {
            return Racecourse.ASCOT_AUS;
        }
        return course;
    }
}

