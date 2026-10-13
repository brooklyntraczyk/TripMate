package __ps_5.group_planner.trip.entity;

import __ps_5.group_planner.group.entity.TripGroup;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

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

    @OneToOne(mappedBy = "trip")
    private TripGroup tripGroup;
}
