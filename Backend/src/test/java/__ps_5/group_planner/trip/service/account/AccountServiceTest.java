package __ps_5.group_planner.trip.service.account;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.mapper.AccountMapper;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TripMapper tripMapper;
    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AccountService accountService;

    private Account mockAccount;
    private AccountDto mockAccountDto;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("testUser");
        mockAccount.setPassword("encodedPassword");
        mockAccount.setRole(Role.USER);

        mockAccountDto = new AccountDto();
    }

    @Test
    void whenLoadUserByUsernameSuccess_thenReturnUserDetails() {
        String username = "testUser";
        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));

        UserDetails userDetails = accountService.loadUserByUsername(username);

        assertNotNull(userDetails);
        assertEquals(username, userDetails.getUsername());
        verify(accountRepository, times(1)).findByUsername(username);
    }

    @Test
    void whenLoadUserByUsernameNotFound_thenThrowUsernameNotFound() {
        String username = "unknownUser";
        when(accountRepository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> accountService.loadUserByUsername(username));
        verify(accountRepository, times(1)).findByUsername(username);
    }

    @Test
    void whenGetAccountByUsernameSuccess_thenReturnAccountDto() {
        String username = "testUser";
        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));
        when(accountMapper.toDto(mockAccount)).thenReturn(mockAccountDto);

        AccountDto result = accountService.getAccountByUsername(username);

        assertNotNull(result);
        assertEquals(mockAccountDto, result);
        verify(accountRepository, times(1)).findByUsername(username);
        verify(accountMapper, times(1)).toDto(mockAccount);
    }

    @Test
    void whenGetAccountByUsernameNotFound_thenThrowNotFound() {
        String username = "unknownUser";
        when(accountRepository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> accountService.getAccountByUsername(username));
        verify(accountRepository, times(1)).findByUsername(username);
        verifyNoInteractions(accountMapper);
    }

    @Test
    void whenGetAccountRoleSuccess_thenReturnRole() {
        Long accountId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));

        Role resultRole = accountService.getAccountRole(accountId);

        assertNotNull(resultRole);
        assertEquals(Role.USER, resultRole);
        verify(accountRepository, times(1)).findById(accountId);
    }

    @Test
    void whenGetAccountRoleNotFound_thenThrowNotFound() {
        Long accountId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> accountService.getAccountRole(accountId));
        verify(accountRepository, times(1)).findById(accountId);
    }

    @Test
    void whenCreateAccount_thenEncodePasswordAndSave() {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setPassword("rawPassword");

        when(accountMapper.toEntity(request)).thenReturn(mockAccount);
        when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");
        when(accountRepository.save(mockAccount)).thenReturn(mockAccount);

        accountService.createAccount(request);

        verify(accountMapper, times(1)).toEntity(request);
        verify(passwordEncoder, times(1)).encode("rawPassword");
        verify(accountRepository, times(1)).save(mockAccount);
    }

    @Test
    void whenDeleteAccountById_thenDeleteFromRepository() {
        Long accountId = 1L;
        doNothing().when(accountRepository).deleteById(accountId);

        accountService.deleteAccount(accountId);

        verify(accountRepository, times(1)).deleteById(accountId);
    }

    @Test
    void whenUpdateAccountSuccess_thenUpdateAndSave() {
        String username = "testUser";
        UpdateAccountRequest request = new UpdateAccountRequest();

        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));
        when(accountRepository.save(mockAccount)).thenReturn(mockAccount);

        Account updated = accountService.updateAccount(username, request);

        assertNotNull(updated);
        verify(accountRepository, times(1)).findByUsername(username);
        verify(accountMapper, times(1)).updateEntityFromRequest(request, mockAccount);
        verify(accountRepository, times(1)).save(mockAccount);
    }

    @Test
    void whenUpdateAccountNotFound_thenThrowNotFound() {
        String username = "unknownUser";
        UpdateAccountRequest request = new UpdateAccountRequest();

        when(accountRepository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> accountService.updateAccount(username, request));
        verify(accountRepository, times(1)).findByUsername(username);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void whenDeleteAccountByUsername_thenDeleteFromRepository() {
        String username = "testUser";
        doNothing().when(accountRepository).deleteByUsername(username);

        accountService.deleteAccountByUsername(username);

        verify(accountRepository, times(1)).deleteByUsername(username);
    }

    @Test
    void whenGetAccountByIdSuccess_thenReturnAccount() {
        Long accountId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));

        Account result = accountService.getAccountById(accountId);

        assertNotNull(result);
        assertEquals(mockAccount, result);
        verify(accountRepository, times(1)).findById(accountId);
    }

    @Test
    void whenGetAccountByIdNotFound_thenThrowNotFound() {
        Long accountId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> accountService.getAccountById(accountId));
        verify(accountRepository, times(1)).findById(accountId);
    }

    @Test
    void whenGetTripsForAccountSuccess_thenReturnTripsList() {
        Long accountId = 1L;
        Trip trip = new Trip();
        TripDto tripDto = new TripDto();

        TripGroup group = new TripGroup();
        group.setTrips(List.of(trip));

        AccountTripGroup accountTripGroup = new AccountTripGroup();
        accountTripGroup.setTripGroup(group);

        mockAccount.getTrips().add(accountTripGroup);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));
        when(tripMapper.toDto(trip)).thenReturn(tripDto);

        List<TripDto> result = accountService.getTripsForAccount(accountId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(tripDto, result.get(0));
        verify(accountRepository, times(1)).findById(accountId);
        verify(tripMapper, times(1)).toDto(trip);
    }

    @Test
    void whenGetTripsForAccountNotFound_thenThrowNotFound() {
        Long accountId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> accountService.getTripsForAccount(accountId));
        verify(accountRepository, times(1)).findById(accountId);
        verifyNoInteractions(tripMapper);
    }

    @Test
    void whenConvertToDto_thenReturnDto() {
        when(accountMapper.toDto(mockAccount)).thenReturn(mockAccountDto);

        AccountDto result = accountService.convertToDto(mockAccount);

        assertNotNull(result);
        assertEquals(mockAccountDto, result);
        verify(accountMapper, times(1)).toDto(mockAccount);
    }
}