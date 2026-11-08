package __ps_5.group_planner.config;

import __ps_5.group_planner.admin.service.AdminService;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.map_pins.dto.MapPinDto;
import __ps_5.group_planner.map_pins.service.MapPinService;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.List;
import java.util.function.Function;

@Configuration
@RequiredArgsConstructor
public class AiToolConfiguration {
    private final TripService tripService;
    private final MapPinService mapPinService;
    private final TripGroupService tripGroupService;

    @Bean
    @Description("Get a list of all active trips and their details")
    public Function<Void, List<TripDto>> getAllTrips() {
        return unused -> tripService.getAllTrips();
    }

    @Bean
    @Description("Get all map pins and guide-placed spots for locations")
    public Function<Void, List<MapPinDto>> getAllMapPins() {
        return unused -> mapPinService.getAllPins();
    }

    @Bean
    @Description("Get all travel groups and user groups available in the application")
    public Function<Void, List<TripGroupDto>> getAllGroups() {
        return unused -> tripGroupService.getAllGroups();
    }
}