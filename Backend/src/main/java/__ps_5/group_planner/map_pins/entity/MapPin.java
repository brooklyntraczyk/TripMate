package __ps_5.group_planner.map_pins.entity;

import __ps_5.group_planner.account.entity.Account;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class MapPin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private double latitude;

    @NotNull
    private double longitude;

    private String title;
    private String description;
    private String category;

    @Lob
    private byte[] locationPicture;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account creator;
}
