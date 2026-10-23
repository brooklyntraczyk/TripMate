package __ps_5.group_planner.chat.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ChatType {
    DIRECT("DIRECT"),
    GROUP("GROUP");

    private String label;

    ChatType(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() { return label; }
}