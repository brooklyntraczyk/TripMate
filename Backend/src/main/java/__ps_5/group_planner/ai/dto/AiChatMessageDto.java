package __ps_5.group_planner.ai.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AiChatMessageDto {
    private Long id;
    private String username;
    private String userMessage;
    private String aiMessage;
    private LocalDateTime timestamp;
}
