package __ps_5.group_planner.group.service;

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
import jakarta.persistence.Entity;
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
    private final AccountTripGroupRepository accountTripGroupRepository;
    private final AccountRepository accountRepository;
    private final TripGroupMapper tripGroupMapper;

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

    @Transactional
    public Long createGroup(CreateTripGroupRequest request, String ownerUsername) throws EntityNotFoundException {
        Account owner = accountRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new EntityNotFoundException("Account with username '" + ownerUsername + "' was not found"));

        TripGroup tripGroup = tripGroupMapper.toEntity(request);
        tripGroup.setOwner(owner);
        tripGroupRepository.save(tripGroup);
        return tripGroup.getId();
    }

    @Transactional
    public void updateGroup(UpdateTripGroupRequest request, String username) throws EntityNotFoundException, AccessDeniedException {
        TripGroup tripGroup = tripGroupRepository.findById(request.getId())
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + request.getId() + " was not found"));

        if (!tripGroup.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not the owner of this group");
        }

        tripGroupMapper.updateEntityFromRequest(request, tripGroup);
        tripGroupRepository.save(tripGroup);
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
    public void addAccountToGroup(String groupName, String accountUsername) throws EntityNotFoundException, IllegalStateException {
        Account acc = accountRepository.findByUsername(accountUsername)
                .orElseThrow(() -> new EntityNotFoundException("Account with username '" + accountUsername + "' was not found"));

        TripGroup tripGroup = tripGroupRepository.findByGroupName(groupName)
                .orElseThrow(() -> new EntityNotFoundException("Trip with name '" + groupName + "' was not found"));

        if (accountTripGroupRepository.existsByTripGroupIdAndAccountId(tripGroup.getId(), acc.getId())) {
            throw new IllegalStateException("Account is already added to this trip.");
        }

        AccountTripGroup accGroup = new AccountTripGroup();
        accGroup.setJoinedAt(LocalDateTime.now());

        tripGroup.addAccountTripGroup(accGroup);
        acc.addAccountGroup(accGroup);

        accountTripGroupRepository.save(accGroup);
    }

    public TripGroupDto convertToDto(TripGroup tripGroup) {
        return tripGroupMapper.toDto(tripGroup);
    }
}