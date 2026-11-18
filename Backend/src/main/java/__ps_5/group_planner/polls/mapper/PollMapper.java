package __ps_5.group_planner.polls.mapper;

import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.dto.PollOptionDto;
import __ps_5.group_planner.polls.entity.Poll;
import __ps_5.group_planner.polls.entity.PollOption;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PollMapper {
    Poll toEntity(CreatePollRequest request);

    @Mapping(source = "tripGroup.id", target = "tripGroupId")
    PollDto toDto(Poll poll);

    @Mapping(target = "voteCount", expression = "java(pollOption.getVotes() != null ? pollOption.getVotes().size() : 0L)")
    PollOptionDto toOptionDto(PollOption pollOption);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdatePollRequest request, @MappingTarget Poll poll);
}