package __ps_5.group_planner.expense.entity;

import __ps_5.group_planner.group.entity.TripGroup;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * One "sender owes receiver" record inside a group's expense manager.
 */
@Entity
@Getter
@Setter
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // username of the member who paid
    @Column(nullable = false, length = 100)
    private String sender;

    // username of the member who owes the sender
    @Column(nullable = false, length = 100)
    private String receiver;

    @Column(nullable = false)
    private double amount;

    // when the group is deleted, the database removes its expenses too
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TripGroup tripGroup;
}
