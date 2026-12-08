package __ps_5.group_planner.expense.entity;

import __ps_5.group_planner.group.entity.TripGroup;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * The budget and the running total of a group's expenses. There is one summary per group.
 * totalSpent follows the expenses automatically but members can also set it by hand.
 */
@Entity
@Getter
@Setter
public class ExpenseSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double groupBudget;

    @Column(nullable = false)
    private double totalSpent;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TripGroup tripGroup;
}
