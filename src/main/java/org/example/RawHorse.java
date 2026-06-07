package org.example;

import java.sql.Date;
import java.time.LocalDate;

public record RawHorse(
    String name,
    LocalDate date,
    int age,
    String sex
) {

    public RawHorse(String name, Date date, int age, String sex) {
        this(name, date.toLocalDate(), age, sex);
    }
}
