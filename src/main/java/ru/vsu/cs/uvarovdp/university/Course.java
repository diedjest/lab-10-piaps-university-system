package ru.vsu.cs.uvarovdp.university;

public class Course {
    private final int id;
    private final String name;
    private final double weeklyHours;

    public Course(int id, String name, double weeklyHours) {
        if (id <= 0 || name.isBlank() || !Double.isFinite(weeklyHours) || weeklyHours <= 0) {
            throw new IllegalArgumentException("Укажите номер, название и положительную длительность курса.");
        }
        this.id = id;
        this.name = name;
        this.weeklyHours = weeklyHours;
    }

    public int id() {
        return id;
    }

    public String name() {
        return name;
    }

    public double weeklyHours() {
        return weeklyHours;
    }
}
