package __ps_5.group_planner.trip.service.preferences;

import __ps_5.group_planner.account.dto.PreferencesDto;
import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.entity.Preferences;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.repository.PreferencesRepository;
import __ps_5.group_planner.account.request.PreferencesRequest;
import __ps_5.group_planner.account.service.PreferencesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreferencesServiceTest {

    @Mock
    private PreferencesRepository preferencesRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private PreferencesService preferencesService;

    private Account mockAccount;
    private Preferences mockPreferences;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("testUser");

        mockPreferences = new Preferences();
        mockPreferences.setId(5L);
        mockPreferences.setAccount(mockAccount);
        mockPreferences.setCountries("Italy");
        mockPreferences.setBudget("1000");
    }

    private PreferencesRequest fullRequest() {
        PreferencesRequest request = new PreferencesRequest();
        request.setCountries("Japan");
        request.setUsStates("Iowa");
        request.setGroupSize("4");
        request.setBudget("3000");
        request.setGender("any");
        request.setSeason("Summer");
        request.setTime("7 days");
        request.setDogs("yes");
        request.setAge("20-30");
        request.setActivities("hiking");
        return request;
    }

    @Test
    void whenSavePreferencesForNewAccount_thenNewRecordIsCreatedFromRequest() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.empty());
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(preferencesRepository.save(any(Preferences.class))).thenAnswer(inv -> {
            Preferences saved = inv.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        PreferencesDto result = preferencesService.savePreferences("testUser", fullRequest());

        assertThat(result.getId()).isEqualTo(7L);
        assertThat(result.getAccountId()).isEqualTo(1L);
        assertThat(result.getCountries()).isEqualTo("Japan");
        assertThat(result.getUsStates()).isEqualTo("Iowa");
        assertThat(result.getGroupSize()).isEqualTo("4");
        assertThat(result.getBudget()).isEqualTo("3000");
        assertThat(result.getGender()).isEqualTo("any");
        assertThat(result.getSeason()).isEqualTo("Summer");
        assertThat(result.getTime()).isEqualTo("7 days");
        assertThat(result.getDogs()).isEqualTo("yes");
        assertThat(result.getAge()).isEqualTo("20-30");
        assertThat(result.getActivities()).isEqualTo("hiking");
    }

    @Test
    void whenSavePreferencesForExistingAccount_thenSameRecordIsUpdated() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.of(mockPreferences));
        when(preferencesRepository.save(any(Preferences.class))).thenAnswer(inv -> inv.getArgument(0));

        PreferencesDto result = preferencesService.savePreferences("testUser", fullRequest());

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getCountries()).isEqualTo("Japan");
        verify(accountRepository, never()).findByUsername(any());
        verify(preferencesRepository, times(1)).save(mockPreferences);
    }

    @Test
    void whenSavePreferencesWithMissingFields_thenThoseFieldsAreCleared() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.of(mockPreferences));
        when(preferencesRepository.save(any(Preferences.class))).thenAnswer(inv -> inv.getArgument(0));

        PreferencesDto result = preferencesService.savePreferences("testUser", new PreferencesRequest());

        assertThat(result.getCountries()).isNull();
        assertThat(result.getBudget()).isNull();
    }

    @Test
    void whenSavePreferencesForUnknownAccount_thenThrowNotFound() {
        when(preferencesRepository.findByAccountUsername("ghost")).thenReturn(Optional.empty());
        when(accountRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> preferencesService.savePreferences("ghost", fullRequest()))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND))
                .hasMessageContaining("Account not found");

        verify(preferencesRepository, never()).save(any());
    }

    @Test
    void whenSavePreferences_thenSavedEntityIsLinkedToAccount() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.empty());
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(preferencesRepository.save(any(Preferences.class))).thenAnswer(inv -> inv.getArgument(0));

        preferencesService.savePreferences("testUser", fullRequest());

        ArgumentCaptor<Preferences> captor = ArgumentCaptor.forClass(Preferences.class);
        verify(preferencesRepository).save(captor.capture());
        assertThat(captor.getValue().getAccount()).isSameAs(mockAccount);
    }

    @Test
    void whenGetPreferences_thenReturnDto() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.of(mockPreferences));

        PreferencesDto result = preferencesService.getPreferences("testUser");

        assertThat(result.getId()).isEqualTo(5L);
        assertThat(result.getAccountId()).isEqualTo(1L);
        assertThat(result.getCountries()).isEqualTo("Italy");
    }

    @Test
    void whenGetPreferencesNotSet_thenThrowNotFound() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> preferencesService.getPreferences("testUser"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND))
                .hasMessageContaining("Preferences not set");
    }

    @Test
    void whenListAllPreferences_thenReturnEveryDto() {
        Account other = new Account();
        other.setId(2L);
        other.setUsername("other");
        Preferences second = new Preferences();
        second.setId(6L);
        second.setAccount(other);
        when(preferencesRepository.findAll()).thenReturn(List.of(mockPreferences, second));

        List<PreferencesDto> result = preferencesService.listAllPreferences();

        assertThat(result).extracting(PreferencesDto::getId).containsExactly(5L, 6L);
        assertThat(result).extracting(PreferencesDto::getAccountId).containsExactly(1L, 2L);
    }

    @Test
    void whenListAllPreferencesAndNoneExist_thenReturnEmptyList() {
        when(preferencesRepository.findAll()).thenReturn(List.of());

        assertThat(preferencesService.listAllPreferences()).isEmpty();
    }

    @Test
    void whenDeletePreferences_thenRecordIsDeleted() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.of(mockPreferences));

        preferencesService.deletePreferences("testUser");

        verify(preferencesRepository, times(1)).delete(mockPreferences);
    }

    @Test
    void whenDeletePreferencesNotSet_thenThrowNotFound() {
        when(preferencesRepository.findByAccountUsername("testUser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> preferencesService.deletePreferences("testUser"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(preferencesRepository, never()).delete(any());
    }
}
