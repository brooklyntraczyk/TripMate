package __ps_5.group_planner.many_to_many_entities;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.group.entity.Group;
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
public class AccountGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @Column
    private LocalDateTime joinedAt = LocalDateTime.now();
}
