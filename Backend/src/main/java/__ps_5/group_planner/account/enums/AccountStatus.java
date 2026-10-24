package __ps_5.group_planner.account.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum AccountStatus {
    ACTIVE("ACTIVE"),
    SUSPENDED("SUSPENDED");

    private String label;

    AccountStatus(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() { return label; }
}