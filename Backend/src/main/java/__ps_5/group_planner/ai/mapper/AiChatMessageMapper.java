package __ps_5.group_planner.ai.mapper;

import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.entity.AiChatMessage;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AiChatMessageMapper {
    @Mapping(source = "message", target = "userMessage")
    AiChatMessage toEntity(CreateAiChatMessageRequest request);

    AiChatMessageDto toDto(AiChatMessage aiChatMessage);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(source = "message", target = "userMessage")
    void updateEntityFromRequest(UpdateAiChatMessageRequest request, @MappingTarget AiChatMessage aiChatMessage);
}
