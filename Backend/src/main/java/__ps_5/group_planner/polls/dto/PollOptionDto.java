package __ps_5.group_planner.polls.dto;

import lombok.Data;

@Data
public class PollOptionDto {
    private Long id;
    private String optionText;
    private long voteCount;
}
