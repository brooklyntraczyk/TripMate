package __ps_5.group_planner.itinerary.mapper;

import __ps_5.group_planner.itinerary.dto.ItineraryItemDto;
import __ps_5.group_planner.itinerary.entity.ItineraryItem;
import __ps_5.group_planner.itinerary.request.CreateItineraryItemRequest;
import __ps_5.group_planner.itinerary.request.UpdateItineraryItemRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ItineraryMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    ItineraryItem toEntity(CreateItineraryItemRequest request);

    @Mapping(source = "trip.id", target = "tripId")
    ItineraryItemDto toDto(ItineraryItem item);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE) // skip nulls
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateEntityFromRequest(UpdateItineraryItemRequest request, @MappingTarget ItineraryItem item);
}