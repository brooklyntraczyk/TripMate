package __ps_5.group_planner.account.service;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.many_to_many_entities.AccountTripGroup;
import __ps_5.group_planner.trip.entity.Trip;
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

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        return AccountDetails.build(account);
    }

    public Account getAccountByUsername(String username) {
        return accountRepository.getByUsername(username);
    }

    public Role getAccountRole(Long accountId) {
        Account acc = accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + accountId + " was not found"));
        return acc.getRole();
    }

    public void createAccount(CreateAccountRequest request) {
        Account acc = new Account();
        acc.setEmail(request.getEmail());
        acc.setUsername(request.getUsername());
        acc.setPassword(passwordEncoder.encode(request.getPassword()));
        acc.setRole(request.getRole());
        acc.setGender(request.getGender());
        acc.setDob(request.getDob());
        acc.setAge(request.getAge());
        acc.setBioDescription(request.getBioDescription());
        acc.setPhoneNumber(request.getPhoneNumber());
        acc.setActivities(request.getActivities());
        accountRepository.save(acc);
    }

    @Transactional
    public void deleteAccount(Long accountId) {
        accountRepository.deleteById(accountId);
    }

    @Transactional
    public Account updateAccount(String email, UpdateAccountRequest request) {
        Account acc = accountRepository.findByEmail(email);

        if (request.getEmail() != null) acc.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) acc.setPhoneNumber(request.getPhoneNumber());
        if (request.getGender() != null) acc.setGender(request.getGender());
        if (request.getDob() != null) acc.setDob(request.getDob());
        if (request.getBioDescription() != null) acc.setBioDescription(request.getBioDescription());
        if (request.getActivities() != null) acc.setActivities(request.getActivities());

        return acc;
    }

    public AccountDto convertToDto(Account acc) {
        if (acc == null) return null;

        AccountDto dto = new AccountDto();
        dto.setId(acc.getId());
        dto.setUsername(acc.getUsername());
        return dto;
    }

    @Transactional
    public void deleteAccountByUsername(String username) {
        accountRepository.deleteByUsername(username);
    }

    public Account getAccountById(Long id) {
        return accountRepository.getReferenceById(id);
    }

    @Transactional
    public List<Trip> getTripsForAccount(Long accountId) {
        Account acc = accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + accountId + " was not found"));

        return acc.getTrips().stream()
                .map(AccountTripGroup::getTripGroup)
                .filter(group -> group != null && group.getTrip() != null)
                .map(TripGroup::getTrip)
                .toList();
    }
}
