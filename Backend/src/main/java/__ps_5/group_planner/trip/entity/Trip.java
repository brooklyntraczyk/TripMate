package __ps_5.group_planner.trip.entity;

import __ps_5.group_planner.many_to_many_entities.AccountTrip;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

// Trip entity

@Entity
@Getter
@Setter
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private List<Date> dates;
    private String tripName;
    private int maxPeople;
    private String description;
    private boolean isPrivate;
    private String inviteCode;

    @Lob
    private byte[] groupPicture;

    @ManyToMany
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountTrip> accounts;

    private List<String> activities;
}
