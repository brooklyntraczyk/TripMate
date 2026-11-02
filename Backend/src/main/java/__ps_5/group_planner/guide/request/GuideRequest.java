package __ps_5.group_planner.guide.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GuideRequest {
    @NotBlank
    @Size(max = 100)
    private String title;

    @Size(max = 10)
    private List<String> pictures;

    @Size(max = 2000)
    private String description;

    private List<String> guideUsers;

    @Size(max = 1000)
    private String activities;

    @Size(max = 255)
    private String location;

    @Size(max = 500)
    private String link;
}