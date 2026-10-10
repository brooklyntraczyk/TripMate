package __ps_5.group_planner.group.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.group.dto.GroupDto;
import __ps_5.group_planner.group.entity.Group;
import __ps_5.group_planner.group.mapper.GroupMapper;
import __ps_5.group_planner.group.repository.GroupRepository;
import __ps_5.group_planner.group.request.CreateGroupRequest;
import __ps_5.group_planner.group.request.UpdateGroupRequest;
import __ps_5.group_planner.many_to_many_entities.AccountGroup;
import __ps_5.group_planner.many_to_many_entities.AccountGroupRepository;
import __ps_5.group_planner.trip.entity.Trip;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {
    private final GroupRepository groupRepository;
    private final AccountGroupRepository accountGroupRepository;
    private final AccountRepository accountRepository;
    private final GroupMapper groupMapper;

    public GroupDto getGroupById(Long groupId) throws EntityNotFoundException {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + groupId + " was not found"));
        return convertToDto(group);
    }

    public List<GroupDto> getAllGroups() {
        List<Group> groups = groupRepository.findAll();
        return groups.stream().map(this::convertToDto).toList();
    }

    @Transactional
    public void updateGroup(Long id, UpdateGroupRequest request) throws EntityNotFoundException{
        Group group = groupRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Group with id " + id + " was not found"));
        groupMapper.updateEntityFromRequest(request, group);
        groupRepository.save(group);
    }

    @Transactional
    public Long createGroup(CreateGroupRequest request) {
        Group group = groupMapper.toEntity(request);
        groupRepository.save(group);
        return group.getId();
    }

    @Transactional
    public void deleteByGroupName(Long id) {
        groupRepository.deleteById(id);
    }

    @Transactional
    public void addAccountToGroup(String groupName, String accountUsername) {
        Account acc = accountRepository.findByUsername(accountUsername)
                .orElseThrow(() -> new EntityNotFoundException("Account with username '" + accountUsername + "' was not found"));

        Group group = groupRepository.findByGroupName(groupName)
                .orElseThrow(() -> new EntityNotFoundException("Trip with name '" + groupName + "' was not found"));

        if (accountGroupRepository.existsByGroupIdAndAccountId(group.getId(), acc.getId())) {
            throw new IllegalStateException("Account is already added to this trip.");
        }

        AccountGroup accGroup = new AccountGroup();
        accGroup.setJoinedAt(LocalDateTime.now());

        group.addAccountGroup(accGroup);
        acc.addAccountGroup(accGroup);

        accountGroupRepository.save(accGroup);
    }

    public GroupDto convertToDto(Group group) {
        return groupMapper.toDto(group);
    }
}
