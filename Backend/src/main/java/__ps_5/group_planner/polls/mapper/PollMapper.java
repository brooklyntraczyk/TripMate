package __ps_5.group_planner.polls.mapper;

import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.entity.Poll;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface PollMapper {
    Poll toEntity(CreatePollRequest request);
    PollDto toDto(Poll poll);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdatePollRequest request, @MappingTarget Poll poll);
}
