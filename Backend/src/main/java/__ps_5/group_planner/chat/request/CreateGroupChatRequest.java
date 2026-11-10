package __ps_5.group_planner.chat.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateGroupChatRequest {
    @NotBlank(message = "name is required")
    @Size(max = 100, message = "name must be 100 characters or less")
    private String name;

    @NotEmpty(message = "at least one username is required")
    private List<String> usernames;
}