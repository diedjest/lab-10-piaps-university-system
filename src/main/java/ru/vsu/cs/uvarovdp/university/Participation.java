package ru.vsu.cs.uvarovdp.university;

import java.util.Objects;

public class Participation {
    private final Project project;
    private final int hours;

    public Participation(Project project, int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Количество часов должно быть положительным.");
        }
        this.project = Objects.requireNonNull(project);
        this.hours = hours;
    }

    public Project project() {
        return project;
    }

    public int hours() {
        return hours;
    }
}
