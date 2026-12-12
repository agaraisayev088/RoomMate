package com.roommate.entity;

public enum Role {
    STUDENT("Tələbə"),
    OWNER("Ev sahibi");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
