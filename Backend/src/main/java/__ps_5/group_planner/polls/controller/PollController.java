package __ps_5.group_planner.polls.controller;

import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import __ps_5.group_planner.polls.service.PollService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/poll")
@Tag(name = "poll controller", description = "Endpoints for managing polls")
public class PollController {
    private final PollService pollService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getPollById(@PathVariable Long id) {
        try {
            PollDto dto = pollService.getPollById(id);
            return ResponseEntity.ok(new ApiResponse("Poll was found successfully", dto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllPolls() {
        List<PollDto> dtos = pollService.getAllPolls();
        return ResponseEntity.ok(new ApiResponse("All polls successfully found", dtos));
    }

    @PostMapping("/{id}")
    public ResponseEntity<ApiResponse> createPoll(@PathVariable Long id, @RequestBody CreatePollRequest request) {
        try {
            Long pollId = pollService.createPoll(id, request);
            return ResponseEntity.ok(new ApiResponse("Poll was successfully created", pollId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updatePoll(@PathVariable Long id, @RequestBody UpdatePollRequest request) {
        try {
            pollService.updatePoll(id, request);
            return ResponseEntity.ok(new ApiResponse("Poll was successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deletePoll(@PathVariable Long id) {
        try {
            pollService.deletePoll(id);
            return ResponseEntity.ok(new ApiResponse("Poll was successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

}
