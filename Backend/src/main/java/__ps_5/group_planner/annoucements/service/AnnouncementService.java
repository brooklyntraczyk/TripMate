package __ps_5.group_planner.annoucements.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.annoucements.entity.Announcement;
import __ps_5.group_planner.annoucements.mapper.AnnouncementMapper;
import __ps_5.group_planner.annoucements.repository.AnnouncementRepository;
import __ps_5.group_planner.annoucements.request.CreateAnnouncementRequest;
import __ps_5.group_planner.annoucements.request.UpdateAnnouncementRequest;
import __ps_5.group_planner.annoucements.socket.AnnouncementSocket;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnnouncementService {
    private final AnnouncementRepository announcementRepository;
    private final AnnouncementMapper announcementMapper;
    private final AccountRepository accountRepository;

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    @Transactional
    public Long createAnnouncement(Long adminId, CreateAnnouncementRequest request) throws EntityNotFoundException {
        Account creator = accountRepository.findById(adminId)
                .orElseThrow(() -> new EntityNotFoundException("Admin with id " + adminId + " was not found"));

        Announcement announcement = announcementMapper.toEntity(request);
        announcement.setCreator(creator);
        announcementRepository.save(announcement);

        AnnouncementSocket.broadcastToAll(Map.of("action", "CREATE", "data", announcement));

        return announcement.getId();
    }

    @Transactional
    public void updateAnnouncement(UpdateAnnouncementRequest request) throws EntityNotFoundException {
        Announcement announcement = announcementRepository.findById(request.getId())
                .orElseThrow(() -> new EntityNotFoundException("Announcement with id " + request.getId() + " was not found"));

        announcementMapper.updateEntityFromRequest(request, announcement);
        announcementRepository.save(announcement);

        AnnouncementSocket.broadcastToAll(Map.of("action", "UPDATE", "data", announcement));
    }

    @Transactional
    public void deleteAnnouncement(Long announcementId) throws EntityNotFoundException {
        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new EntityNotFoundException("Announcement with id " + announcementId + " was not found"));

        announcementRepository.deleteById(announcementId);

        AnnouncementSocket.broadcastToAll(Map.of("action", "DELETE","announcementId", announcementId));
    }


}
