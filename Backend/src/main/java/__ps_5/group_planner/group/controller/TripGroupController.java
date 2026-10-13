package __ps_5.group_planner.group.controller;

import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllGroups() {
        List<TripGroupDto> dtos = tripGroupService.getAllGroups();
        return ResponseEntity.ok(new ApiResponse("All groups found", dtos));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createGroup(@Valid @RequestBody CreateTripGroupRequest request) {
        Long id = tripGroupService.createGroup(request);
        return ResponseEntity.ok(new ApiResponse("Group was created successfully", id));
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateGroup(@RequestBody UpdateTripGroupRequest request) {
        tripGroupService.updateGroup(request);
        return ResponseEntity.ok(new ApiResponse("Group update was successful", null));
    }

    @PatchMapping("/{groupName}/{accountUsername}")
    @Operation(summary = "Add account to group", description = "Add account to group given a group name and account name")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account added to group"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Account/group not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Account is already in group")
    })
    public ResponseEntity<ApiResponse> addAccountToTrip(@PathVariable String groupName, @PathVariable String accountUsername) {
        try {
            tripGroupService.addAccountToGroup(groupName, accountUsername);
            return ResponseEntity.ok(new ApiResponse("Account with name " + accountUsername + " was successfully " +
                    "added to group " + groupName, null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteGroupById(@PathVariable Long id) {
        tripGroupService.deleteById(id);
        return ResponseEntity.ok(new ApiResponse("Group was deleted", null));
    }

}
