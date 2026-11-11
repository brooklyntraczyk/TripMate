package __ps_5.group_planner.ai.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAiChatMessageRequest {
    @NotBlank
    private String message;
    private String destination;
}
