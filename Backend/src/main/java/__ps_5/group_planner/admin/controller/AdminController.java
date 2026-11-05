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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import __ps_5.group_planner.admin.request.CreateReportRequest;
import __ps_5.group_planner.admin.dto.ReportDto;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;


@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Controller", description = "Admin-only endpoints for managing users, trips and groups")
public class AdminController {
    private final AdminService adminService;

    @Operation(summary = "Get all users", description = "Returns every user account. Admin only")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Users found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin")
    })
    @GetMapping("/users")
    public ResponseEntity<ApiResponse> getAllUsers() {
        return ResponseEntity.ok(new ApiResponse("All users found", adminService.getAllUsers()));
    }

    @Operation(summary = "Get a user by id", description = "Returns one user account. Admin only")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long id) {
        try {
            AdminUserDto dto = adminService.getUserById(id);
            return ResponseEntity.ok(new ApiResponse("User found", dto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @Operation(summary = "Get all trips", description = "Returns every trip. Optionally filter by the group's status (planning, adventure or complete)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trips found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin")
    })
    @GetMapping("/trips")
    public ResponseEntity<ApiResponse> getAllTrips(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(new ApiResponse("All trips found", adminService.getAllTrips(status)));
    }

    @Operation(summary = "Get all groups", description = "Returns every group. Optionally filter by status (planning, adventure or complete)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Groups found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin")
    })
    @GetMapping("/groups")
    public ResponseEntity<ApiResponse> getAllGroups(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(new ApiResponse("All groups found", adminService.getAllGroups(status)));
    }

    @Operation(summary = "Update a user's role", description = "Changes a user's role to TRAVELER, GUIDE or ADMIN")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Role updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid role"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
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

    @Operation(summary = "Update a user's status", description = "Suspends or reactivates an account (ACTIVE or SUSPENDED)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid status"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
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

    @Operation(summary = "Delete a user", description = "Permanently deletes a user account")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "User still owns groups, pins or messages. Suspend the account instead")
    })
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

    @Operation(summary = "Delete a trip", description = "Permanently deletes a trip")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trip deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trip not found")
    })
    @DeleteMapping("/trips/{id}")
    public ResponseEntity<ApiResponse> deleteTrip(@PathVariable Long id) {
        try {
            adminService.deleteTrip(id);
            return ResponseEntity.ok(new ApiResponse("Trip successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @Operation(summary = "Delete a group", description = "Permanently deletes a group and its trips")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Group deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Group not found")
    })
    @DeleteMapping("/groups/{id}")
    public ResponseEntity<ApiResponse> deleteGroup(@PathVariable Long id) {
        try {
            adminService.deleteGroup(id);
            return ResponseEntity.ok(new ApiResponse("Group successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
    @Operation(summary = "Create a report", description = "Posts a sticky-note style report that other admins can see. The author is taken from the logged-in admin")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Report created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Title or message missing or too long"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin")
    })
    @PostMapping("/reports")
    public ResponseEntity<ApiResponse> createReport(@Valid @RequestBody CreateReportRequest request,
                                                    @AuthenticationPrincipal AccountDetails currentUser) {
        ReportDto dto = adminService.createReport(request.getTitle(), request.getMessage(), currentUser.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("Report created", dto));
    }

    @Operation(summary = "Get all reports", description = "Returns every report, newest first")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Reports found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin")
    })
    @GetMapping("/reports")
    public ResponseEntity<ApiResponse> getAllReports() {
        return ResponseEntity.ok(new ApiResponse("All reports found", adminService.getAllReports()));
    }

    @Operation(summary = "Delete a report", description = "Deletes a report")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Report deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Caller is not an admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Report not found")
    })
    @DeleteMapping("/reports/{id}")
    public ResponseEntity<ApiResponse> deleteReport(@PathVariable Long id) {
        try {
            adminService.deleteReport(id);
            return ResponseEntity.ok(new ApiResponse("Report successfully deleted", null));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}