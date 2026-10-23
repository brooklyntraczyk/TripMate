package __ps_5.group_planner.chat.dto;

import lombok.Data;

@Data
public class MessageDto {
    private Long messageId;
    private Long chatId;
    private Long senderId;
    private String username;
    private String content;
    private String timestamp;
}