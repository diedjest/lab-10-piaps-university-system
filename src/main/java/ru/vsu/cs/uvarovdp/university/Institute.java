package ru.vsu.cs.uvarovdp.university;

public class Institute {
    private final String name;
    private final String address;

    public Institute(String name, String address) {
        if (name.isBlank() || address.isBlank()) {
            throw new IllegalArgumentException("Укажите название и адрес кафедры.");
        }
        this.name = name;
        this.address = address;
    }

    public String name() {
        return name;
    }

    public String address() {
        return address;
    }
}
