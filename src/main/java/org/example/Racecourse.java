package org.example;

import java.util.Objects;

public record Racecourse(
    String name,
    String country
) {

    public static final Racecourse ASCOT_GB = new Racecourse("Ascot", "GB");
    public static final Racecourse ASCOT_AUS = new Racecourse("Ascot", "AUS");

    public Racecourse {
        Objects.requireNonNull(name);
        name = name.trim();
    }

    public static Racecourse parse(String text) {
        return RacecourseParser.parse(text);
    }
}
