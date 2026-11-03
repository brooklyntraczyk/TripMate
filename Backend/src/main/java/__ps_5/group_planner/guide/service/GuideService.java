package __ps_5.group_planner.guide.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.guide.dto.GuideDto;
import __ps_5.group_planner.guide.entity.Guide;
import __ps_5.group_planner.guide.mapper.GuideMapper;
import __ps_5.group_planner.guide.repository.GuideRepository;
import __ps_5.group_planner.guide.request.GuideRequest;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GuideService {
    private final GuideRepository guideRepository;
    private final AccountRepository accountRepository;
    private final GuideMapper guideMapper;

    public List<GuideDto> getAllGuides(String title) {
        List<Guide> guides = (title == null || title.isBlank())
                ? guideRepository.findAll()
                : guideRepository.findByTitleContainingIgnoreCase(title.trim());
        return guides.stream().map(guideMapper::toDto).toList();
    }

    public List<GuideDto> getMyGuides(String username) {
        return guideRepository.findByGuideUsers_Username(username)
                .stream().map(guideMapper::toDto).toList();
    }

    public GuideDto getGuideById(Long id) {
        return guideMapper.toDto(findGuide(id));
    }

    public Long createGuide(GuideRequest request, String creatorUsername) {
        Guide guide = new Guide();
        applyRequest(guide, request, creatorUsername);
        return guideRepository.save(guide).getId();
    }

    public void updateGuide(Long id, GuideRequest request, String callerUsername) {
        Guide guide = findGuide(id);
        checkIsGuideUser(guide, callerUsername);
        applyRequest(guide, request, callerUsername);
        guideRepository.save(guide);
    }

    public void deleteGuide(Long id, String callerUsername) {
        Guide guide = findGuide(id);
        checkIsGuideUser(guide, callerUsername);
        guideRepository.delete(guide);
    }

    private Guide findGuide(Long id) {
        return guideRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Guide not found"));
    }

    private void checkIsGuideUser(Guide guide, String username) {
        boolean allowed = guide.getGuideUsers().stream()
                .anyMatch(a -> a.getUsername().equals(username));
        if (!allowed) {
            throw new AccessDeniedException("You are not a guide user of this guide");
        }
    }

    private void applyRequest(Guide guide, GuideRequest request, String callerUsername) {
        guide.setTitle(request.getTitle().trim());
        guide.setDescription(request.getDescription());
        guide.setActivities(request.getActivities());
        guide.setLocation(request.getLocation());
        guide.setLink(request.getLink());
        guide.setPictures(request.getPictures() == null
                ? new ArrayList<>() : new ArrayList<>(request.getPictures()));

        List<String> usernames = new ArrayList<>();
        usernames.add(callerUsername);
        if (request.getGuideUsers() != null) {
            usernames.addAll(request.getGuideUsers());
        }
        List<Account> users = new ArrayList<>();
        for (String username : usernames.stream().distinct().toList()) {
            Account account = accountRepository.findByUsername(username)
                    .orElseThrow(() -> new EntityNotFoundException("Account not found: " + username));
            if (account.getRole() != Role.GUIDE) {
                throw new IllegalArgumentException(username + " is not a guide");
            }
            users.add(account);
        }
        guide.setGuideUsers(users);
    }
}