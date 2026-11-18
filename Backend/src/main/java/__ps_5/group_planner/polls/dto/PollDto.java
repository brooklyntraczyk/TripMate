package __ps_5.group_planner.polls.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PollDto {
    private Long id;
    private String question;
    private String description;
    private LocalDateTime createdAt;
    private Long tripGroupId;
    private List<PollOptionDto> options;
}
