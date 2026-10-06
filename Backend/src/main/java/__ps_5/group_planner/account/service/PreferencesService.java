package __ps_5.group_planner.account.service;

import __ps_5.group_planner.account.dto.PreferencesDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.entity.Preferences;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.repository.PreferencesRepository;
import __ps_5.group_planner.account.request.PreferencesRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PreferencesService {
    private final PreferencesRepository preferencesRepository;
    private final AccountRepository accountRepository;

    // Creates the preferences row if the user has none yet, otherwise updates it in place.
    public PreferencesDto savePreferences(String username, PreferencesRequest request) {
        Preferences prefs = preferencesRepository.findByAccountUsername(username)
                .orElseGet(() -> {
                    Account account = accountRepository.findByUsername(username)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
                    Preferences newPrefs = new Preferences();
                    newPrefs.setAccount(account);
                    return newPrefs;
                });

        prefs.setCountries(request.getCountries());
        prefs.setUsStates(request.getUsStates());
        prefs.setGroupSize(request.getGroupSize());
        prefs.setBudget(request.getBudget());
        prefs.setGender(request.getGender());
        prefs.setSeason(request.getSeason());
        prefs.setTime(request.getTime());
        prefs.setDogs(request.getDogs());
        prefs.setAge(request.getAge());
        prefs.setActivities(request.getActivities());

        return convertToDto(preferencesRepository.save(prefs));
    }

    public PreferencesDto getPreferences(String username) {
        Preferences prefs = preferencesRepository.findByAccountUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Preferences not set for this account"));
        return convertToDto(prefs);
    }

    public List<PreferencesDto> listAllPreferences() {
        return preferencesRepository.findAll().stream()
                .map(this::convertToDto)
                .toList();
    }

    public void deletePreferences(String username) {
        Preferences prefs = preferencesRepository.findByAccountUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Preferences not set for this account"));
        preferencesRepository.delete(prefs);
    }

    private PreferencesDto convertToDto(Preferences prefs) {
        PreferencesDto dto = new PreferencesDto();
        dto.setId(prefs.getId());
        dto.setAccountId(prefs.getAccount().getId());
        dto.setCountries(prefs.getCountries());
        dto.setUsStates(prefs.getUsStates());
        dto.setGroupSize(prefs.getGroupSize());
        dto.setBudget(prefs.getBudget());
        dto.setGender(prefs.getGender());
        dto.setSeason(prefs.getSeason());
        dto.setTime(prefs.getTime());
        dto.setDogs(prefs.getDogs());
        dto.setAge(prefs.getAge());
        dto.setActivities(prefs.getActivities());
        return dto;
    }
}