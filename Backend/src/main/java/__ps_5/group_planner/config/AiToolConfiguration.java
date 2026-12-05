package __ps_5.group_planner.config;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.ai.request.AddItineraryItemToolRequest;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.itinerary.dto.ItineraryItemDto;
import __ps_5.group_planner.itinerary.service.ItineraryService;
import __ps_5.group_planner.map_pins.dto.MapPinDto;
import __ps_5.group_planner.map_pins.service.MapPinService;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.service.TripService;
import jakarta.persistence.EntityNotFoundException;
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
    private final ItineraryService itineraryService;
    private final AccountRepository accountRepository;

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

    @Bean
    @Description("Add a single activity to an existing trip itinerary for a user. Requires tripId, username, and item (title, date as MM-dd-yyyy, time as HH:mm, location, optional description).")
    public Function<AddItineraryItemToolRequest, ItineraryItemDto> addItineraryItem() {
        return req -> {
            Account account = accountRepository.findByUsername(req.username())
                    .orElseThrow(() -> new EntityNotFoundException("Account with username " + req.username() + " was not found"));

            return itineraryService.createItineraryItem(
                    req.tripId(),
                    account.getId(),
                    account.getUsername(),
                    req.item()
            );
        };
    }
}