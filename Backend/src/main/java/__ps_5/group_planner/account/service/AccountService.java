package __ps_5.group_planner.account.service;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.mapper.AccountMapper;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.mapper.TripMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import __ps_5.group_planner.account.request.UpdateAccountRequest;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService implements UserDetailsService {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final TripMapper tripMapper;
    private final AccountMapper accountMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        return AccountDetails.build(account);
    }

    public AccountDto getAccountByUsername(String username) throws EntityNotFoundException {
        Account acc = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));
        return convertToDto(acc);
    }

    public Role getAccountRole(Long accountId) throws EntityNotFoundException {
        Account acc = accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + accountId + " was not found"));
        return acc.getRole();
    }

    @Transactional
    public void createAccount(CreateAccountRequest request) {
        Account acc = accountMapper.toEntity(request);
        acc.setPassword(passwordEncoder.encode(request.getPassword()));
        accountRepository.save(acc);
    }

    @Transactional
    public void deleteAccount(Long accountId) {
        accountRepository.deleteById(accountId);
    }

    @Transactional
    public Account updateAccount(String username, UpdateAccountRequest request) throws EntityNotFoundException {
        Account acc = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account with username " + username + " was not found"));

        accountMapper.updateEntityFromRequest(request, acc);
        accountRepository.save(acc);

        return acc;
    }

    @Transactional
    public void deleteAccountByUsername(String username) {
        accountRepository.deleteByUsername(username);
    }

    public Account getAccountById(Long id) throws EntityNotFoundException {
        return accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + id + " was not found"));
    }

    @Transactional
    public List<TripDto> getTripsForAccount(Long accountId) throws EntityNotFoundException {
        Account acc = accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + accountId + " was not found"));

        return acc.getTrips().stream()
                .map(AccountTripGroup::getTripGroup)
                .filter(group -> group != null && group.getTrips() != null)
                .flatMap(group -> group.getTrips().stream())
                .map(tripMapper::toDto)
                .toList();
    }

    public AccountDto convertToDto(Account acc) {
        return accountMapper.toDto(acc);
    }
}