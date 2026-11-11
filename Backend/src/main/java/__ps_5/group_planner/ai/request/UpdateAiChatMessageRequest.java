package __ps_5.group_planner.ai.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAiChatMessageRequest {
    private String userMessage;
    private String destination;
}
