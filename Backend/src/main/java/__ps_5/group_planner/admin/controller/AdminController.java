package __ps_5.group_planner.admin.controller;

import __ps_5.group_planner.admin.dto.AdminUserDto;
import __ps_5.group_planner.admin.request.UpdateRoleRequest;
import __ps_5.group_planner.admin.request.UpdateStatusRequest;
import __ps_5.group_planner.admin.service.AdminService;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Controller", description = "Admin-only endpoints for managing users, trips and groups")
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse> getAllUsers() {
        return ResponseEntity.ok(new ApiResponse("All users found", adminService.getAllUsers()));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long id) {
        try {
            AdminUserDto dto = adminService.getUserById(id);
            return ResponseEntity.ok(new ApiResponse("User found", dto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/trips")
    public ResponseEntity<ApiResponse> getAllTrips(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(new ApiResponse("All trips found", adminService.getAllTrips(status)));
    }

    @GetMapping("/groups")
    public ResponseEntity<ApiResponse> getAllGroups(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(new ApiResponse("All groups found", adminService.getAllGroups(status)));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse> updateRole(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateRoleRequest request) {
        try {
            adminService.updateRole(id, request.getRole());
            return ResponseEntity.ok(new ApiResponse("Role successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse> updateStatus(@PathVariable Long id,
                                                    @Valid @RequestBody UpdateStatusRequest request) {
        try {
            adminService.updateStatus(id, request.getStatus());
            return ResponseEntity.ok(new ApiResponse("Status successfully updated", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        try {
            adminService.deleteUser(id);
            return ResponseEntity.ok(new ApiResponse("User successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse("This user still owns groups, pins or messages. Suspend the account instead.", null));
        }
    }

    @DeleteMapping("/trips/{id}")
    public ResponseEntity<ApiResponse> deleteTrip(@PathVariable Long id) {
        try {
            adminService.deleteTrip(id);
            return ResponseEntity.ok(new ApiResponse("Trip successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/groups/{id}")
    public ResponseEntity<ApiResponse> deleteGroup(@PathVariable Long id) {
        try {
            adminService.deleteGroup(id);
            return ResponseEntity.ok(new ApiResponse("Group successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}