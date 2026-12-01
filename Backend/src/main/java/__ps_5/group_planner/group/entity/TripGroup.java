package __ps_5.group_planner.group.entity;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.polls.entity.Poll;
import __ps_5.group_planner.trip.entity.Trip;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class TripGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ownerId;

    @NotBlank(message = "Please provide a group name")
    @Column(nullable = false)
    private String groupName;

    private int numOfMembers;

    private int maxMembers;

    private String status;

    @Column(nullable = false)
    private String createdAt;

    private boolean isPrivate;

    @Column(unique = true)
    private String inviteCode;

    @Lob
    private byte[] groupPicture;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account owner;

    @OneToMany(mappedBy = "tripGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountTripGroup> accounts = new ArrayList<>();

    @OneToMany(mappedBy = "tripGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Trip> trips;

    @OneToMany(mappedBy = "tripGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Poll> polls = new ArrayList<>();

    public void addAccountTripGroup(AccountTripGroup accountTripGroup) {
        this.accounts.add(accountTripGroup);
        accountTripGroup.setTripGroup(this);
    }

    public void incrementNumOfMembers() {
        this.numOfMembers++;
    }

    public void decrementNumOfMembers() {
        if (this.numOfMembers > 0) {
            this.numOfMembers--;
        }
    }
}
