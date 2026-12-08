package __ps_5.group_planner.trip.service.admin;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.admin.dto.AdminUserDto;
import __ps_5.group_planner.admin.dto.ReportDto;
import __ps_5.group_planner.admin.entity.Report;
import __ps_5.group_planner.admin.mapper.AdminMapper;
import __ps_5.group_planner.admin.repository.ReportRepository;
import __ps_5.group_planner.admin.service.AdminService;
import __ps_5.group_planner.group.dto.TripGroupDto;
import __ps_5.group_planner.group.entity.TripGroup;
import __ps_5.group_planner.group.mapper.TripGroupMapper;
import __ps_5.group_planner.group.repository.TripGroupRepository;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.entity.Trip;
import __ps_5.group_planner.trip.mapper.TripMapper;
import __ps_5.group_planner.trip.repository.TripRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private TripGroupRepository tripGroupRepository;

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private AdminMapper adminMapper;

    @Mock
    private TripMapper tripMapper;

    @Mock
    private TripGroupMapper tripGroupMapper;

    @InjectMocks
    private AdminService adminService;

    private Account mockAccount;
    private AdminUserDto mockUserDto;
    private TripGroup planningGroup;
    private TripGroup completedGroup;
    private Trip planningTrip;
    private Trip completedTrip;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("testUser");
        mockAccount.setRole(Role.USER);
        mockAccount.setStatus(AccountStatus.ACTIVE);

        mockUserDto = new AdminUserDto();
        mockUserDto.setId(1L);
        mockUserDto.setUsername("testUser");

        planningGroup = new TripGroup();
        planningGroup.setId(10L);
        planningGroup.setStatus("planning");
        completedGroup = new TripGroup();
        completedGroup.setId(11L);
        completedGroup.setStatus("completed");

        planningTrip = new Trip();
        planningTrip.setId(20L);
        planningTrip.setTripGroup(planningGroup);
        completedTrip = new Trip();
        completedTrip.setId(21L);
        completedTrip.setTripGroup(completedGroup);
    }

    @Test
    void whenGetAllUsers_thenEveryAccountIsMapped() {
        when(accountRepository.findAll()).thenReturn(List.of(mockAccount));
        when(adminMapper.toDto(mockAccount)).thenReturn(mockUserDto);

        assertThat(adminService.getAllUsers()).containsExactly(mockUserDto);
    }

    @Test
    void whenGetUserById_thenReturnDto() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(adminMapper.toDto(mockAccount)).thenReturn(mockUserDto);

        assertThat(adminService.getUserById(1L)).isSameAs(mockUserDto);
    }

    @Test
    void whenGetUserByIdNotFound_thenThrowEntityNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.getUserById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Account with id 99 was not found");
    }

    @Test
    void whenGetAllTripsWithoutStatus_thenEveryTripIsReturned() {
        TripDto dto1 = new TripDto();
        TripDto dto2 = new TripDto();
        when(tripRepository.findAll()).thenReturn(List.of(planningTrip, completedTrip));
        when(tripMapper.toDto(planningTrip)).thenReturn(dto1);
        when(tripMapper.toDto(completedTrip)).thenReturn(dto2);

        assertThat(adminService.getAllTrips(null)).containsExactly(dto1, dto2);
    }

    @Test
    void whenGetAllTripsWithStatus_thenFilterIsCaseInsensitive() {
        TripDto dto = new TripDto();
        when(tripRepository.findAll()).thenReturn(List.of(planningTrip, completedTrip));
        when(tripMapper.toDto(planningTrip)).thenReturn(dto);

        assertThat(adminService.getAllTrips("PLANNING")).containsExactly(dto);
        verify(tripMapper, never()).toDto(completedTrip);
    }

    @Test
    void whenGetAllTripsWithStatusAndTripHasNoGroup_thenTripIsSkipped() {
        Trip orphan = new Trip();
        orphan.setId(22L);
        when(tripRepository.findAll()).thenReturn(List.of(orphan));

        assertThat(adminService.getAllTrips("planning")).isEmpty();
    }

    @Test
    void whenGetAllGroupsWithStatus_thenOnlyMatchingGroupsAreReturned() {
        TripGroupDto dto = new TripGroupDto();
        when(tripGroupRepository.findAll()).thenReturn(List.of(planningGroup, completedGroup));
        when(tripGroupMapper.toDto(completedGroup)).thenReturn(dto);

        assertThat(adminService.getAllGroups("Completed")).containsExactly(dto);
        verify(tripGroupMapper, never()).toDto(planningGroup);
    }

    @Test
    void whenGetAllGroupsWithoutStatus_thenAllGroupsAreReturned() {
        when(tripGroupRepository.findAll()).thenReturn(List.of(planningGroup, completedGroup));
        when(tripGroupMapper.toDto(any(TripGroup.class))).thenReturn(new TripGroupDto());

        assertThat(adminService.getAllGroups(null)).hasSize(2);
    }

    @Test
    void whenUpdateRole_thenAccountRoleChangesAndIsSaved() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));

        adminService.updateRole(1L, Role.ADMIN);

        assertThat(mockAccount.getRole()).isEqualTo(Role.ADMIN);
        verify(accountRepository, times(1)).save(mockAccount);
    }

    @Test
    void whenUpdateRoleNotFound_thenThrowEntityNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.updateRole(99L, Role.ADMIN))
                .isInstanceOf(EntityNotFoundException.class);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void whenUpdateStatus_thenAccountStatusChangesAndIsSaved() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));

        adminService.updateStatus(1L, AccountStatus.SUSPENDED);

        assertThat(mockAccount.getStatus()).isEqualTo(AccountStatus.SUSPENDED);
        verify(accountRepository, times(1)).save(mockAccount);
    }

    @Test
    void whenUpdateStatusNotFound_thenThrowEntityNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.updateStatus(99L, AccountStatus.SUSPENDED))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void whenDeleteUser_thenAccountIsDeletedAndFlushed() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));

        adminService.deleteUser(1L);

        verify(accountRepository, times(1)).delete(mockAccount);
        verify(accountRepository, times(1)).flush();
    }

    @Test
    void whenDeleteUserNotFound_thenThrowEntityNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.deleteUser(99L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(accountRepository, never()).delete(any());
    }

    @Test
    void whenDeleteTrip_thenTripIsRemovedFromItsGroupAndDeleted() {
        planningGroup.setTrips(new ArrayList<>(List.of(planningTrip)));
        when(tripRepository.findById(20L)).thenReturn(Optional.of(planningTrip));

        adminService.deleteTrip(20L);

        assertThat(planningGroup.getTrips()).isEmpty();
        verify(tripRepository, times(1)).delete(planningTrip);
    }

    @Test
    void whenDeleteTripWithoutGroup_thenTripIsStillDeleted() {
        Trip orphan = new Trip();
        orphan.setId(22L);
        when(tripRepository.findById(22L)).thenReturn(Optional.of(orphan));

        adminService.deleteTrip(22L);

        verify(tripRepository, times(1)).delete(orphan);
    }

    @Test
    void whenDeleteTripNotFound_thenThrowEntityNotFound() {
        when(tripRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.deleteTrip(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Trip with id 99 was not found");
    }

    @Test
    void whenDeleteGroup_thenGroupIsDeleted() {
        when(tripGroupRepository.findById(10L)).thenReturn(Optional.of(planningGroup));

        adminService.deleteGroup(10L);

        verify(tripGroupRepository, times(1)).delete(planningGroup);
    }

    @Test
    void whenDeleteGroupNotFound_thenThrowEntityNotFound() {
        when(tripGroupRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.deleteGroup(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Group with id 99 was not found");
    }

    @Test
    void whenCreateReport_thenTitleAndMessageAreTrimmedAndAuthorIsStored() {
        ReportDto dto = new ReportDto();
        when(reportRepository.save(any(Report.class))).thenAnswer(inv -> inv.getArgument(0));
        when(adminMapper.toDto(any(Report.class))).thenReturn(dto);

        ReportDto result = adminService.createReport("  Bug  ", "  It broke  ", "admin1");

        assertThat(result).isSameAs(dto);
        ArgumentCaptor<Report> captor = ArgumentCaptor.forClass(Report.class);
        verify(reportRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Bug");
        assertThat(captor.getValue().getMessage()).isEqualTo("It broke");
        assertThat(captor.getValue().getAuthorUsername()).isEqualTo("admin1");
    }

    @Test
    void whenGetAllReports_thenReturnedInRepositoryOrder() {
        Report newer = new Report();
        newer.setId(2L);
        Report older = new Report();
        older.setId(1L);
        ReportDto newerDto = new ReportDto();
        newerDto.setId(2L);
        ReportDto olderDto = new ReportDto();
        olderDto.setId(1L);
        when(reportRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(newer, older));
        when(adminMapper.toDto(newer)).thenReturn(newerDto);
        when(adminMapper.toDto(older)).thenReturn(olderDto);

        assertThat(adminService.getAllReports()).extracting(ReportDto::getId).containsExactly(2L, 1L);
    }

    @Test
    void whenDeleteReport_thenReportIsDeleted() {
        Report report = new Report();
        report.setId(3L);
        when(reportRepository.findById(3L)).thenReturn(Optional.of(report));

        adminService.deleteReport(3L);

        verify(reportRepository, times(1)).delete(report);
    }

    @Test
    void whenDeleteReportNotFound_thenThrowEntityNotFound() {
        when(reportRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.deleteReport(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Report not found");
    }
}
