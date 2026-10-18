package __ps_5.group_planner.annoucements.request;

import lombok.Data;

@Data
public class UpdateAnnouncementRequest {
    private Long id;
    private String title;
    private String content;
}
