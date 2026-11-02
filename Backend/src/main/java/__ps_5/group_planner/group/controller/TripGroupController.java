package __ps_5.group_planner.group.controller;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.response.ApiResponse;
import __ps_5.group_planner.trip.request.CreateTripRequest;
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
    @Operation(summary = "Get group by id", description = "Given a group ID, gets a group by it's id")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Group found",
                    content = @Content(schema = @Schema(implementation = TripGroupDto.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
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
    @Operation(summary = "Get all groups for user", description = "Gets all groups a user is in")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Groups found",
                    content = @Content(schema = @Schema(implementation = TripGroupDto.class, type = "array"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> getAllGroupsForAccount(@AuthenticationPrincipal AccountDetails currentUser) {
        try {
            List<TripGroupDto> dtos = tripGroupService.getAllUserGroups(currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("All user groups found", dtos));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{groupId}/accounts")
    @Operation(summary = "Get all accounts for a group", description = "Given a group ID, gets all accounts in a group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Accounts found",
                    content = @Content(schema = @Schema(implementation = AccountDto.class, type = "array"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    public ResponseEntity<ApiResponse> getAccountsForGroup(@PathVariable Long groupId) {
        try {
            List<AccountDto> accounts = tripGroupService.getAccountsForGroup(groupId);
            return ResponseEntity.ok(new ApiResponse("Group accounts found", accounts));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/all")
    @Operation(summary = "Get all groups", description = "Gets all the groups from the database")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Groups found",
                    content = @Content(schema = @Schema(implementation = TripGroupDto.class, type = "array"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> getAllGroups() {
        List<TripGroupDto> dtos = tripGroupService.getAllGroups();
        return ResponseEntity.ok(new ApiResponse("All groups found", dtos));
    }

    @PostMapping
    @Operation(summary = "Creates a group", description = "Given a create group request, creates a group with the creator being set to the owner of the group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Group created successfully",
                    content = @Content(schema = @Schema(type = "integer", format = "int64", description = "Created Group ID"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<ApiResponse> createGroup(
            @Valid @RequestBody CreateTripGroupRequest request,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            Long id = tripGroupService.createGroup(request, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Group was created successfully", id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/{groupId}/trip")
    @Operation(summary = "Creates a trip for a group", description = "Given a create trip request and group ID, creates a trip for the group. You must be the group owner to do so.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Trip created successfully",
                    content = @Content(schema = @Schema(type = "integer", format = "int64", description = "Created Trip ID"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not the group owner")
    })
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

    @PatchMapping("/{groupId}/invite/{username}")
    @Operation(summary = "Owner invites a user by username to a group", description = "Given a groupId and username, allows the group owner to directly add a user to the group.")
    public ResponseEntity<ApiResponse> inviteUser(
            @PathVariable Long groupId,
            @PathVariable String username,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.inviteUserToGroup(groupId, username, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Successfully invited " + username + " to the group", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{groupId}")
    @Operation(summary = "Updates a group", description = "Given an update request body and group ID, updates a group. You must be the owner to do so.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Group updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not the group owner"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invite code is already in use")
    })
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
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/{groupId}/join")
    @Operation(summary = "A user joins a group", description = "Given a group ID, a user joins a group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Joined group success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account or group not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Account is already added to the group")
    })
    public ResponseEntity<ApiResponse> joinGroup(
            @PathVariable Long groupId,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.addAccountToGroup(groupId, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Successfully joined group", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/join/{inviteCode}")
    @Operation(summary = "A user joins a group via invite code", description = "Given an invite code, an user joins the group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully joined group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account or group invite code not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Account is already added to the group")
    })
    public ResponseEntity<ApiResponse> joinGroupWithInviteCode(
            @PathVariable String inviteCode,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.addAccountToGroupWithInviteCode(inviteCode, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Successfully joined group", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/{groupId}/remove/{username}")
    @Operation(summary = "A user gets removed from the group", description = "Given a group ID and username, remove a user from a group if you're the owner")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Remove user from group success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account or group not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not the group owner")
    })
    public ResponseEntity<ApiResponse> removePersonFromGroup(
            @PathVariable Long groupId,
            @PathVariable String username,
            @AuthenticationPrincipal AccountDetails currentUser) {
        try {
            tripGroupService.removeAccountFromGroup(groupId, username, currentUser.getUsername());
            return ResponseEntity.ok(new ApiResponse("Successfully removed user " + username + " from group with id " + groupId, null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a group", description = "Given a group ID and you're the owner, delete a group")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Group deletion success"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "You are not the group owner")
    })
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