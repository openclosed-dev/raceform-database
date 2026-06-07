package org.example;

import java.util.Objects;

public record Racecourse(
    String name,
    String country
) {

    public Racecourse {
        Objects.requireNonNull(name);
        name = name.trim();
    }

    public static Racecourse parse(String text) {
        return RacecourseParser.parse(text);
    }

    public boolean isSameAs(Racecourse other) {
        if (!name.equals(other.name)) {
            return false;
        }
        if (country == null && other.country != null) {
            return false;
        }
        return country.equals(other.country);
    }
}
