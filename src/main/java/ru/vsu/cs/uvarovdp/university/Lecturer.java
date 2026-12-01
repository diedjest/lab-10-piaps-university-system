package ru.vsu.cs.uvarovdp.university;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Lecturer extends Researcher {
    private final Set<Course> courses = new LinkedHashSet<>();

    public Lecturer(String socialCode, String name, String email, String researchField,
                    List<Institute> institutes, Course firstCourse) {
        super(socialCode, name, email, researchField, institutes);
        courses.add(Objects.requireNonNull(firstCourse));
    }

    public List<Course> courses() {
        return List.copyOf(courses);
    }

    void assignCourse(Course course) {
        if (!courses.add(course)) {
            throw new IllegalArgumentException("Этот курс уже назначен преподавателю.");
        }
    }
}
