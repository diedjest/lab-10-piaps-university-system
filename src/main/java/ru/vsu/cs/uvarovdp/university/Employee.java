package ru.vsu.cs.uvarovdp.university;

public abstract class Employee {
    private final String socialCode;
    private final String name;
    private final String email;

    protected Employee(String socialCode, String name, String email) {
        if (socialCode.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException("Укажите социальный код и имя.");
        }
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Укажите корректный электронный адрес.");
        }
        this.socialCode = socialCode;
        this.name = name;
        this.email = email;
    }

    public String socialCode() {
        return socialCode;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }
}
