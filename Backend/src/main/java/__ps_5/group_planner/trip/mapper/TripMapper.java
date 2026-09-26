package __ps_5.group_planner.trip.mapper;

import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TripMapper {
    Trip toEntity(CreateTripRequest request);
    TripDto toDto(Trip trip);
}
