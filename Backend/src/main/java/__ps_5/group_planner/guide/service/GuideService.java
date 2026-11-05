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

    public GuideDto getGuideById(Long id) {
        Guide guide = guideRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Guide not found"));
        return guideMapper.toDto(guide);
    }

    public GuideDto getMyGuide(String username) {
        return guideMapper.toDto(findMyGuide(username));
    }

    public Long createGuide(GuideRequest request, String username) {
        if (guideRepository.existsByGuideUsers_Username(username)) {
            throw new IllegalStateException("You already have a guide location");
        }
        Guide guide = new Guide();
        applyRequest(guide, request, username);
        return guideRepository.save(guide).getId();
    }

    public void updateMyGuide(GuideRequest request, String username) {
        Guide guide = findMyGuide(username);
        applyRequest(guide, request, username);
        guideRepository.save(guide);
    }

    public void deleteMyGuide(String username) {
        guideRepository.delete(findMyGuide(username));
    }

    private Guide findMyGuide(String username) {
        return guideRepository.findByGuideUsers_Username(username)
                .orElseThrow(() -> new EntityNotFoundException("You have not created a guide location yet"));
    }

    private void applyRequest(Guide guide, GuideRequest request, String callerUsername) {
        guide.setTitle(request.getTitle().trim());
        guide.setDescription(request.getDescription());
        guide.setActivities(request.getActivities());
        guide.setLocation(request.getLocation());
        guide.setLink(request.getLink());
        guide.setPictures(request.getPictures() == null
                ? new ArrayList<>() : new ArrayList<>(request.getPictures()));

        // the caller is always a guide user, plus anyone listed in the request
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
            // each user can belong to only one guide location
            guideRepository.findByGuideUsers_Username(username).ifPresent(existing -> {
                if (!existing.getId().equals(guide.getId())) {
                    throw new IllegalStateException(username + " already belongs to another guide location");
                }
            });
            users.add(account);
        }
        guide.setGuideUsers(users);
    }
}