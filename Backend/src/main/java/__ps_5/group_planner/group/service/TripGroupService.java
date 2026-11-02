package __ps_5.group_planner.group.service;

import __ps_5.group_planner.account.mapper.AccountMapper;
import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.mapper.TripGroupMapper;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.group.request.CreateTripGroupRequest;
import __ps_5.group_planner.group.request.UpdateTripGroupRequest;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroupRepository;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import __ps_5.group_planner.trip.request.CreateTripRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripGroupService {
    private final TripGroupRepository tripGroupRepository;
    private final TripRepository tripRepository;
    private final AccountTripGroupRepository accountTripGroupRepository;
    private final AccountRepository accountRepository;
    private final TripGroupMapper tripGroupMapper;
    private final TripMapper tripMapper;
    private final AccountMapper accountMapper;

    public TripGroupDto getGroupById(Long groupId) throws EntityNotFoundException {
        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));
        return convertToDto(tripGroup);
    }

    public List<TripGroupDto> getAllUserGroups(String username) throws EntityNotFoundException {
        accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));

        List<TripGroup> tripGroups = tripGroupRepository.findAllByUsername(username);
        return tripGroups.stream().map(this::convertToDto).toList();
    }

    public List<TripGroupDto> getAllGroups() {
        List<TripGroup> tripGroups = tripGroupRepository.findAll();
        return tripGroups.stream().map(this::convertToDto).toList();
    }

    public List<AccountDto> getAccountsForGroup(Long groupId) throws EntityNotFoundException {
        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));

        return tripGroup.getAccounts().stream()
                .map(accountTripGroup -> accountMapper.toDto(accountTripGroup.getAccount()))
                .toList();
    }

    @Transactional
    public Long createGroup(CreateTripGroupRequest request, String ownerUsername) throws EntityNotFoundException {
        Account owner = accountRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new EntityNotFoundException("Account with username '" + ownerUsername + "' was not found"));

        TripGroup tripGroup = tripGroupMapper.toEntity(request);
        tripGroup.setOwner(owner);
        tripGroup.setOwnerId(owner.getId());
        tripGroup.setCreatedAt(LocalDateTime.now().toString());

        tripGroupRepository.save(tripGroup);

        AccountTripGroup accGroup = new AccountTripGroup();
        accGroup.setJoinedAt(LocalDateTime.now());

        tripGroup.addAccountTripGroup(accGroup);
        owner.addAccountGroup(accGroup);

        accountTripGroupRepository.save(accGroup);

        return tripGroup.getId();
    }

    @Transactional
    public Long createTripForGroup(Long groupId, CreateTripRequest request, String username) throws EntityNotFoundException, AccessDeniedException {
        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));

        if (!tripGroup.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not have permission to add trips to this group");
        }

        Trip trip = tripMapper.toEntity(request);
        trip.setTripGroup(tripGroup);

        tripRepository.save(trip);

        return trip.getId();
    }

    @Transactional
    public void updateGroup(Long groupId, UpdateTripGroupRequest request, String username) throws EntityNotFoundException, AccessDeniedException, IllegalStateException {
        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));

        if (!tripGroup.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not the owner of this group");
        }

        String newInviteCode = request.getInviteCode();
        if (newInviteCode != null && !newInviteCode.isBlank()) {
            tripGroupRepository.findByInviteCode(newInviteCode).ifPresent(existingGroup -> {
                if (!existingGroup.getId().equals(groupId)) {
                    throw new IllegalStateException("Invite code '" + newInviteCode + "' is already in use by another group.");
                }
            });
        }

        tripGroupMapper.updateEntityFromRequest(request, tripGroup);
        tripGroupRepository.save(tripGroup);
    }

    @Transactional
    public void removeAccountFromGroup(Long groupId, String username, String ownerUsername) throws EntityNotFoundException, AccessDeniedException {
        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));

        Account acc = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));

        boolean isOwner = tripGroup.getOwner().getUsername().equals(ownerUsername);
        boolean isSelf = ownerUsername.equals(username);

        if (!isOwner && !isSelf) {
            throw new AccessDeniedException("You are not the owner of this group nor are you removing your own account");
        }

        AccountTripGroup accountTripGroup = accountTripGroupRepository
                .findByTripGroupIdAndAccountId(tripGroup.getId(), acc.getId())
                .orElseThrow(() -> new EntityNotFoundException("You are not a member of this group"));

        tripGroup.getAccounts().remove(accountTripGroup);
    }

    @Transactional
    public void deleteByIdIfOwner(Long id, String username) throws EntityNotFoundException {
        TripGroup tripGroup = tripGroupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + id + " was not found"));

        if (!tripGroup.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not the owner of this group");
        }

        tripGroupRepository.delete(tripGroup);
    }

    @Transactional
    public void addAccountToGroup(Long groupId, String accountUsername) throws EntityNotFoundException, IllegalStateException {
        Account acc = accountRepository.findByUsername(accountUsername)
                .orElseThrow(() -> new EntityNotFoundException("Account with username '" + accountUsername + "' was not found"));

        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id '" + groupId + "' was not found"));

        if (accountTripGroupRepository.existsByTripGroupIdAndAccountId(tripGroup.getId(), acc.getId())) {
            throw new IllegalStateException("Account is already added to this group.");
        }

        AccountTripGroup accGroup = new AccountTripGroup();
        accGroup.setJoinedAt(LocalDateTime.now());

        tripGroup.addAccountTripGroup(accGroup);
        acc.addAccountGroup(accGroup);

        accountTripGroupRepository.save(accGroup);
    }

    @Transactional
    public void addAccountToGroupWithInviteCode(String inviteCode, String accountUsername) throws EntityNotFoundException {
        TripGroup tripGroup = tripGroupRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new EntityNotFoundException("Group with invite code '" + inviteCode + "' was not found"));

        addAccountToGroup(tripGroup.getId(), accountUsername);
    }

    @Transactional
    public void inviteUserToGroup(Long groupId, String targetUsername, String ownerUsername)
            throws EntityNotFoundException, AccessDeniedException, IllegalStateException {

        TripGroup tripGroup = tripGroupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));

        if (!tripGroup.getOwner().getUsername().equals(ownerUsername)) {
            throw new AccessDeniedException("You are not the owner of this group");
        }

        Account targetAccount = accountRepository.findByUsername(targetUsername)
                .orElseThrow(() -> new EntityNotFoundException("Account with username '" + targetUsername + "' was not found"));

        if (accountTripGroupRepository.existsByTripGroupIdAndAccountId(tripGroup.getId(), targetAccount.getId())) {
            throw new IllegalStateException("User is already a member of this group");
        }

        AccountTripGroup accGroup = new AccountTripGroup();
        accGroup.setJoinedAt(LocalDateTime.now());

        tripGroup.addAccountTripGroup(accGroup);
        targetAccount.addAccountGroup(accGroup);

        accountTripGroupRepository.save(accGroup);
    }

    public TripGroupDto convertToDto(TripGroup tripGroup) {
        return tripGroupMapper.toDto(tripGroup);
    }
}