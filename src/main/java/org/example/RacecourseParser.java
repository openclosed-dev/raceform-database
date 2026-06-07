package org.example;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class RacecourseParser {

    private static final Logger LOG = LoggerFactory.getLogger(RacecourseParser.class);

    private static final Set<String> COURSES_IN_UK = Set.of(
        "Aintree",
        "Ascot",
        "Ayr",
        "Bangor-on-Dee",
        "Bath",
        "Beverley",
        "Brighton",
        "Carlisle",
        "Cartmel",
        "Catterick",
        "Chelmsford",
        "Cheltenham",
        "Chepstow",
        "Chester",
        "Doncaster",
        "Epsom",
        "Exeter",
        "Fakenham",
        "Ffos Las",
        "Fontwell",
        "Goodwood",
        "Hamilton",
        "Haydock",
        "Hereford",
        "Hexham",
        "Huntingdon",
        "Kelso",
        "Kempton",
        "Leicester",
        "Lingfield",
        "Ludlow",
        "Market Rasen",
        "Musselburgh",
        "Newbury",
        "Newcastle",
        "Newmarket",
        "Newton Abbot",
        "Nottingham",
        "Perth",
        "Plumpton",
        "Pontefract",
        "Redcar",
        "Ripon",
        "Salisbury",
        "Sandown",
        "Sedgefield",
        "Southwell",
        "Stratford",
        "Taunton",
        "Thirsk",
        "Towcester",
        "Uttoxeter",
        "Warwick",
        "Wetherby",
        "Wincanton",
        "Windsor",
        "Wolverhampton",
        "Worcester",
        "Yarmouth",
        "York"
    );

    private static final Map<String, String> COURSE_MAP = Map.of(
        "Firenze", "ITY"
    );

    private static Set<String> KNOWN_WORDS = Set.of(
        "AW",
        "July",
        "Perth",
        "RH"
    );

    private static final Pattern NOTE = Pattern.compile("\\(\\w+\\)");
    private static final Pattern COUNTRY = Pattern.compile("[A-Z][A-Z][A-Z]?");

    static Racecourse parse(String s) {
        s = s.trim();

        if (COURSES_IN_UK.contains(s)) {
            return new Racecourse(s, "GB");
        } else if (COURSE_MAP.containsKey(s)) {
            return new Racecourse(s, COURSE_MAP.get(s));
        }

        String name = s;
        var notes = new ArrayList<String>();

        var m = NOTE.matcher(s);
        while (m.find()) {
            if (notes.isEmpty()) {
                name = s.substring(0, m.start()).trim();
            }
            var note = s.substring(m.start() + 1, m.end() - 1);
            notes.add(note);
        }

        if (notes.isEmpty()) {
            return new Racecourse(name, null);
        } else {
            if (notes.size() > 1) {
                if (notes.stream()
                    .limit(notes.size() - 1)
                    .anyMatch(note -> !KNOWN_WORDS.contains(note))) {
                    LOG.warn("Unknown words: {}", notes);
                }
            }
            var note = notes.getLast();
            return new Racecourse(name, convertCountry(note));
        }
    }

    private static String convertCountry(String value) {
        // all weather course
        if (value.equals("AW")) {
            return "GB";
        } else if (value.equals("Perth")) {
            return "AUS";
        }
        if (COUNTRY.matcher(value).matches()) {
            return value;
        } else {
            if (!KNOWN_WORDS.contains(value)) {
                LOG.warn("Skipped unknown word: {}", value);
            }
            return null;
        }
    }
}
