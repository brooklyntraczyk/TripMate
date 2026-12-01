package __ps_5.group_planner.polls.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.polls.dto.PollDto;
import __ps_5.group_planner.polls.dto.PollVoteDto;
import __ps_5.group_planner.polls.entity.PollOption;
import __ps_5.group_planner.polls.entity.PollVote;
import __ps_5.group_planner.polls.request.CreatePollRequest;
import __ps_5.group_planner.polls.request.UpdatePollRequest;
import __ps_5.group_planner.polls.service.PollService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/poll")
@Tag(name = "poll controller", description = "Endpoints for managing polls")
public class PollController {
    private final PollService pollService;

    @GetMapping("/{id}")
    @Operation(summary = "Get poll by ID", description = "Given a poll id, returns a poll")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Poll found",
                    content = @Content(schema = @Schema(implementation = PollDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll not found")
    })
    public ResponseEntity<ApiResponse> getPollById(@PathVariable Long id) {
        try {
            PollDto poll = pollService.getPollById(id);
            return ResponseEntity.ok(new ApiResponse("Poll successfully found", poll));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    @Operation(summary = "Get all polls", description = "Gets all polls in database")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "All polls found",
                    content = @Content(schema = @Schema(implementation = PollDto.class, type = "array"))
            )
    })
    public ResponseEntity<ApiResponse> getAllPolls() {
        List<PollDto> polls = pollService.getAllPolls();
        return ResponseEntity.ok(new ApiResponse("All polls were found", polls));
    }

    @GetMapping("/group/{groupId}")
    @Operation(summary = "Get all polls by group ID", description = "Given a group ID, returns all polls with that group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Group polls found",
                    content = @Content(schema = @Schema(implementation = PollDto.class, type = "array"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<ApiResponse> getPollsByGroupId(@PathVariable Long groupId) {
        try {
            List<PollDto> polls = pollService.getPollsByGroupId(groupId);
            return ResponseEntity.ok(new ApiResponse("Polls for group " + groupId + " were found", polls));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/group/{groupId}")
    @Operation(summary = "Create a poll", description = "Given a poll request body and group id, create a poll owned by the current user for that group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Poll created",
                    content = @Content(schema = @Schema(type = "integer", format = "int64", description = "Created Poll ID"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account or Group not found")
    })
    public ResponseEntity<ApiResponse> createPoll(
            @PathVariable Long groupId,
            @Valid @RequestBody CreatePollRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            Long pollId = pollService.createPoll(currentUser.getId(), groupId, request);
            return ResponseEntity.ok(new ApiResponse("Poll successfully created", pollId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a poll", description = "Given a poll ID and update request, update the poll")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Poll updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll not found")
    })
    public ResponseEntity<ApiResponse> updatePoll(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePollRequest request) {
        try {
            pollService.updatePoll(id, request);
            return ResponseEntity.ok(new ApiResponse("Poll with id " + id + " was successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a poll", description = "Given a poll ID, delete the poll and its cascading options/votes")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Poll deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll not found")
    })
    public ResponseEntity<ApiResponse> deletePoll(@PathVariable Long id) {
        try {
            pollService.deletePoll(id);
            return ResponseEntity.ok(new ApiResponse("Poll with id " + id + " was successfully removed", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/{pollId}/options")
    @Operation(summary = "Create poll option", description = "Given a text input and poll id, add a new option to an existing poll")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Poll option created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll not found")
    })
    public ResponseEntity<ApiResponse> createPollOption(
            @PathVariable Long pollId,
            @RequestParam String optionText) {
        try {
            Long optionId = pollService.createPollOption(pollId, optionText);
            return ResponseEntity.ok(new ApiResponse("Poll option successfully created", optionId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{pollId}/options")
    @Operation(summary = "List all poll options", description = "Given a poll id, list all the poll options")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Poll options retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll not found")
    })
    public ResponseEntity<ApiResponse> getPollOptions(@PathVariable Long pollId) {
        try {
            List<PollOption> options = pollService.getPollOptions(pollId);
            return ResponseEntity.ok(new ApiResponse("Poll options successfully found", options));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/options/{optionId}")
    @Operation(summary = "Update poll option", description = "Given a string and a poll option id, update the text of an existing poll option")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Poll option updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll option not found")
    })
    public ResponseEntity<ApiResponse> updatePollOption(
            @PathVariable Long optionId,
            @RequestParam String newOptionText) {
        try {
            pollService.updatePollOption(optionId, newOptionText);
            return ResponseEntity.ok(new ApiResponse("Poll option with id " + optionId + " was successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/options/{optionId}")
    @Operation(summary = "Delete poll option", description = "Given a poll option id, delete a specific poll option by ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Poll option deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll option not found")
    })
    public ResponseEntity<ApiResponse> deletePollOption(@PathVariable Long optionId) {
        try {
            pollService.deletePollOption(optionId);
            return ResponseEntity.ok(new ApiResponse("Poll option with id " + optionId + " was successfully removed", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/options/{optionId}/vote")
    @Operation(summary = "Cast or switch vote", description = "Given a poll option id, cast a vote for a poll option or updates existing vote if already voted")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vote cast successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account or poll option not found")
    })
    public ResponseEntity<ApiResponse> castVote(
            @PathVariable Long optionId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            pollService.castVote(currentUser.getId(), optionId);
            return ResponseEntity.ok(new ApiResponse("Vote successfully cast", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{pollId}/vote")
    @Operation(summary = "Remove vote", description = "Given a poll id, remove the current user's vote from a poll")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Vote removed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Existing vote not found")
    })
    public ResponseEntity<ApiResponse> removeVote(
            @PathVariable Long pollId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            pollService.removeVote(currentUser.getId(), pollId);
            return ResponseEntity.ok(new ApiResponse("Vote successfully removed", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/options/{optionId}/votes")
    @Operation(summary = "Get votes for an option", description = "Given a poll option id, get all votes cast for a specific option")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Votes retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Poll option not found")
    })
    public ResponseEntity<ApiResponse> getVotesForOption(@PathVariable Long optionId) {
        try {
            List<PollVoteDto> votes = pollService.getVotesForOption(optionId);
            return ResponseEntity.ok(new ApiResponse("Votes successfully found", votes));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}