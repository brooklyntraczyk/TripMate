package __ps_5.group_planner.chat.dto;

import __ps_5.group_planner.chat.enums.ChatType;
import lombok.Data;

import java.util.List;

@Data
public class ChatDto {
    private Long id;
    private ChatType type;
    private String name;
    private Long groupId;
    private List<String> participants;
}