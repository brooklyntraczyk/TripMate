package __ps_5.group_planner.account.dto;

import lombok.Data;

@Data
public class PreferencesDto {
    private Long id;
    private Long accountId;
    private String countries;
    private String usStates;
    private String groupSize;
    private String budget;
    private String gender;
    private String season;
    private String time;
    private String dogs;
    private String age;
    private String activities;
}