package __ps_5.group_planner.ai.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}
