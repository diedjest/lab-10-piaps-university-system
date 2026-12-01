package ru.vsu.cs.uvarovdp.university;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Researcher extends Employee {
    private final String researchField;
    private final List<Institute> institutes;
    private final Map<Project, Participation> participations = new LinkedHashMap<>();

    public Researcher(String socialCode, String name, String email, String researchField, List<Institute> institutes) {
        super(socialCode, name, email);
        if (researchField.isBlank() || institutes.isEmpty()) {
            throw new IllegalArgumentException("Укажите область исследований и хотя бы одну кафедру.");
        }
        this.researchField = researchField;
        this.institutes = List.copyOf(institutes);
    }

    public String researchField() {
        return researchField;
    }

    public List<Institute> institutes() {
        return institutes;
    }

    public List<Participation> participations() {
        return List.copyOf(participations.values());
    }

    Participation setProjectHours(Project project, int hours) {
        Participation participation = new Participation(project, hours);
        participations.put(project, participation);
        return participation;
    }
}
