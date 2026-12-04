package __ps_5.group_planner.trip.service.announcement;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.annoucements.controller.AnnouncementHttpController;
import __ps_5.group_planner.annoucements.entity.Announcement;
import __ps_5.group_planner.annoucements.request.CreateAnnouncementRequest;
import __ps_5.group_planner.annoucements.request.UpdateAnnouncementRequest;
import __ps_5.group_planner.annoucements.service.AnnouncementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnnouncementHttpController.class)
@EnableMethodSecurity
public class AnnouncementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AnnouncementService announcementService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails adminDetails;
    private AccountDetails regularUserDetails;
    private Announcement mockAnnouncement;

    @BeforeEach
    void setUp() {
        Account adminAccount = new Account();
        adminAccount.setId(1L);
        adminAccount.setUsername("adminUser");
        adminAccount.setRole(Role.ADMIN);
        adminDetails = AccountDetails.build(adminAccount);

        Account regularAccount = new Account();
        regularAccount.setId(2L);
        regularAccount.setUsername("regularUser");
        regularAccount.setRole(Role.USER);
        regularUserDetails = AccountDetails.build(regularAccount);

        mockAnnouncement = new Announcement();
        mockAnnouncement.setId(10L);
    }

    @Test
    @WithMockUser
    void whenGetAllAnnouncementsSuccess_thenReturnList() throws Exception {
        when(announcementService.getAllAnnouncements()).thenReturn(List.of(mockAnnouncement));

        mockMvc.perform(get("/announcement/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All announcements were found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(announcementService, times(1)).getAllAnnouncements();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenCreateAnnouncementSuccess_thenReturnCreatedId() throws Exception {
        CreateAnnouncementRequest request = new CreateAnnouncementRequest();
        when(announcementService.createAnnouncement(eq(1L), any(CreateAnnouncementRequest.class))).thenReturn(10L);

        mockMvc.perform(post("/announcement")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Announcement successfully created"))
                .andExpect(jsonPath("$.data").value(10L));

        verify(announcementService, times(1)).createAnnouncement(eq(1L), any(CreateAnnouncementRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenCreateAnnouncementAdminNotFound_thenReturnNotFound() throws Exception {
        CreateAnnouncementRequest request = new CreateAnnouncementRequest();
        when(announcementService.createAnnouncement(eq(1L), any(CreateAnnouncementRequest.class)))
                .thenThrow(new EntityNotFoundException("Admin not found"));

        mockMvc.perform(post("/announcement")
                        .with(user(adminDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Admin not found"));

        verify(announcementService, times(1)).createAnnouncement(eq(1L), any(CreateAnnouncementRequest.class));
    }

    @Test
    void whenCreateAnnouncementAsRegularUser_thenForbidden() throws Exception {
        CreateAnnouncementRequest request = new CreateAnnouncementRequest();

        mockMvc.perform(post("/announcement")
                        .with(user(regularUserDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(announcementService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenUpdateAnnouncementSuccess_thenReturnSuccessMessage() throws Exception {
        UpdateAnnouncementRequest request = new UpdateAnnouncementRequest();
        request.setId(10L);
        doNothing().when(announcementService).updateAnnouncement(any(UpdateAnnouncementRequest.class));

        mockMvc.perform(put("/announcement")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Announcement successfully updated"));

        verify(announcementService, times(1)).updateAnnouncement(any(UpdateAnnouncementRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenUpdateAnnouncementNotFound_thenReturnNotFound() throws Exception {
        UpdateAnnouncementRequest request = new UpdateAnnouncementRequest();
        request.setId(99L);
        doThrow(new EntityNotFoundException("Announcement not found")).when(announcementService).updateAnnouncement(any(UpdateAnnouncementRequest.class));

        mockMvc.perform(put("/announcement")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Announcement not found"));

        verify(announcementService, times(1)).updateAnnouncement(any(UpdateAnnouncementRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenDeleteAnnouncementSuccess_thenReturnSuccessMessage() throws Exception {
        Long announcementId = 10L;
        doNothing().when(announcementService).deleteAnnouncement(announcementId);

        mockMvc.perform(delete("/announcement/{announcementId}", announcementId)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Announcement successfully deleted"));

        verify(announcementService, times(1)).deleteAnnouncement(announcementId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void whenDeleteAnnouncementNotFound_thenReturnNotFound() throws Exception {
        Long announcementId = 99L;
        doThrow(new EntityNotFoundException("Announcement not found")).when(announcementService).deleteAnnouncement(announcementId);

        mockMvc.perform(delete("/announcement/{announcementId}", announcementId)
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Announcement not found"));

        verify(announcementService, times(1)).deleteAnnouncement(announcementId);
    }
}