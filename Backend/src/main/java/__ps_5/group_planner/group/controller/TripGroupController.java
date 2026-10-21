package __ps_5.group_planner.group.controller;

import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/group")
@RequiredArgsConstructor
@Tag(name = "Group Controller", description = "Endpoints for managing groups")
public class TripGroupController {
    private final TripGroupService tripGroupService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getGroupById(@PathVariable Long id) {
        try {
            TripGroupDto dto = tripGroupService.getGroupById(id);
            return ResponseEntity.ok(new ApiResponse("Group found", dto));
        } catch(EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Group with id " + id + " was not found", null));
        }
    }

    @GetMapping("/my-groups")
    public ResponseEntity<ApiResponse> getAllGroupsForAccount(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            List<TripGroupDto> dtos = tripGroupService.getAllUserGroups(currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("All user groups found", dtos));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllGroups() {
        List<TripGroupDto> dtos = tripGroupService.getAllGroups();
        return ResponseEntity.ok(new ApiResponse("All groups found", dtos));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createGroup(
            @Valid @RequestBody CreateTripGroupRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        Long id = tripGroupService.createGroup(request, currentUser.getUsername());
        return ResponseEntity.ok(new ApiResponse("Group was created successfully", id));
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateGroup(
            @RequestBody UpdateTripGroupRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.updateGroup(request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Group update was successful", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/{groupName}/join")
    public ResponseEntity<ApiResponse> joinGroup(
            @PathVariable String groupName,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.addAccountToGroup(groupName, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Successfully joined group " + groupName, null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteGroupById(
            @PathVariable Long id,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.deleteByIdIfOwner(id, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Group was deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }
}