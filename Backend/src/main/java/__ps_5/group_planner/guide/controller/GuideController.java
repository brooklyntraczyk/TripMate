package __ps_5.group_planner.guide.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.guide.dto.GuideDto;
import __ps_5.group_planner.guide.request.GuideRequest;
import __ps_5.group_planner.guide.service.GuideService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/guides")
@RequiredArgsConstructor
@Tag(name = "Guide Controller", description = "Endpoints for creating and viewing travel guides")
public class GuideController {
    private final GuideService guideService;

    @GetMapping
    @Operation(summary = "Get all guides", description = "Returns every guide location page. Optionally search by title")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Guides found",
                    content = @Content(schema = @Schema(implementation = GuideDto.class, type = "array")))
    })
    public ResponseEntity<ApiResponse> getAllGuides(
            @Parameter(description = "Optional title to search for, e.g. Rome")
            @RequestParam(required = false) String title) {
        return ResponseEntity.ok(new ApiResponse("All guides found", guideService.getAllGuides(title)));
    }

    @GetMapping("/my-guides")
    @Operation(summary = "Get my guides", description = "Returns the guide pages the logged-in user is a guide user of")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Guides found",
                    content = @Content(schema = @Schema(implementation = GuideDto.class, type = "array")))
    })
    public ResponseEntity<ApiResponse> getMyGuides(@AuthenticationPrincipal AccountDetails currentUser) {
        return ResponseEntity.ok(new ApiResponse("Your guides found", guideService.getMyGuides(currentUser.getUsername())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get guide by id", description = "Given a guide ID, returns the guide")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Guide found",
                    content = @Content(schema = @Schema(implementation = GuideDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<ApiResponse> getGuideById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(new ApiResponse("Guide found", guideService.getGuideById(id)));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Create a guide", description = "Creates a guide. The creator is added as a guide user automatically. Requires the GUIDE role")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Guide created",
                    content = @Content(schema = @Schema(type = "integer", format = "int64", description = "Created Guide ID"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request or a listed user is not a guide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "GUIDE role required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "A listed user was not found")
    })
    public ResponseEntity<ApiResponse> createGuide(@Valid @RequestBody GuideRequest request,
                                                   @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            Long id = guideService.createGuide(request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Guide was created successfully", id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Update a guide", description = "Replaces the guide's details. You must be one of the guide's users")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Guide updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request or a listed user is not a guide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not a guide user of this guide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Guide or listed user not found")
    })
    public ResponseEntity<ApiResponse> updateGuide(@PathVariable Long id,
                                                   @Valid @RequestBody GuideRequest request,
                                                   @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            guideService.updateGuide(id, request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Guide successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Delete a guide", description = "Deletes a guide. You must be one of the guide's users")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Guide deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not a guide user of this guide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<ApiResponse> deleteGuide(@PathVariable Long id,
                                                   @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            guideService.deleteGuide(id, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Guide successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }
}