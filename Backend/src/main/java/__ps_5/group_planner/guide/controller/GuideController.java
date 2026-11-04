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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/guides")
@RequiredArgsConstructor
@Tag(name = "Guide Controller", description = "Endpoints for guide location pages. A location can have several guide users, and each user can belong to only one location")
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

    @GetMapping("/me")
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Get my guide location", description = "Returns the location the logged-in guide belongs to, found using their JWT. Requires the GUIDE role")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Guide found",
                    content = @Content(schema = @Schema(implementation = GuideDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "GUIDE role required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "You have not created a guide location yet")
    })
    public ResponseEntity<ApiResponse> getMyGuide(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            return ResponseEntity.ok(new ApiResponse("Your guide found", guideService.getMyGuide(currentUser.getUsername())));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get guide by id", description = "Given a guide ID, returns the guide location page. Open to any logged-in user")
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
    @Operation(summary = "Create my guide location",
            description = "Creates a location page with the logged-in guide as a guide user. A user can belong to only one location. Requires the GUIDE role. "
                    + "Body: {title (required), pictures (array of base64 strings, max 10), description, "
                    + "guideUsers (array of GUIDE usernames), activities, location, link}")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Guide created",
                    content = @Content(schema = @Schema(type = "integer", format = "int64", description = "Created Guide ID"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "A listed user is not a guide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "GUIDE role required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "A listed user was not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "You (or a listed user) already belong to a guide location")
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
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Update my guide location",
            description = "Replaces the details of the location the logged-in guide belongs to, found using their JWT. Any guide user of it can edit it. Requires the GUIDE role. "
                    + "Body: {title (required), pictures (array of base64 strings, max 10), description, "
                    + "guideUsers (array of GUIDE usernames), activities, location, link}")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Guide updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "A listed user is not a guide"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "GUIDE role required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "You have no guide location, or a listed user was not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "A listed user already belongs to another guide location")
    })
    public ResponseEntity<ApiResponse> updateMyGuide(@Valid @RequestBody GuideRequest request,
                                                     @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            guideService.updateMyGuide(request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Guide successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/me")
    @PreAuthorize("hasRole('GUIDE')")
    @Operation(summary = "Delete my guide location", description = "Deletes the location the logged-in guide belongs to, found using their JWT. Any guide user of it can delete it. Requires the GUIDE role")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Guide deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "GUIDE role required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "You have not created a guide location yet")
    })
    public ResponseEntity<ApiResponse> deleteMyGuide(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            guideService.deleteMyGuide(currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Guide successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}