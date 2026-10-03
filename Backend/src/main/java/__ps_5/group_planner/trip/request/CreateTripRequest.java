package __ps_5.group_planner.trip.request;

import lombok.Data;

import java.util.List;

@Data
public class CreateTripRequest {
    private String location;
    private List<String> dates;
    private String tripName;
    private String maxPeople;
    private String description;
    private String isPrivate;
    private String inviteCode;
    private List<String> activities;
}
