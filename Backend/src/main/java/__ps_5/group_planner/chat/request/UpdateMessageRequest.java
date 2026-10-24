package __ps_5.group_planner.chat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateMessageRequest {
    @NotBlank(message = "content is required")
    @Size(max = 2000, message = "content must be 2000 characters or less")
    private String content;
}