package __ps_5.group_planner.account.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Role {
    USER("TRAVELER"),
    ADMIN("ADMIN"),
    PLANNER("GUIDE");

    private String label;

    Role(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() { return label; }
}
