package __ps_5.group_planner.trip.service.account;

import __ps_5.group_planner.account.controller.AccountController;
import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.trip.dto.TripDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails accountDetails;
    private Account mockAccount;
    private UsernamePasswordAuthenticationToken auth;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("testUser");
        mockAccount.setRole(Role.USER);

        accountDetails = AccountDetails.build(mockAccount);
        auth = new UsernamePasswordAuthenticationToken(accountDetails, null, accountDetails.getAuthorities());
    }

    @Test
    void whenGetCurrentAccountSuccess_thenReturnAccount() throws Exception {
        AccountDto accountDto = new AccountDto();
        when(accountService.getAccountByUsername("testUser")).thenReturn(accountDto);

        mockMvc.perform(get("/account")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account found!"));

        verify(accountService, times(1)).getAccountByUsername("testUser");
    }

    @Test
    void whenGetCurrentAccountNotFound_thenReturnNotFound() throws Exception {
        when(accountService.getAccountByUsername("testUser"))
                .thenThrow(new EntityNotFoundException("Account not found"));

        mockMvc.perform(get("/account")
                        .with(authentication(auth)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found"));

        verify(accountService, times(1)).getAccountByUsername("testUser");
    }

    @Test
    void whenGetAllUserTripsSuccess_thenReturnTrips() throws Exception {
        List<TripDto> trips = List.of(new TripDto());
        when(accountService.getTripsForAccount(1L)).thenReturn(trips);

        mockMvc.perform(get("/account/my-trips")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All trips for user were found"));

        verify(accountService, times(1)).getTripsForAccount(1L);
    }

    @Test
    void whenGetAccountByUsernameSuccess_thenReturnAccount() throws Exception {
        AccountDto accountDto = new AccountDto();
        when(accountService.getAccountByUsername("testUser")).thenReturn(accountDto);

        mockMvc.perform(get("/account/testUser")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account found!"));

        verify(accountService, times(1)).getAccountByUsername("testUser");
    }

    @Test
    void whenGetAccountByUsernameForbidden_thenReturnForbidden() throws Exception {
        mockMvc.perform(get("/account/otherUser")
                        .with(authentication(auth)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Access denied"));

        verifyNoInteractions(accountService);
    }

    @Test
    void whenGetAccountRoleSuccess_thenReturnRole() throws Exception {
        when(accountService.getAccountRole(1L)).thenReturn(Role.USER);

        mockMvc.perform(get("/account/my-role")
                        .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Role for account testUser was found"));

        verify(accountService, times(1)).getAccountRole(1L);
    }

    @Test
    void whenUpdateAccountSuccess_thenReturnUpdatedAccount() throws Exception {
        UpdateAccountRequest request = new UpdateAccountRequest();
        when(accountService.updateAccount(eq("testUser"), any(UpdateAccountRequest.class)))
                .thenReturn(mockAccount);

        mockMvc.perform(put("/account")
                        .with(authentication(auth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account updated successfully"));

        verify(accountService, times(1)).updateAccount(eq("testUser"), any(UpdateAccountRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenDeleteAccountByUsernameSuccess_thenReturnSuccess() throws Exception {
        doNothing().when(accountService).deleteAccountByUsername("testUser");

        mockMvc.perform(delete("/account/testUser")
                        .with(authentication(auth))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account with username testUser was successfully deleted"));

        verify(accountService, times(1)).deleteAccountByUsername("testUser");
    }

    @Test
    void whenDeleteCurrentAccountSuccess_thenReturnSuccess() throws Exception {
        doNothing().when(accountService).deleteAccountByUsername("testUser");

        mockMvc.perform(delete("/account")
                        .with(authentication(auth))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Your account was successfully deleted"));

        verify(accountService, times(1)).deleteAccountByUsername("testUser");
    }
}