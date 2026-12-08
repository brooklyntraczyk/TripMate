package __ps_5.group_planner.trip.service.admin;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.admin.controller.AdminController;
import __ps_5.group_planner.admin.dto.AdminUserDto;
import __ps_5.group_planner.admin.dto.ReportDto;
import __ps_5.group_planner.admin.request.CreateReportRequest;
import __ps_5.group_planner.admin.request.UpdateRoleRequest;
import __ps_5.group_planner.admin.request.UpdateStatusRequest;
import __ps_5.group_planner.admin.service.AdminService;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.trip.dto.TripDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@EnableMethodSecurity
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails adminDetails;
    private AccountDetails userDetails;
    private AdminUserDto mockUserDto;

    @BeforeEach
    void setUp() {
        Account admin = new Account();
        admin.setId(1L);
        admin.setUsername("adminUser");
        admin.setRole(Role.ADMIN);
        adminDetails = AccountDetails.build(admin);

        Account traveler = new Account();
        traveler.setId(2L);
        traveler.setUsername("travelerUser");
        traveler.setRole(Role.USER);
        userDetails = AccountDetails.build(traveler);

        mockUserDto = new AdminUserDto();
        mockUserDto.setId(2L);
        mockUserDto.setUsername("travelerUser");
    }

    @Test
    void whenGetAllUsers_thenReturnList() throws Exception {
        when(adminService.getAllUsers()).thenReturn(List.of(mockUserDto));

        mockMvc.perform(get("/admin/users").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All users found"))
                .andExpect(jsonPath("$.data[0].username").value("travelerUser"));
    }

    @Test
    void whenGetAllUsersAsTraveler_thenReturnForbidden() throws Exception {
        mockMvc.perform(get("/admin/users").with(user(userDetails)))
                .andExpect(status().isForbidden());

        verify(adminService, never()).getAllUsers();
    }

    @Test
    void whenGetUserById_thenReturnUser() throws Exception {
        when(adminService.getUserById(2L)).thenReturn(mockUserDto);

        mockMvc.perform(get("/admin/users/2").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User found"))
                .andExpect(jsonPath("$.data.id").value(2L));
    }

    @Test
    void whenGetUserByIdNotFound_thenReturn404() throws Exception {
        when(adminService.getUserById(99L)).thenThrow(new EntityNotFoundException("Account with id 99 was not found"));

        mockMvc.perform(get("/admin/users/99").with(user(adminDetails)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account with id 99 was not found"));
    }

    @Test
    void whenGetAllTripsWithStatus_thenStatusIsPassedToService() throws Exception {
        when(adminService.getAllTrips("planning")).thenReturn(List.of(new TripDto()));

        mockMvc.perform(get("/admin/trips").param("status", "planning").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All trips found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(adminService, times(1)).getAllTrips("planning");
    }

    @Test
    void whenGetAllGroupsWithoutStatus_thenReturnList() throws Exception {
        when(adminService.getAllGroups(null)).thenReturn(List.of(new TripGroupDto()));

        mockMvc.perform(get("/admin/groups").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All groups found"));
    }

    @Test
    void whenUpdateRole_thenReturnSuccess() throws Exception {
        UpdateRoleRequest request = new UpdateRoleRequest();
        request.setRole(Role.GUIDE);
        doNothing().when(adminService).updateRole(2L, Role.GUIDE);

        mockMvc.perform(patch("/admin/users/2/role")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Role successfully updated"));

        verify(adminService, times(1)).updateRole(2L, Role.GUIDE);
    }

    @Test
    void whenUpdateRoleWithoutRole_thenReturn400() throws Exception {
        mockMvc.perform(patch("/admin/users/2/role")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(adminService, never()).updateRole(any(), any());
    }

    @Test
    void whenUpdateRoleNotFound_thenReturn404() throws Exception {
        UpdateRoleRequest request = new UpdateRoleRequest();
        request.setRole(Role.GUIDE);
        doThrow(new EntityNotFoundException("Account with id 99 was not found"))
                .when(adminService).updateRole(99L, Role.GUIDE);

        mockMvc.perform(patch("/admin/users/99/role")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenUpdateRoleAsTraveler_thenReturnForbidden() throws Exception {
        UpdateRoleRequest request = new UpdateRoleRequest();
        request.setRole(Role.ADMIN);

        mockMvc.perform(patch("/admin/users/2/role")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verify(adminService, never()).updateRole(any(), any());
    }

    @Test
    void whenUpdateStatus_thenReturnSuccess() throws Exception {
        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(AccountStatus.SUSPENDED);
        doNothing().when(adminService).updateStatus(2L, AccountStatus.SUSPENDED);

        mockMvc.perform(patch("/admin/users/2/status")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Status successfully updated"));
    }

    @Test
    void whenUpdateStatusWithoutStatus_thenReturn400() throws Exception {
        mockMvc.perform(patch("/admin/users/2/status")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenDeleteUser_thenReturnSuccess() throws Exception {
        doNothing().when(adminService).deleteUser(2L);

        mockMvc.perform(delete("/admin/users/2").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User successfully deleted"));

        verify(adminService, times(1)).deleteUser(2L);
    }

    @Test
    void whenDeleteUserNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("Account with id 99 was not found")).when(adminService).deleteUser(99L);

        mockMvc.perform(delete("/admin/users/99").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenDeleteUserStillOwnsData_thenReturn409() throws Exception {
        doThrow(new DataIntegrityViolationException("fk")).when(adminService).deleteUser(2L);

        mockMvc.perform(delete("/admin/users/2").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Suspend the account instead")));
    }

    @Test
    void whenDeleteTrip_thenReturnSuccess() throws Exception {
        doNothing().when(adminService).deleteTrip(5L);

        mockMvc.perform(delete("/admin/trips/5").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Trip successfully deleted"));
    }

    @Test
    void whenDeleteTripNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("Trip with id 99 was not found")).when(adminService).deleteTrip(99L);

        mockMvc.perform(delete("/admin/trips/99").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenDeleteGroup_thenReturnSuccess() throws Exception {
        doNothing().when(adminService).deleteGroup(6L);

        mockMvc.perform(delete("/admin/groups/6").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Group successfully deleted"));
    }

    @Test
    void whenDeleteGroupNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("Group with id 99 was not found")).when(adminService).deleteGroup(99L);

        mockMvc.perform(delete("/admin/groups/99").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenCreateReport_thenReturn201WithReport() throws Exception {
        CreateReportRequest request = new CreateReportRequest();
        request.setTitle("Bug");
        request.setMessage("It broke");
        ReportDto dto = new ReportDto();
        dto.setId(3L);
        dto.setTitle("Bug");
        when(adminService.createReport(eq("Bug"), eq("It broke"), eq("adminUser"))).thenReturn(dto);

        mockMvc.perform(post("/admin/reports")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Report created"))
                .andExpect(jsonPath("$.data.id").value(3L));
    }

    @Test
    void whenCreateReportWithBlankTitle_thenReturn400() throws Exception {
        CreateReportRequest request = new CreateReportRequest();
        request.setTitle(" ");
        request.setMessage("It broke");

        mockMvc.perform(post("/admin/reports")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(adminService, never()).createReport(any(), any(), any());
    }

    @Test
    void whenCreateReportWithTooLongMessage_thenReturn400() throws Exception {
        CreateReportRequest request = new CreateReportRequest();
        request.setTitle("Bug");
        request.setMessage("x".repeat(1001));

        mockMvc.perform(post("/admin/reports")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenGetAllReports_thenReturnList() throws Exception {
        when(adminService.getAllReports()).thenReturn(List.of(new ReportDto()));

        mockMvc.perform(get("/admin/reports").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All reports found"));
    }

    @Test
    void whenDeleteReport_thenReturnSuccess() throws Exception {
        doNothing().when(adminService).deleteReport(3L);

        mockMvc.perform(delete("/admin/reports/3").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Report successfully deleted"));
    }

    @Test
    void whenDeleteReportNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("Report not found")).when(adminService).deleteReport(99L);

        mockMvc.perform(delete("/admin/reports/99").with(user(adminDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }
}
