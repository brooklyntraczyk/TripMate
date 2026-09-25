package __ps_5.group_planner.trip.dto;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.many_to_many_entities.AccountTrip;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TripDto {
    private String location;
    private List<Date> dates;
    private String tripName;
    private int maxPeople;
    private String description;
    private boolean isPrivate;
    private String inviteCode;
    private List<String> activities;
    private byte[] groupPicture;
    private List<AccountTrip> accounts;
}
