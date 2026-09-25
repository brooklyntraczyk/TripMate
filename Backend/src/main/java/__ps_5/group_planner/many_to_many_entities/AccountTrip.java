package __ps_5.group_planner.many_to_many_entities;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.trip.entity.Trip;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * This class is primarily responsible for a flexible Many-To-Many relationship
 * between the entities Account and Trip.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class AccountTrip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column
    private LocalDateTime joinedAt = LocalDateTime.now();

    public AccountTrip(Account account, Trip trip) {
        this.account = account;
        this.trip = trip;
    }
}
