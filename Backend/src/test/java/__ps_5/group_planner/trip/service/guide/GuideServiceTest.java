package __ps_5.group_planner.trip.service.guide;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.guide.dto.GuideDto;
import __ps_5.group_planner.guide.entity.Guide;
import __ps_5.group_planner.guide.mapper.GuideMapper;
import __ps_5.group_planner.guide.repository.GuideRepository;
import __ps_5.group_planner.guide.request.GuideRequest;
import __ps_5.group_planner.guide.service.GuideService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuideServiceTest {

    @Mock
    private GuideRepository guideRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private GuideMapper guideMapper;

    @InjectMocks
    private GuideService guideService;

    private Account callerAccount;
    private Account coGuideAccount;
    private Guide mockGuide;
    private GuideDto mockGuideDto;

    @BeforeEach
    void setUp() {
        callerAccount = new Account();
        callerAccount.setId(1L);
        callerAccount.setUsername("guideUser");
        callerAccount.setRole(Role.GUIDE);

        coGuideAccount = new Account();
        coGuideAccount.setId(2L);
        coGuideAccount.setUsername("coGuide");
        coGuideAccount.setRole(Role.GUIDE);

        mockGuide = new Guide();
        mockGuide.setId(10L);
        mockGuide.setTitle("Rome Tour");

        mockGuideDto = new GuideDto();
        mockGuideDto.setId(10L);
        mockGuideDto.setTitle("Rome Tour");
    }

    private GuideRequest request(String title) {
        GuideRequest request = new GuideRequest();
        request.setTitle(title);
        return request;
    }

    @Test
    void whenGetAllGuidesWithoutTitle_thenReturnEveryGuide() {
        when(guideRepository.findAll()).thenReturn(List.of(mockGuide));
        when(guideMapper.toDto(mockGuide)).thenReturn(mockGuideDto);

        List<GuideDto> result = guideService.getAllGuides(null);

        assertThat(result).containsExactly(mockGuideDto);
        verify(guideRepository, never()).findByTitleContainingIgnoreCase(any());
    }

    @Test
    void whenGetAllGuidesWithBlankTitle_thenReturnEveryGuide() {
        when(guideRepository.findAll()).thenReturn(List.of(mockGuide));
        when(guideMapper.toDto(mockGuide)).thenReturn(mockGuideDto);

        assertThat(guideService.getAllGuides("   ")).hasSize(1);

        verify(guideRepository, times(1)).findAll();
    }

    @Test
    void whenGetAllGuidesWithTitle_thenSearchUsesTrimmedTitle() {
        when(guideRepository.findByTitleContainingIgnoreCase("rome")).thenReturn(List.of(mockGuide));
        when(guideMapper.toDto(mockGuide)).thenReturn(mockGuideDto);

        List<GuideDto> result = guideService.getAllGuides("  rome ");

        assertThat(result).hasSize(1);
        verify(guideRepository, never()).findAll();
    }

    @Test
    void whenGetAllGuidesAndNoneMatch_thenReturnEmptyList() {
        when(guideRepository.findByTitleContainingIgnoreCase("zzz")).thenReturn(List.of());

        assertThat(guideService.getAllGuides("zzz")).isEmpty();
    }

    @Test
    void whenGetGuideById_thenReturnGuide() {
        when(guideRepository.findById(10L)).thenReturn(Optional.of(mockGuide));
        when(guideMapper.toDto(mockGuide)).thenReturn(mockGuideDto);

        assertThat(guideService.getGuideById(10L)).isSameAs(mockGuideDto);
    }

    @Test
    void whenGetGuideByIdNotFound_thenThrowEntityNotFound() {
        when(guideRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> guideService.getGuideById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Guide not found");
    }

    @Test
    void whenGetMyGuide_thenReturnGuideOfCaller() {
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.of(mockGuide));
        when(guideMapper.toDto(mockGuide)).thenReturn(mockGuideDto);

        assertThat(guideService.getMyGuide("guideUser")).isSameAs(mockGuideDto);
    }

    @Test
    void whenGetMyGuideAndNoneExists_thenThrowEntityNotFound() {
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> guideService.getMyGuide("guideUser"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("You have not created a guide location yet");
    }

    @Test
    void whenCreateGuide_thenCallerIsAddedAndTitleIsTrimmed() {
        GuideRequest request = request("  Rome Tour  ");
        request.setPictures(List.of("pic1"));
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(false);
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());
        when(guideRepository.save(any(Guide.class))).thenAnswer(inv -> {
            Guide saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        Long id = guideService.createGuide(request, "guideUser");

        assertThat(id).isEqualTo(10L);
        ArgumentCaptor<Guide> captor = ArgumentCaptor.forClass(Guide.class);
        verify(guideRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Rome Tour");
        assertThat(captor.getValue().getPictures()).containsExactly("pic1");
        assertThat(captor.getValue().getGuideUsers()).containsExactly(callerAccount);
    }

    @Test
    void whenCreateGuideWithoutPictures_thenPicturesDefaultToEmptyList() {
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(false);
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());
        when(guideRepository.save(any(Guide.class))).thenAnswer(inv -> inv.getArgument(0));

        guideService.createGuide(request("No Pictures"), "guideUser");

        ArgumentCaptor<Guide> captor = ArgumentCaptor.forClass(Guide.class);
        verify(guideRepository).save(captor.capture());
        assertThat(captor.getValue().getPictures()).isEmpty();
    }

    @Test
    void whenCreateGuideWhenCallerAlreadyHasOne_thenThrowIllegalState() {
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(true);

        assertThatThrownBy(() -> guideService.createGuide(request("Second"), "guideUser"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("You already have a guide location");

        verify(guideRepository, never()).save(any());
    }

    @Test
    void whenCreateGuideWithCoGuide_thenBothAccountsAreLinked() {
        GuideRequest request = request("Shared");
        request.setGuideUsers(List.of("coGuide"));
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(false);
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));
        when(accountRepository.findByUsername("coGuide")).thenReturn(Optional.of(coGuideAccount));
        when(guideRepository.findByGuideUsers_Username(any())).thenReturn(Optional.empty());
        when(guideRepository.save(any(Guide.class))).thenAnswer(inv -> inv.getArgument(0));

        guideService.createGuide(request, "guideUser");

        ArgumentCaptor<Guide> captor = ArgumentCaptor.forClass(Guide.class);
        verify(guideRepository).save(captor.capture());
        assertThat(captor.getValue().getGuideUsers()).containsExactly(callerAccount, coGuideAccount);
    }

    @Test
    void whenCreateGuideListsCallerAgain_thenCallerIsOnlyLookedUpOnce() {
        GuideRequest request = request("Duplicate");
        request.setGuideUsers(List.of("guideUser"));
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(false);
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());
        when(guideRepository.save(any(Guide.class))).thenAnswer(inv -> inv.getArgument(0));

        guideService.createGuide(request, "guideUser");

        verify(accountRepository, times(1)).findByUsername("guideUser");
    }

    @Test
    void whenCreateGuideWithNonGuideUser_thenThrowIllegalArgument() {
        Account traveler = new Account();
        traveler.setId(3L);
        traveler.setUsername("traveler");
        traveler.setRole(Role.USER);
        GuideRequest request = request("Bad");
        request.setGuideUsers(List.of("traveler"));
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(false);
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());
        when(accountRepository.findByUsername("traveler")).thenReturn(Optional.of(traveler));

        assertThatThrownBy(() -> guideService.createGuide(request, "guideUser"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("traveler is not a guide");

        verify(guideRepository, never()).save(any());
    }

    @Test
    void whenCreateGuideWithUnknownUser_thenThrowEntityNotFound() {
        GuideRequest request = request("Ghost");
        request.setGuideUsers(List.of("ghost"));
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(false);
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());
        when(accountRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> guideService.createGuide(request, "guideUser"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Account not found: ghost");
    }

    @Test
    void whenCreateGuideWithUserOnAnotherGuide_thenThrowIllegalState() {
        Guide other = new Guide();
        other.setId(77L);
        GuideRequest request = request("Steal");
        request.setGuideUsers(List.of("coGuide"));
        when(guideRepository.existsByGuideUsers_Username("guideUser")).thenReturn(false);
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());
        when(accountRepository.findByUsername("coGuide")).thenReturn(Optional.of(coGuideAccount));
        when(guideRepository.findByGuideUsers_Username("coGuide")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> guideService.createGuide(request, "guideUser"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("coGuide already belongs to another guide location");
    }

    @Test
    void whenUpdateMyGuide_thenFieldsAreReplacedAndSaved() {
        GuideRequest request = request("New Title");
        request.setDescription("New description");
        request.setLocation("Florence");
        request.setActivities("wine");
        request.setLink("https://example.com");
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.of(mockGuide));
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));

        guideService.updateMyGuide(request, "guideUser");

        assertThat(mockGuide.getTitle()).isEqualTo("New Title");
        assertThat(mockGuide.getDescription()).isEqualTo("New description");
        assertThat(mockGuide.getLocation()).isEqualTo("Florence");
        assertThat(mockGuide.getActivities()).isEqualTo("wine");
        assertThat(mockGuide.getLink()).isEqualTo("https://example.com");
        verify(guideRepository, times(1)).save(mockGuide);
    }

    @Test
    void whenUpdateMyGuideKeepsExistingMember_thenItIsNotTreatedAsAnotherGuide() {
        // the caller's own guide is returned by the "already belongs" lookup, which must be allowed
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.of(mockGuide));
        when(accountRepository.findByUsername("guideUser")).thenReturn(Optional.of(callerAccount));

        guideService.updateMyGuide(request("Same Guide"), "guideUser");

        verify(guideRepository, times(1)).save(mockGuide);
    }

    @Test
    void whenUpdateMyGuideAndNoneExists_thenThrowEntityNotFound() {
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> guideService.updateMyGuide(request("X"), "guideUser"))
                .isInstanceOf(EntityNotFoundException.class);

        verify(guideRepository, never()).save(any());
    }

    @Test
    void whenDeleteMyGuide_thenGuideIsDeleted() {
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.of(mockGuide));

        guideService.deleteMyGuide("guideUser");

        verify(guideRepository, times(1)).delete(mockGuide);
    }

    @Test
    void whenDeleteMyGuideAndNoneExists_thenThrowEntityNotFound() {
        when(guideRepository.findByGuideUsers_Username("guideUser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> guideService.deleteMyGuide("guideUser"))
                .isInstanceOf(EntityNotFoundException.class);

        verify(guideRepository, never()).delete(any());
    }
}
