package __ps_5.group_planner.trip.mapper;

import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TripMapper {
    Trip toEntity(CreateTripRequest request);
    TripDto toDto(Trip trip);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE) // skip nulls
    void updateEntityFromRequest(UpdateTripRequest request, @MappingTarget Trip trip);
}
