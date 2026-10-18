package __ps_5.group_planner.annoucements.entity;

import __ps_5.group_planner.account.entity.Account;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Announcement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnore
    private Account creator;

    @PrePersist // right before insertion
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate // right before update
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
