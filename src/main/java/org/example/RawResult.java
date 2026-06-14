package org.example;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RawResult(
    // race
    LocalDate date,
    String course,
    int id,
    String off,
    String name,
    String type,
    String clazz,
    String pattern,
    String ratingBand,
    String ageBand,
    String sexRest,
    String dist,
    String going,
    int ran,

    // runner
    BigDecimal num,
    String pos,
    BigDecimal draw,
    String horse,
    int age,
    String sex,
    String jockey,
    String trainer
) {

    public boolean isInSameRace(RawResult other) {
        if (other == null) {
            return false;
        }
        return this.date.equals(other.date)
            && this.course.equals(other.course)
            && this.id == other.id;
    }
}
