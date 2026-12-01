package ru.vsu.cs.uvarovdp.university;

import java.util.List;
import java.util.Objects;

public class Faculty {
    private final String name;
    private final Employee dean;
    private final List<Institute> institutes;

    public Faculty(String name, Employee dean, List<Institute> institutes) {
        if (name.isBlank() || institutes.isEmpty()) {
            throw new IllegalArgumentException("Факультету нужны название и хотя бы одна кафедра.");
        }
        this.name = name;
        this.dean = Objects.requireNonNull(dean);
        this.institutes = List.copyOf(institutes);
    }

    public String name() {
        return name;
    }

    public Employee dean() {
        return dean;
    }

    public List<Institute> institutes() {
        return institutes;
    }
}
