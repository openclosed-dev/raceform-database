package org.example;

import java.util.HashSet;
import java.util.Set;

import org.springframework.batch.infrastructure.item.ItemProcessor;

public class RacecourseProcessor implements ItemProcessor<String, Racecourse> {

    private final Set<Racecourse> courses = new HashSet<>();

    @Override
    public Racecourse process(String item) {
        var course = Racecourse.parse(item);
        if (course.country() == null) {
            return null;
        }
        if (courses.contains(course)) {
            return null;
        }
        this.courses.add(course);
        return course;
    }
}
