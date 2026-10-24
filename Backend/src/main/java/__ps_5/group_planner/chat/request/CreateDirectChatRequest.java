package __ps_5.group_planner.chat.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDirectChatRequest {
    @NotBlank(message = "username is required")
    private String username;
}