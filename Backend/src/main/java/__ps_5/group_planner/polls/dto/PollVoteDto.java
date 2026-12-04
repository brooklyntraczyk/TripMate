package __ps_5.group_planner.polls.dto;

import lombok.Data;

@Data
public class PollVoteDto {
    private Long id;
    private Long voterId;
    private String voterUsername;
}
