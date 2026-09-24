package __ps_5.group_planner.account.enums;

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
