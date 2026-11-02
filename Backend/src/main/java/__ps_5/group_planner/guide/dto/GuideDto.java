package __ps_5.group_planner.guide.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GuideDto {
    private Long id;
    private String title;
    private List<String> pictures;
    private String description;
    private List<String> guideUsers;
    private String activities;
    private String location;
    private String link;
}