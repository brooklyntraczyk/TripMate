package __ps_5.group_planner.trip.dto;

import lombok.Data;

import java.util.List;

@Data
public class TripDto {
    private Long id;
    private String location;
    private List<String> dates;
    private String tripName;
    private String maxPeople;
    private String description;
    private String isPrivate;
    private String inviteCode;
    private boolean featured;
    private List<String> activities;
}
