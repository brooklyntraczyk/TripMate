package __ps_5.group_planner.group.controller;

import __ps_5.group_planner.group.request.CreateGroupRequest;
import __ps_5.group_planner.group.request.UpdateGroupRequest;
import __ps_5.group_planner.group.service.GroupService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/group")
@RequiredArgsConstructor
@Tag(name = "Group Controller", description = "Endpoints for managing groups")
public class GroupController {
    private final GroupService groupService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getGroupById(@PathVariable Long id) {
        return null;
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllGroups() {
        return null;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createGroup(@RequestBody CreateGroupRequest request) {
        return null;
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateGroup(@RequestBody UpdateGroupRequest request) {
        return null;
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
            groupService.addAccountToGroup(groupName, accountUsername);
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
        return null;
    }

}
