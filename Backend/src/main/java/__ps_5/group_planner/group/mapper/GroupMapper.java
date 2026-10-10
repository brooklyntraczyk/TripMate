package __ps_5.group_planner.group.mapper;

import __ps_5.group_planner.group.dto.GroupDto;
import __ps_5.group_planner.group.entity.Group;
import __ps_5.group_planner.group.request.CreateGroupRequest;
import __ps_5.group_planner.group.request.UpdateGroupRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    Group toEntity(CreateGroupRequest request);
    GroupDto toDto(Group group);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateGroupRequest request, @MappingTarget Group group);
}
