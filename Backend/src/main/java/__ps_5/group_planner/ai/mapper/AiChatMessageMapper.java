package __ps_5.group_planner.ai.mapper;

import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.entity.AiChatMessage;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface AiChatMessageMapper {
    AiChatMessage toEntity(CreateAiChatMessageRequest request);
    AiChatMessageDto toDto(AiChatMessage aiChatMessage);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateAiChatMessageRequest request, @MappingTarget AiChatMessage aiChatMessage);
}
