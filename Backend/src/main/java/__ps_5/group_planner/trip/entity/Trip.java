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

    @Column(nullable = false)
    private String location;
    private List<String> dates;
    @Column(nullable = false)
    private String tripName;
    private String maxPeople;
    private String description;
    @Column(nullable = false)
    private String isPrivate;
    private boolean featured;
    private List<String> activities;

    @ManyToOne
    @JoinColumn(name = "trip_group_id")
    private TripGroup tripGroup;
}
