package __ps_5.group_planner.ai.request;

import __ps_5.group_planner.itinerary.request.CreateItineraryItemRequest;

public record AddItineraryItemToolRequest(
        Long tripId,
        String username,
        CreateItineraryItemRequest item
) {}