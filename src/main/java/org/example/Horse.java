package org.example;

import java.time.LocalDate;
import java.util.regex.Pattern;

public record Horse(
    String name,
    String country,
    int birthYear,
    String gender
) {

    private static final Pattern NAME_AND_COUNTRY = Pattern.compile(
        "([^(]+)\\((\\w+)\\)");

    public static Horse parse(String nameAndCountry, LocalDate date, int age) {
        return parse(nameAndCountry, date, age, null);
    }

    public static Horse parse(String nameAndCountry, LocalDate date, int age, String gender) {
        var m = NAME_AND_COUNTRY.matcher(nameAndCountry);
        if (!m.matches()) {
            throw new IllegalArgumentException("Invalid horse: " + nameAndCountry);
        }
        var name = m.group(1).trim();
        var country = m.group(2);
        var birthYear = guessBirthYear(date, age, country);
        return new Horse(name, country, birthYear, gender);
    }

    private static int guessBirthYear(LocalDate date, int age, String country) {
        int birthMonth = Country.findByCode(country).birthMonth();
        int baseYear = date.getYear() - age;
        if (date.getMonthValue() >= birthMonth) {
            return baseYear;
        } else {
            return baseYear - 1;
        }
    }
}
