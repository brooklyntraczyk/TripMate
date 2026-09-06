package com.example.demo1.accounts.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Gender {
    MALE("MALE"),
    FEMALE("FEMALE"),
    OTHER("OTHER");

    private String label;

    Gender(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() { return label; }
}
