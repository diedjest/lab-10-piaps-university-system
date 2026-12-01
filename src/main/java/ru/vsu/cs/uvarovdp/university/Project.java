package ru.vsu.cs.uvarovdp.university;

import java.time.LocalDate;

public class Project {
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Project(String name, LocalDate startDate, LocalDate endDate) {
        if (name.isBlank() || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Укажите название и корректный период проекта.");
        }
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String name() {
        return name;
    }

    public LocalDate startDate() {
        return startDate;
    }

    public LocalDate endDate() {
        return endDate;
    }
}
