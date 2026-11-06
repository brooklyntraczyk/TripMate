package __ps_5.group_planner.trip.service.announcement;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.annoucements.entity.Announcement;
import __ps_5.group_planner.annoucements.mapper.AnnouncementMapper;
import __ps_5.group_planner.annoucements.repository.AnnouncementRepository;
import __ps_5.group_planner.annoucements.request.CreateAnnouncementRequest;
import __ps_5.group_planner.annoucements.request.UpdateAnnouncementRequest;
import __ps_5.group_planner.annoucements.service.AnnouncementService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AnnouncementServiceTest {

    @Mock
    private AnnouncementRepository announcementRepository;
    @Mock
    private AnnouncementMapper announcementMapper;
    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AnnouncementService announcementService;

    private Announcement mockAnnouncement;
    private Account mockAdmin;

    @BeforeEach
    void setUp() {
        mockAdmin = new Account();
        mockAdmin.setId(1L);
        mockAdmin.setUsername("adminUser");

        mockAnnouncement = new Announcement();
        mockAnnouncement.setId(10L);
        mockAnnouncement.setCreator(mockAdmin);
    }

    @Test
    void whenGetAllAnnouncementsSuccess_thenReturnList() {
        when(announcementRepository.findAll()).thenReturn(List.of(mockAnnouncement));

        List<Announcement> result = announcementService.getAllAnnouncements();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(mockAnnouncement, result.get(0));
        verify(announcementRepository, times(1)).findAll();
    }

    @Test
    void whenCreateAnnouncementSuccess_thenReturnAnnouncementId() {
        Long adminId = 1L;
        CreateAnnouncementRequest request = new CreateAnnouncementRequest();

        when(accountRepository.findById(adminId)).thenReturn(Optional.of(mockAdmin));
        when(announcementMapper.toEntity(request)).thenReturn(mockAnnouncement);
        when(announcementRepository.save(mockAnnouncement)).thenReturn(mockAnnouncement);

        Long resultId = announcementService.createAnnouncement(adminId, request);

        assertNotNull(resultId);
        assertEquals(mockAnnouncement.getId(), resultId);
        verify(accountRepository, times(1)).findById(adminId);
        verify(announcementMapper, times(1)).toEntity(request);
        verify(announcementRepository, times(1)).save(mockAnnouncement);
    }

    @Test
    void whenCreateAnnouncementAdminNotFound_thenThrowNotFound() {
        Long adminId = 1L;
        CreateAnnouncementRequest request = new CreateAnnouncementRequest();

        when(accountRepository.findById(adminId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> announcementService.createAnnouncement(adminId, request));
        verify(accountRepository, times(1)).findById(adminId);
        verifyNoInteractions(announcementMapper, announcementRepository);
    }

    @Test
    void whenUpdateAnnouncementSuccess_thenUpdateAndSave() {
        Long announcementId = 10L;
        UpdateAnnouncementRequest request = new UpdateAnnouncementRequest();
        request.setId(announcementId);

        when(announcementRepository.findById(announcementId)).thenReturn(Optional.of(mockAnnouncement));
        when(announcementRepository.save(mockAnnouncement)).thenReturn(mockAnnouncement);

        announcementService.updateAnnouncement(request);

        verify(announcementRepository, times(1)).findById(announcementId);
        verify(announcementMapper, times(1)).updateEntityFromRequest(request, mockAnnouncement);
        verify(announcementRepository, times(1)).save(mockAnnouncement);
    }

    @Test
    void whenUpdateAnnouncementNotFound_thenThrowNotFound() {
        Long announcementId = 10L;
        UpdateAnnouncementRequest request = new UpdateAnnouncementRequest();
        request.setId(announcementId);

        when(announcementRepository.findById(announcementId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> announcementService.updateAnnouncement(request));
        verify(announcementRepository, times(1)).findById(announcementId);
        verifyNoInteractions(announcementMapper);
        verify(announcementRepository, never()).save(any());
    }

    @Test
    void whenDeleteAnnouncementSuccess_thenDeleteById() {
        Long announcementId = 10L;

        when(announcementRepository.findById(announcementId)).thenReturn(Optional.of(mockAnnouncement));
        doNothing().when(announcementRepository).deleteById(announcementId);

        announcementService.deleteAnnouncement(announcementId);

        verify(announcementRepository, times(1)).findById(announcementId);
        verify(announcementRepository, times(1)).deleteById(announcementId);
    }

    @Test
    void whenDeleteAnnouncementNotFound_thenThrowNotFound() {
        Long announcementId = 10L;

        when(announcementRepository.findById(announcementId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> announcementService.deleteAnnouncement(announcementId));
        verify(announcementRepository, times(1)).findById(announcementId);
        verify(announcementRepository, never()).deleteById(any());
    }
}