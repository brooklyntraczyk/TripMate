package __ps_5.group_planner.group.controller;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.request.CreateTripRequest;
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

    @GetMapping("/{groupId}/accounts")
    public ResponseEntity<ApiResponse> getAccountsForGroup(@PathVariable Long groupId) {
        try {
            List<AccountDto> accounts = tripGroupService.getAccountsForGroup(groupId);
            return ResponseEntity.ok(new ApiResponse("Group accounts found", accounts));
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

    @PostMapping("/{groupId}/trip")
    public ResponseEntity<ApiResponse> createTripForGroup(
            @PathVariable Long groupId,
            @Valid @RequestBody CreateTripRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            Long tripId = tripGroupService.createTripForGroup(groupId, request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Trip successfully added to group", tripId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<ApiResponse> updateGroup(
            @PathVariable Long groupId,
            @RequestBody UpdateTripGroupRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.updateGroup(groupId, request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Group update was successful", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/{groupId}/join")
    public ResponseEntity<ApiResponse> joinGroup(
            @PathVariable Long groupId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.addAccountToGroup(groupId, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Successfully joined group", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/{groupId}/remove/{username}")
    public ResponseEntity<ApiResponse> removePersonFromGroup(
            @PathVariable Long groupId,
            @PathVariable String username,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.removeAccountFromGroup(groupId, username, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Successfully removed user " + username + " from group with id " + groupId, null));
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