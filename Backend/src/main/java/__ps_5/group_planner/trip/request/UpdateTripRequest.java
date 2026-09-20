package __ps_5.group_planner.trip.request;

import __ps_5.group_planner.account.entity.Account;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class UpdateTripRequest {
    private String location;
    private List<Date> dates;
    private String tripName;
    private int maxPeople;
    private String description;
    private boolean isPrivate;
    private String inviteCode;
    private List<String> activities;
    private byte[] groupPicture;
    private List<Account> accounts;
}
