package org.example;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

public record Race(
    UUID id,
    Racecourse racecourse,
    LocalDate date,
    LocalTime postTime,
    String name,
    String type,
    Integer raceClass,
    String level,
    String distance,
    String going,
    int runners
) {

    public Race {
        Objects.requireNonNull(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Race other = (Race) obj;
        return other.id.equals(other.id);
    }
}
