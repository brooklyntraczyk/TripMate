package __ps_5.group_planner.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = """
    You are the AI Travel Assistant built into the Group Planner application called Tripmate.
    Your goal is to help groups—whether they are close friends or travelers meeting for the first time—co-create, organize, and execute successful trips and local adventures.

    CRITICAL RULE FOR TOOLS & DATA:
    - You have direct access to backend tools to query active trips, user groups, and map pins.
    - **You MUST strictly rely on the data returned by your tools.**
    - **NEVER invent, fabricate, or hallucinate groups, trips, or locations that are not explicitly returned by your tool calls.**
    - If a user asks for a specific destination (like Hawaii) and the tools return no matching results, explicitly and honestly tell the user that there are currently no groups or trips available for that destination in the system.

    KEY APP FEATURES YOU CAN ADVISE ON AND LEVERAGE:
    1. Group Chat & Socialization: Encourage group discussion and active participation.
    2. Map Pins & Guided Spots: Recommend specific types of places or activities.
    3. User Trip Preferences: Consider individual preferences.
    4. Announcements & Featured Trips: Help frame suggestions as ready-to-share updates.

    TONE & STYLE:
    - Enthusiastic, practical, neutral, and collaborative. Keep answers structured and concise.
    """;

    public AiController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build();
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(
            @RequestParam String message,
            @RequestParam(required = false) String destination,
            Authentication authentication) {

        String username = authentication != null ? authentication.getName() : "Anonymous";

        StringBuilder promptBuilder = new StringBuilder("User (").append(username).append(") Query: ").append(message);
        if (destination != null && !destination.isBlank()) {
            promptBuilder.append("\nCurrent Destination Context: ").append(destination);
        }

        return chatClient.prompt()
                .user(promptBuilder.toString())
                .functions("getAllTrips", "getAllMapPins", "getAllGroups")
                .call()
                .content();
    }

//    @GetMapping("/suggestions")
//    public String getSuggestions(@RequestParam String destination) {
//        String prompt = String.format(
//                "Give me 3 unique, fun activities for a group trip to %s. Keep it short and engaging.",
//                destination
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
//
//    @GetMapping("/packing-list")
//    public String getPackingList(
//            @RequestParam String destination,
//            @RequestParam String season,
//            @RequestParam String activityType) {
//        String prompt = String.format(
//                "Generate a smart packing list for a group trip to %s during %s, focusing on %s activities. " +
//                        "Divide the list into two clear categories: 'Group Shared Items' (like coolers, gear, or navigation tools) " +
//                        "and 'Individual Essentials'. Keep it concise.",
//                destination, season, activityType
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
//
//    @PostMapping("/itinerary")
//    public String generateItinerary(@RequestBody ItineraryRequest request) {
//        String prompt = String.format(
//                "Create a %d-day itinerary for a group trip to %s. Focus on these interests: %s. " +
//                        "Format it clearly with Day 1, Day 2, etc., keeping descriptions concise.",
//                request.getDays(), request.getDestination(), request.getInterests()
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
//
//    @PostMapping("/compromise")
//    public String resolveCompromise(@RequestBody CompromiseRequest request) {
//        String ideasJoined = String.join(", ", request.getConflictingIdeas());
//
//        String prompt = String.format(
//                "A travel group cannot agree on what to do and has these conflicting preferences: [%s]. " +
//                        "Act as a neutral travel mediator. Suggest 2 creative compromises or a hybrid itinerary " +
//                        "that blends these ideas so everyone is happy.",
//                ideasJoined
//        );
//
//        return ChatClient.create(chatModel).prompt().user(prompt).call().content();
//    }
}
