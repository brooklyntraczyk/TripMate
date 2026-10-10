package __ps_5.group_planner.group.entity;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.many_to_many_entities.AccountGroup;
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
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String groupName;

    private int numOfMembers;

    @Lob
    private byte[] groupPicture;

    @OneToMany(mappedBy = "account_id", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountGroup> accounts = new ArrayList<>();

    @OneToOne
    @JoinColumn(name = "trip_id", unique = true)
    private Trip trip;

    public void addAccountGroup(AccountGroup accountGroup) {
        this.accounts.add(accountGroup);
        accountGroup.setGroup(this);
    }
}
