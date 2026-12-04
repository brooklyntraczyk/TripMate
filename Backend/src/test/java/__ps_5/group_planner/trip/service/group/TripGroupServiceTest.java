package __ps_5.group_planner.trip.service.group;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.mapper.AccountMapper;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.chat.service.ChatService;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.mapper.TripGroupMapper;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.group.service.TripGroupService;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroupRepository;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TripGroupServiceTest {

    @Mock
    private TripGroupRepository tripGroupRepository;
    @Mock
    private TripRepository tripRepository;
    @Mock
    private AccountTripGroupRepository accountTripGroupRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TripGroupMapper tripGroupMapper;
    @Mock
    private TripMapper tripMapper;
    @Mock
    private AccountMapper accountMapper;
    @Mock
    private ChatService chatService;

    @InjectMocks
    private TripGroupService tripGroupService;

    private TripGroup mockGroup;
    private TripGroupDto mockGroupDto;
    private Account mockAccount;
    private Trip mockTrip;
    private TripDto mockTripDto;
    private AccountDto mockAccountDto;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("ownerUser");

        mockGroup = new TripGroup();
        mockGroup.setId(1L);
        mockGroup.setOwner(mockAccount);
        mockGroup.setAccounts(new ArrayList<>());
        mockGroup.setNumOfMembers(1);
        mockGroup.setMaxMembers(5);

        mockGroupDto = new TripGroupDto();

        mockTrip = new Trip();
        mockTrip.setId(10L);

        mockTripDto = new TripDto();
        mockAccountDto = new AccountDto();
    }

    @Test
    void whenGetGroupByIdSuccess_thenReturnGroupDto() {
        Long groupId = 1L;
        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(tripGroupMapper.toDto(mockGroup)).thenReturn(mockGroupDto);

        TripGroupDto result = tripGroupService.getGroupById(groupId);

        assertNotNull(result);
        assertEquals(mockGroupDto, result);
        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(tripGroupMapper, times(1)).toDto(mockGroup);
    }

    @Test
    void whenGetGroupByIdNotFound_thenThrowNotFound() {
        Long groupId = 1L;
        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tripGroupService.getGroupById(groupId));
        verify(tripGroupRepository, times(1)).findById(groupId);
        verifyNoInteractions(tripGroupMapper);
    }

    @Test
    void whenGetAllUserGroupsSuccess_thenReturnList() {
        String username = "ownerUser";
        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));
        when(tripGroupRepository.findAllByUsername(username)).thenReturn(List.of(mockGroup));
        when(tripGroupMapper.toDto(mockGroup)).thenReturn(mockGroupDto);

        List<TripGroupDto> result = tripGroupService.getAllUserGroups(username);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(accountRepository, times(1)).findByUsername(username);
        verify(tripGroupRepository, times(1)).findAllByUsername(username);
    }

    @Test
    void whenGetAllUserGroupsAccountNotFound_thenThrowNotFound() {
        String username = "unknownUser";
        when(accountRepository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tripGroupService.getAllUserGroups(username));
        verify(accountRepository, times(1)).findByUsername(username);
        verifyNoInteractions(tripGroupRepository);
    }

    @Test
    void whenGetAllGroupTripsSuccess_thenReturnTripsList() {
        Long groupId = 1L;
        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(tripRepository.findAllByTripGroupId(groupId)).thenReturn(List.of(mockTrip));
        when(tripMapper.toDto(mockTrip)).thenReturn(mockTripDto);

        List<TripDto> result = tripGroupService.getAllGroupTrips(groupId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(tripRepository, times(1)).findAllByTripGroupId(groupId);
        verify(tripMapper, times(1)).toDto(mockTrip);
    }

    @Test
    void whenGetAllGroupsSuccess_thenReturnAllGroups() {
        when(tripGroupRepository.findAll()).thenReturn(List.of(mockGroup));
        when(tripGroupMapper.toDto(mockGroup)).thenReturn(mockGroupDto);

        List<TripGroupDto> result = tripGroupService.getAllGroups();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tripGroupRepository, times(1)).findAll();
    }

    @Test
    void whenGetAccountsForGroupSuccess_thenReturnAccountsList() {
        Long groupId = 1L;
        AccountTripGroup accTripGroup = new AccountTripGroup();
        accTripGroup.setAccount(mockAccount);
        mockGroup.getAccounts().add(accTripGroup);

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(accountMapper.toDto(mockAccount)).thenReturn(mockAccountDto);

        List<AccountDto> result = tripGroupService.getAccountsForGroup(groupId);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(accountMapper, times(1)).toDto(mockAccount);
    }

    @Test
    void whenCreateGroupSuccess_thenReturnGroupId() {
        CreateTripGroupRequest request = new CreateTripGroupRequest();
        String username = "ownerUser";

        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));
        when(tripGroupMapper.toEntity(request)).thenReturn(mockGroup);
        when(tripGroupRepository.save(mockGroup)).thenReturn(mockGroup);
        when(accountTripGroupRepository.save(any(AccountTripGroup.class))).thenReturn(new AccountTripGroup());

        Long resultId = tripGroupService.createGroup(request, username);

        assertNotNull(resultId);
        assertEquals(mockGroup.getId(), resultId);
        verify(accountRepository, times(1)).findByUsername(username);
        verify(tripGroupRepository, times(1)).save(mockGroup);
        verify(accountTripGroupRepository, times(1)).save(any(AccountTripGroup.class));
    }

    @Test
    void whenCreateTripForGroupSuccess_thenReturnTripId() {
        Long groupId = 1L;
        CreateTripRequest request = new CreateTripRequest();
        String username = "ownerUser";

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(tripMapper.toEntity(request)).thenReturn(mockTrip);
        when(tripRepository.save(mockTrip)).thenReturn(mockTrip);

        Long resultId = tripGroupService.createTripForGroup(groupId, request, username);

        assertNotNull(resultId);
        assertEquals(mockTrip.getId(), resultId);
        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(tripRepository, times(1)).save(mockTrip);
    }

    @Test
    void whenCreateTripForGroupAccessDenied_thenThrowAccessDenied() {
        Long groupId = 1L;
        CreateTripRequest request = new CreateTripRequest();
        String username = "unauthorizedUser";

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));

        assertThrows(AccessDeniedException.class, () -> tripGroupService.createTripForGroup(groupId, request, username));
        verify(tripGroupRepository, times(1)).findById(groupId);
        verifyNoInteractions(tripMapper, tripRepository);
    }

    @Test
    void whenUpdateGroupSuccess_thenSaveGroup() {
        Long groupId = 1L;
        UpdateTripGroupRequest request = new UpdateTripGroupRequest();
        request.setInviteCode("NEWCODE");
        String username = "ownerUser";

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(tripGroupRepository.findByInviteCode("NEWCODE")).thenReturn(Optional.empty());

        tripGroupService.updateGroup(groupId, request, username);

        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(tripGroupRepository, times(1)).findByInviteCode("NEWCODE");
        verify(tripGroupMapper, times(1)).updateEntityFromRequest(request, mockGroup);
        verify(tripGroupRepository, times(1)).save(mockGroup);
    }

    @Test
    void whenUpdateGroupInviteCodeConflict_thenThrowIllegalState() {
        Long groupId = 1L;
        UpdateTripGroupRequest request = new UpdateTripGroupRequest();
        request.setInviteCode("EXISTINGCODE");
        String username = "ownerUser";

        TripGroup otherGroup = new TripGroup();
        otherGroup.setId(2L);

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(tripGroupRepository.findByInviteCode("EXISTINGCODE")).thenReturn(Optional.of(otherGroup));

        assertThrows(IllegalStateException.class, () -> tripGroupService.updateGroup(groupId, request, username));
        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(tripGroupRepository, times(1)).findByInviteCode("EXISTINGCODE");
        verify(tripGroupRepository, never()).save(any());
    }

    @Test
    void whenRemoveAccountFromGroupSuccess_thenRemoveAccount() {
        Long groupId = 1L;
        String username = "ownerUser";
        String ownerUsername = "ownerUser";

        AccountTripGroup accGroup = new AccountTripGroup();
        accGroup.setAccount(mockAccount);
        mockGroup.getAccounts().add(accGroup);

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));
        when(accountTripGroupRepository.findByTripGroupIdAndAccountId(groupId, mockAccount.getId()))
                .thenReturn(Optional.of(accGroup));

        tripGroupService.removeAccountFromGroup(groupId, username, ownerUsername);

        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(accountRepository, times(1)).findByUsername(username);
        verify(accountTripGroupRepository, times(1)).findByTripGroupIdAndAccountId(groupId, mockAccount.getId());
        assertTrue(mockGroup.getAccounts().isEmpty());
    }

    @Test
    void whenRemoveAccountFromGroupAccessDenied_thenThrowAccessDenied() {
        Long groupId = 1L;
        String username = "memberUser";
        String ownerUsername = "outsiderUser";

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));

        assertThrows(AccessDeniedException.class, () -> tripGroupService.removeAccountFromGroup(groupId, username, ownerUsername));
        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(accountRepository, times(1)).findByUsername(username);
        verifyNoInteractions(accountTripGroupRepository);
    }

    @Test
    void whenDeleteByIdIfOwnerSuccess_thenDeleteGroup() {
        Long groupId = 1L;
        String username = "ownerUser";

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));

        tripGroupService.deleteByIdIfOwner(groupId, username);

        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(chatService, times(1)).deleteChatForGroup(groupId);
        verify(tripGroupRepository, times(1)).delete(mockGroup);
    }

    @Test
    void whenDeleteByIdIfOwnerAccessDenied_thenThrowAccessDenied() {
        Long groupId = 1L;
        String username = "unauthorizedUser";

        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));

        assertThrows(AccessDeniedException.class, () -> tripGroupService.deleteByIdIfOwner(groupId, username));
        verify(tripGroupRepository, times(1)).findById(groupId);
        verify(tripGroupRepository, never()).delete(any());
    }

    @Test
    void whenAddAccountToGroupAlreadyExists_thenThrowIllegalState() {
        Long groupId = 1L;
        String username = "existingUser";

        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));
        when(tripGroupRepository.findById(groupId)).thenReturn(Optional.of(mockGroup));
        when(accountTripGroupRepository.existsByTripGroupIdAndAccountId(groupId, mockAccount.getId())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> tripGroupService.addAccountToGroup(groupId, username));
        verify(accountTripGroupRepository, times(1)).existsByTripGroupIdAndAccountId(groupId, mockAccount.getId());
        verify(accountTripGroupRepository, never()).save(any());
    }

    @Test
    void whenAddAccountToGroupWithInviteCodeSuccess_thenAddAccount() {
        String inviteCode = "INVITE123";
        String username = "newUser";

        when(tripGroupRepository.findByInviteCode(inviteCode)).thenReturn(Optional.of(mockGroup));
        when(tripGroupRepository.findById(mockGroup.getId())).thenReturn(Optional.of(mockGroup));
        when(accountRepository.findByUsername(username)).thenReturn(Optional.of(mockAccount));
        when(accountTripGroupRepository.existsByTripGroupIdAndAccountId(mockGroup.getId(), mockAccount.getId())).thenReturn(false);

        tripGroupService.addAccountToGroupWithInviteCode(inviteCode, username);

        verify(tripGroupRepository, times(1)).findByInviteCode(inviteCode);
        verify(accountRepository, times(1)).findByUsername(username);
    }
}