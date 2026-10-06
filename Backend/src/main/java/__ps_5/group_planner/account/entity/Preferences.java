package __ps_5.group_planner.account.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Preferences {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "account_id", unique = true)
    private Account account;

    private String countries;
    private String usStates;
    private String groupSize;
    private String budget;
    private String gender;
    private String season;
    private String time;
    private String dogs;
    private String age;
    private String activities;
}