package __ps_5.group_planner.guide.entity;

import __ps_5.group_planner.account.entity.Account;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "guides")
@Getter
@Setter
@NoArgsConstructor
public class Guide {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @ElementCollection
    @CollectionTable(name = "guide_pictures", joinColumns = @JoinColumn(name = "guide_id"))
    @Lob
    @Column(name = "picture")
    private List<String> pictures = new ArrayList<>();

    @Column(length = 2000)
    private String description;

    @ManyToMany
    @JoinTable(name = "guide_users",
            joinColumns = @JoinColumn(name = "guide_id"),
            inverseJoinColumns = @JoinColumn(name = "account_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = "account_id"))
    private List<Account> guideUsers = new ArrayList<>();

    @Column(length = 1000)
    private String activities;

    @Column(length = 255)
    private String location;

    @Column(length = 500)
    private String link;
}