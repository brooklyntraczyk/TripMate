package __ps_5.group_planner.account.entity;

import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Gender;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.ai.entity.AiChatMessage;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.map_pins.entity.MapPin;
import __ps_5.group_planner.polls.entity.Poll;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "email is required")
    @Email(message = "Please provide a valid email address")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "username is required")
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank(message = "password is required")
    @Column(nullable = false)
    private String password;

    private Role role;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(20) default 'ACTIVE'")
    private AccountStatus status = AccountStatus.ACTIVE;

    private Gender gender;

    private String dob;

    private String age;

    private String bioDescription;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^\\+?[1-9]\\d{1,14}$",
            message = "Phone number must be a valid E.164 format (e.g., +1234567890)"
    )
    @Column(nullable = false)
    private String phoneNumber;

    private List<String> activities;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountTripGroup> trips = new ArrayList<>();

    @OneToMany(mappedBy = "creator", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MapPin> mapPins;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AiChatMessage> messages;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Poll> polls = new ArrayList<>();

    public void addAccountGroup(AccountTripGroup accountTripGroup) {
        this.trips.add(accountTripGroup);
        accountTripGroup.setAccount(this);
    }
}
