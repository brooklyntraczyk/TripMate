package __ps_5.group_planner.polls.request;

import lombok.Data;

@Data
public class CreatePollRequest {
    private String question;
    private String description;
}
