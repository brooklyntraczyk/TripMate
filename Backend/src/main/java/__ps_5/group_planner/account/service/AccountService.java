package __ps_5.group_planner.account.service;

import __ps_5.group_planner.account.dto.AccountDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.many_to_many_entities.AccountTrip;
import __ps_5.group_planner.many_to_many_entities.AccountTripRepository;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.repository.TripRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import __ps_5.group_planner.account.request.UpdateAccountRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AccountService implements UserDetailsService {
    private final AccountRepository accountRepository;
    private final TripRepository tripRepository;
    private final AccountTripRepository accountTripRepository;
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

    public void addAccountTrip(Long tripId, Long accountId) {
        Trip trip = tripRepository.getReferenceById(tripId);
        Account acc = accountRepository.getReferenceById(accountId);
        AccountTrip accountTrip = new AccountTrip(acc, trip);
        accountTripRepository.save(accountTrip);
    }

    public void removeAccountTrip(Long accountTripId) {
        accountRepository.deleteById(accountTripId);
    }

    @Transactional
    public void deleteAccountByUsername(String username) {
        accountRepository.deleteByUsername(username);
    }

    public Account getAccountById(Long id) {
        return accountRepository.getReferenceById(id);
    }
}
