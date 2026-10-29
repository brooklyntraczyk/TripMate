package __ps_5.group_planner.annoucements.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.annoucements.entity.Announcement;
import __ps_5.group_planner.annoucements.request.CreateAnnouncementRequest;
import __ps_5.group_planner.annoucements.request.UpdateAnnouncementRequest;
import __ps_5.group_planner.annoucements.service.AnnouncementService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcement")
@RequiredArgsConstructor
@Tag(name = "Announcement Controller", description = "Endpoints for managing announcements")
public class AnnouncementHttpController {
    private final AnnouncementService announcementService;

    @GetMapping("/all")
    @Operation(summary = "Get all announcements", description = "Retrieves all announcements")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "All announcements found",
                    content = @Content(schema = @Schema(implementation = Announcement.class, type = "array"))
            )
    })
    public ResponseEntity<ApiResponse> getAllAnnouncements() {
        List<Announcement> announcements = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(new ApiResponse("All announcements were found", announcements));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create an announcement", description = "An admin creates an announcement")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Announcement successfully created",
                    content = @Content(schema = @Schema(type = "integer", format = "int64", description = "Created Announcement ID"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Admin not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied (Admin role required)")
    })
    public ResponseEntity<ApiResponse> createAnnouncement(
            @Valid @RequestBody CreateAnnouncementRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            Long announcementId = announcementService.createAnnouncement(currentUser.getId(), request);
            return ResponseEntity.ok(new ApiResponse("Announcement successfully created", announcementId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an announcement", description = "An admin updates an announcement")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Announcement successfully updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Announcement not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied (Admin role required)")
    })
    public ResponseEntity<ApiResponse> updateAnnouncement(@Valid @RequestBody UpdateAnnouncementRequest request) {
        try {
            announcementService.updateAnnouncement(request);
            return ResponseEntity.ok(new ApiResponse("Announcement successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{announcementId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an announcement", description = "An admin deletes an announcement")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Announcement successfully deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Announcement not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied (Admin role required)")
    })
    public ResponseEntity<ApiResponse> deleteAnnouncement(@PathVariable Long announcementId) {
        try {
            announcementService.deleteAnnouncement(announcementId);
            return ResponseEntity.ok(new ApiResponse("Announcement successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
