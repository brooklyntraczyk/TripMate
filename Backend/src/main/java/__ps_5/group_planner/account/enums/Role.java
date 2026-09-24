package __ps_5.group_planner.account.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Role {
    USER("USER"),
    ADMIN("ADMIN"),
    PLANNER("PLANNER");

    private String label;

    Role(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() { return label; }
}
