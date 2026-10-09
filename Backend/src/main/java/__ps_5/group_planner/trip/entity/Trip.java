package __ps_5.group_planner.trip.entity;

import __ps_5.group_planner.group.entity.Group;
import __ps_5.group_planner.many_to_many_entities.AccountTrip;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private List<String> dates;
    private String tripName;
    private String maxPeople;
    private String description;
    private String isPrivate;
    private String inviteCode;
    private List<String> activities;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountTrip> accounts = new ArrayList<>();

    @OneToOne(mappedBy = "trip")
    private Group group;

    public void addAccountTrip(AccountTrip accountTrip) {
        this.accounts.add(accountTrip);
        accountTrip.setTrip(this);
    }
}
