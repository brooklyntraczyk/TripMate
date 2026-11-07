package __ps_5.group_planner.trip.service.group;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.group.controller.TripGroupController;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TripGroupController.class)
public class TripGroupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripGroupService tripGroupService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails accountDetails;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        account.setId(1L);
        account.setUsername("testUser");
        account.setRole(Role.USER);
        accountDetails = AccountDetails.build(account);
    }

    @Test
    @WithMockUser
    void whenGetGroupByIdSuccess_thenReturnGroup() throws Exception {
        Long groupId = 1L;
        TripGroupDto groupDto = new TripGroupDto();
        when(tripGroupService.getGroupById(groupId)).thenReturn(groupDto);

        mockMvc.perform(get("/group/{id}", groupId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Group found"));

        verify(tripGroupService, times(1)).getGroupById(groupId);
    }

    @Test
    @WithMockUser
    void whenGetGroupByIdNotFound_thenReturnNotFound() throws Exception {
        Long groupId = 1L;
        when(tripGroupService.getGroupById(groupId)).thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(get("/group/{id}", groupId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Group with id 1 was not found"));

        verify(tripGroupService, times(1)).getGroupById(groupId);
    }

    @Test
    void whenGetAllGroupsForAccountSuccess_thenReturnGroups() throws Exception {
        when(tripGroupService.getAllUserGroups("testUser")).thenReturn(List.of(new TripGroupDto()));

        mockMvc.perform(get("/group/my-groups")
                        .with(user(accountDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All user groups found"));

        verify(tripGroupService, times(1)).getAllUserGroups("testUser");
    }

    @Test
    void whenGetAllGroupsForAccountNotFound_thenReturnNotFound() throws Exception {
        when(tripGroupService.getAllUserGroups("testUser"))
                .thenThrow(new EntityNotFoundException("Account not found"));

        mockMvc.perform(get("/group/my-groups")
                        .with(user(accountDetails)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found"));

        verify(tripGroupService, times(1)).getAllUserGroups("testUser");
    }

    @Test
    @WithMockUser
    void whenGetAccountsForGroupSuccess_thenReturnAccounts() throws Exception {
        Long groupId = 1L;
        when(tripGroupService.getAccountsForGroup(groupId)).thenReturn(List.of(new AccountDto()));

        mockMvc.perform(get("/group/{groupId}/accounts", groupId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Group accounts found"));

        verify(tripGroupService, times(1)).getAccountsForGroup(groupId);
    }

    @Test
    @WithMockUser
    void whenGetAccountsForGroupNotFound_thenReturnNotFound() throws Exception {
        Long groupId = 1L;
        when(tripGroupService.getAccountsForGroup(groupId)).thenThrow(new EntityNotFoundException("Group not found"));

        mockMvc.perform(get("/group/{groupId}/accounts", groupId))
                .andExpect(status().isNotFound());

        verify(tripGroupService, times(1)).getAccountsForGroup(groupId);
    }

    @Test
    @WithMockUser
    void whenGetGroupTripsSuccess_thenReturnTrips() throws Exception {
        Long groupId = 1L;
        when(tripGroupService.getAllGroupTrips(groupId)).thenReturn(List.of(new TripDto()));

        mockMvc.perform(get("/group/{groupId}/trips", groupId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All trips for group found"));

        verify(tripGroupService, times(1)).getAllGroupTrips(groupId);
    }

    @Test
    @WithMockUser
    void whenGetGroupTripsNotFound_thenReturnNotFound() throws Exception {
        Long groupId = 1L;
        when(tripGroupService.getAllGroupTrips(groupId)).thenThrow(new EntityNotFoundException("Group not found"));

        mockMvc.perform(get("/group/{groupId}/trips", groupId))
                .andExpect(status().isNotFound());

        verify(tripGroupService, times(1)).getAllGroupTrips(groupId);
    }

    @Test
    @WithMockUser
    void whenGetAllGroupsSuccess_thenReturnAll() throws Exception {
        when(tripGroupService.getAllGroups()).thenReturn(List.of(new TripGroupDto()));

        mockMvc.perform(get("/group/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All groups found"));

        verify(tripGroupService, times(1)).getAllGroups();
    }

    @Test
    void whenCreateGroupSuccess_thenReturnGroupId() throws Exception {
        CreateTripGroupRequest request = new CreateTripGroupRequest();
        when(tripGroupService.createGroup(any(CreateTripGroupRequest.class), eq("testUser"))).thenReturn(10L);

        mockMvc.perform(post("/group")
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Group was created successfully"))
                .andExpect(jsonPath("$.data").value(10L));

        verify(tripGroupService, times(1)).createGroup(any(CreateTripGroupRequest.class), eq("testUser"));
    }

    @Test
    void whenCreateGroupNotFound_thenReturnNotFound() throws Exception {
        CreateTripGroupRequest request = new CreateTripGroupRequest();
        when(tripGroupService.createGroup(any(CreateTripGroupRequest.class), eq("testUser")))
                .thenThrow(new EntityNotFoundException("Account not found"));

        mockMvc.perform(post("/group")
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        verify(tripGroupService, times(1)).createGroup(any(CreateTripGroupRequest.class), eq("testUser"));
    }

    @Test
    void whenCreateTripForGroupSuccess_thenReturnTripId() throws Exception {
        Long groupId = 1L;
        CreateTripRequest request = new CreateTripRequest();
        when(tripGroupService.createTripForGroup(eq(groupId), any(CreateTripRequest.class), eq("testUser"))).thenReturn(5L);

        mockMvc.perform(post("/group/{groupId}/trip", groupId)
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Trip successfully added to group"))
                .andExpect(jsonPath("$.data").value(5L));

        verify(tripGroupService, times(1)).createTripForGroup(eq(groupId), any(CreateTripRequest.class), eq("testUser"));
    }

    @Test
    void whenCreateTripForGroupAccessDenied_thenReturnForbidden() throws Exception {
        Long groupId = 1L;
        CreateTripRequest request = new CreateTripRequest();
        when(tripGroupService.createTripForGroup(eq(groupId), any(CreateTripRequest.class), eq("testUser")))
                .thenThrow(new AccessDeniedException("Not owner"));

        mockMvc.perform(post("/group/{groupId}/trip", groupId)
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verify(tripGroupService, times(1)).createTripForGroup(eq(groupId), any(CreateTripRequest.class), eq("testUser"));
    }

    @Test
    void whenUpdateGroupSuccess_thenReturnSuccess() throws Exception {
        Long groupId = 1L;
        UpdateTripGroupRequest request = new UpdateTripGroupRequest();
        doNothing().when(tripGroupService).updateGroup(eq(groupId), any(UpdateTripGroupRequest.class), eq("testUser"));

        mockMvc.perform(put("/group/{groupId}", groupId)
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Group update was successful"));

        verify(tripGroupService, times(1)).updateGroup(eq(groupId), any(UpdateTripGroupRequest.class), eq("testUser"));
    }

    @Test
    void whenUpdateGroupInviteCodeConflict_thenReturnBadRequest() throws Exception {
        Long groupId = 1L;
        UpdateTripGroupRequest request = new UpdateTripGroupRequest();
        doThrow(new IllegalStateException("Invite code in use")).when(tripGroupService)
                .updateGroup(eq(groupId), any(UpdateTripGroupRequest.class), eq("testUser"));

        mockMvc.perform(put("/group/{groupId}", groupId)
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(tripGroupService, times(1)).updateGroup(eq(groupId), any(UpdateTripGroupRequest.class), eq("testUser"));
    }

    @Test
    void whenJoinGroupWithInviteCodeSuccess_thenReturnSuccess() throws Exception {
        String inviteCode = "ABC123";
        doNothing().when(tripGroupService).addAccountToGroupWithInviteCode(inviteCode, "testUser");

        mockMvc.perform(patch("/group/join/{inviteCode}", inviteCode)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Successfully joined group"));

        verify(tripGroupService, times(1)).addAccountToGroupWithInviteCode(inviteCode, "testUser");
    }

    @Test
    void whenJoinGroupWithInviteCodeConflict_thenReturnBadRequest() throws Exception {
        String inviteCode = "ABC123";
        doThrow(new IllegalStateException("Already in group")).when(tripGroupService)
                .addAccountToGroupWithInviteCode(inviteCode, "testUser");

        mockMvc.perform(patch("/group/join/{inviteCode}", inviteCode)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        verify(tripGroupService, times(1)).addAccountToGroupWithInviteCode(inviteCode, "testUser");
    }

    @Test
    void whenRemovePersonFromGroupSuccess_thenReturnSuccess() throws Exception {
        Long groupId = 1L;
        String usernameToRemove = "memberUser";
        doNothing().when(tripGroupService).removeAccountFromGroup(groupId, usernameToRemove, "testUser");

        mockMvc.perform(patch("/group/{groupId}/remove/{username}", groupId, usernameToRemove)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(tripGroupService, times(1)).removeAccountFromGroup(groupId, usernameToRemove, "testUser");
    }

    @Test
    void whenDeleteGroupByIdSuccess_thenReturnSuccess() throws Exception {
        Long groupId = 1L;
        doNothing().when(tripGroupService).deleteByIdIfOwner(groupId, "testUser");

        mockMvc.perform(delete("/group/{id}", groupId)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Group was deleted"));

        verify(tripGroupService, times(1)).deleteByIdIfOwner(groupId, "testUser");
    }

    @Test
    void whenDeleteGroupByIdAccessDenied_thenReturnForbidden() throws Exception {
        Long groupId = 1L;
        doThrow(new AccessDeniedException("Not owner")).when(tripGroupService).deleteByIdIfOwner(groupId, "testUser");

        mockMvc.perform(delete("/group/{id}", groupId)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(tripGroupService, times(1)).deleteByIdIfOwner(groupId, "testUser");
    }
}