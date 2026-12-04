package __ps_5.group_planner.itinerary.entity;

import __ps_5.group_planner.trip.entity.Trip;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
public class ItineraryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(name = "activity_date", nullable = false)
    private LocalDate date;

    @Column(name = "activity_time", nullable = false)
    private LocalTime time;

    @Column(nullable = false, length = 200)
    private String location;

    @Column(length = 1000)
    private String description;

    // username of the member who added the activity
    private String createdBy;

    // when the trip is deleted (directly or through its group), the database removes its itinerary too
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Trip trip;
}