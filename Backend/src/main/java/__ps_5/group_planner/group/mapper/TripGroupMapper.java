package __ps_5.group_planner.group.mapper;

import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TripGroupMapper {
    TripGroup toEntity(CreateTripGroupRequest request);
    TripGroupDto toDto(TripGroup tripGroup);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UpdateTripGroupRequest request, @MappingTarget TripGroup tripGroup);
}
