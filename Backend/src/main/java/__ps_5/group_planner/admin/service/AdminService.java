package __ps_5.group_planner.admin.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.admin.dto.AdminUserDto;
import __ps_5.group_planner.admin.dto.ReportDto;
import __ps_5.group_planner.admin.entity.Report;
import __ps_5.group_planner.admin.mapper.AdminMapper;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.mapper.TripGroupMapper;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import __ps_5.group_planner.admin.repository.ReportRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final AccountRepository accountRepository;
    private final TripRepository tripRepository;
    private final TripGroupRepository tripGroupRepository;
    private final ReportRepository reportRepository;
    private final AdminMapper adminMapper;
    private final TripMapper tripMapper;
    private final TripGroupMapper tripGroupMapper;

    public List<AdminUserDto> getAllUsers() {
        return accountRepository.findAll().stream().map(adminMapper::toDto).toList();
    }

    public AdminUserDto getUserById(Long id) throws EntityNotFoundException {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + id + " was not found"));
        return adminMapper.toDto(account);
    }

    @Transactional
    public List<TripDto> getAllTrips(String status) {
        return tripRepository.findAll().stream()
                .filter(trip -> status == null
                        || (trip.getTripGroup() != null && status.equalsIgnoreCase(trip.getTripGroup().getStatus())))
                .map(tripMapper::toDto)
                .toList();
    }

    public List<TripGroupDto> getAllGroups(String status) {
        return tripGroupRepository.findAll().stream()
                .filter(group -> status == null || status.equalsIgnoreCase(group.getStatus()))
                .map(tripGroupMapper::toDto)
                .toList();
    }

    @Transactional
    public void updateRole(Long id, Role role) throws EntityNotFoundException {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + id + " was not found"));
        account.setRole(role);
        accountRepository.save(account);
    }

    @Transactional
    public void updateStatus(Long id, AccountStatus status) throws EntityNotFoundException {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + id + " was not found"));
        account.setStatus(status);
        accountRepository.save(account);
    }

    @Transactional
    public void deleteUser(Long id) throws EntityNotFoundException {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account with id " + id + " was not found"));
        accountRepository.delete(account);
        accountRepository.flush();
    }

    @Transactional
    public void deleteTrip(Long id) throws EntityNotFoundException {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Trip with id " + id + " was not found"));
        TripGroup group = trip.getTripGroup();
        if (group != null && group.getTrips() != null) {
            group.getTrips().remove(trip);
        }
        tripRepository.delete(trip);
    }

    @Transactional
    public void deleteGroup(Long id) throws EntityNotFoundException {
        TripGroup group = tripGroupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group with id " + id + " was not found"));
        tripGroupRepository.delete(group);
    }
    public ReportDto createReport(String title, String message, String authorUsername) {
        Report report = new Report();
        report.setTitle(title.trim());
        report.setMessage(message.trim());
        report.setAuthorUsername(authorUsername);
        return adminMapper.toDto(reportRepository.save(report));
    }

    public List<ReportDto> getAllReports() {
        return reportRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(adminMapper::toDto)
                .toList();
    }

    public void deleteReport(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Report not found"));
        reportRepository.delete(report);
    }
}