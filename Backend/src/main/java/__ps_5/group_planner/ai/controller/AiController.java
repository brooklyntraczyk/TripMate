package __ps_5.group_planner.ai.controller;

import __ps_5.group_planner.ai.request.CompromiseRequest;
import __ps_5.group_planner.ai.request.ItineraryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AiController {
    private final ChatModel chatModel;

    @GetMapping("/suggestions")
    public String getSuggestions(@RequestParam String destination) {
        String prompt = String.format(
                "Give me 3 unique, fun activities for a group trip to %s. Keep it short and engaging.",
                destination
        );

        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
    }

    @GetMapping("/packing-list")
    public String getPackingList(
            @RequestParam String destination,
            @RequestParam String season,
            @RequestParam String activityType) {

        String prompt = String.format(
                "Generate a smart packing list for a group trip to %s during %s, focusing on %s activities. " +
                        "Divide the list into two clear categories: 'Group Shared Items' (like coolers, gear, or navigation tools) " +
                        "and 'Individual Essentials'. Keep it concise.",
                destination, season, activityType
        );

        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
    }

    @PostMapping("/itinerary")
    public String generateItinerary(@RequestBody ItineraryRequest request) {
        String prompt = String.format(
                "Create a %d-day itinerary for a group trip to %s. Focus on these interests: %s. " +
                        "Format it clearly with Day 1, Day 2, etc., keeping descriptions concise.",
                request.getDays(), request.getDestination(), request.getInterests()
        );

        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
    }

    @PostMapping("/compromise")
    public String resolveCompromise(@RequestBody CompromiseRequest request) {
        String ideasJoined = String.join(", ", request.getConflictingIdeas());

        String prompt = String.format(
                "A travel group cannot agree on what to do and has these conflicting preferences: [%s]. " +
                        "Act as a neutral travel mediator. Suggest 2 creative compromises or a hybrid itinerary " +
                        "that blends these ideas so everyone is happy.",
                ideasJoined
        );

        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
    }
}
