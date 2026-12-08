package __ps_5.group_planner.trip.service.guide;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.guide.controller.GuideController;
import __ps_5.group_planner.guide.dto.GuideDto;
import __ps_5.group_planner.guide.request.GuideRequest;
import __ps_5.group_planner.guide.service.GuideService;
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

@WebMvcTest(GuideController.class)
@EnableMethodSecurity
public class GuideControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GuideService guideService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails guideDetails;
    private AccountDetails travelerDetails;
    private GuideDto mockGuideDto;

    @BeforeEach
    void setUp() {
        Account guide = new Account();
        guide.setId(1L);
        guide.setUsername("guideUser");
        guide.setRole(Role.GUIDE);
        guideDetails = AccountDetails.build(guide);

        Account traveler = new Account();
        traveler.setId(2L);
        traveler.setUsername("travelerUser");
        traveler.setRole(Role.USER);
        travelerDetails = AccountDetails.build(traveler);

        mockGuideDto = new GuideDto();
        mockGuideDto.setId(10L);
        mockGuideDto.setTitle("Rome Tour");
    }

    private String validBody() throws Exception {
        GuideRequest request = new GuideRequest();
        request.setTitle("Rome Tour");
        return objectMapper.writeValueAsString(request);
    }

    @Test
    @WithMockUser
    void whenGetAllGuides_thenReturnList() throws Exception {
        when(guideService.getAllGuides(null)).thenReturn(List.of(mockGuideDto));

        mockMvc.perform(get("/guides"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All guides found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(guideService, times(1)).getAllGuides(null);
    }

    @Test
    @WithMockUser
    void whenGetAllGuidesWithTitle_thenTitleIsPassedToService() throws Exception {
        when(guideService.getAllGuides("rome")).thenReturn(List.of(mockGuideDto));

        mockMvc.perform(get("/guides").param("title", "rome"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(10L));

        verify(guideService, times(1)).getAllGuides("rome");
    }

    @Test
    @WithMockUser
    void whenGetGuideById_thenReturnGuide() throws Exception {
        when(guideService.getGuideById(10L)).thenReturn(mockGuideDto);

        mockMvc.perform(get("/guides/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Guide found"))
                .andExpect(jsonPath("$.data.title").value("Rome Tour"));
    }

    @Test
    @WithMockUser
    void whenGetGuideByIdNotFound_thenReturn404() throws Exception {
        when(guideService.getGuideById(99L)).thenThrow(new EntityNotFoundException("Guide not found"));

        mockMvc.perform(get("/guides/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Guide not found"));
    }

    @Test
    void whenGetMyGuideAsGuide_thenReturnGuide() throws Exception {
        when(guideService.getMyGuide("guideUser")).thenReturn(mockGuideDto);

        mockMvc.perform(get("/guides/me").with(user(guideDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Your guide found"))
                .andExpect(jsonPath("$.data.id").value(10L));
    }

    @Test
    void whenGetMyGuideNotCreatedYet_thenReturn404() throws Exception {
        when(guideService.getMyGuide("guideUser"))
                .thenThrow(new EntityNotFoundException("You have not created a guide location yet"));

        mockMvc.perform(get("/guides/me").with(user(guideDetails)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("You have not created a guide location yet"));
    }

    @Test
    void whenGetMyGuideAsTraveler_thenReturnForbidden() throws Exception {
        mockMvc.perform(get("/guides/me").with(user(travelerDetails)))
                .andExpect(status().isForbidden());

        verify(guideService, never()).getMyGuide(any());
    }

    @Test
    void whenCreateGuide_thenReturnCreatedId() throws Exception {
        when(guideService.createGuide(any(GuideRequest.class), eq("guideUser"))).thenReturn(10L);

        mockMvc.perform(post("/guides")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Guide was created successfully"))
                .andExpect(jsonPath("$.data").value(10L));
    }

    @Test
    void whenCreateGuideWithBlankTitle_thenReturn400() throws Exception {
        GuideRequest request = new GuideRequest();
        request.setTitle(" ");

        mockMvc.perform(post("/guides")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(guideService, never()).createGuide(any(), any());
    }

    @Test
    void whenCreateGuideWithTooManyPictures_thenReturn400() throws Exception {
        GuideRequest request = new GuideRequest();
        request.setTitle("Pictures");
        request.setPictures(java.util.Collections.nCopies(11, "pic"));

        mockMvc.perform(post("/guides")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenCreateGuideAlreadyExists_thenReturn409() throws Exception {
        when(guideService.createGuide(any(GuideRequest.class), eq("guideUser")))
                .thenThrow(new IllegalStateException("You already have a guide location"));

        mockMvc.perform(post("/guides")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("You already have a guide location"));
    }

    @Test
    void whenCreateGuideWithNonGuideUser_thenReturn400() throws Exception {
        when(guideService.createGuide(any(GuideRequest.class), eq("guideUser")))
                .thenThrow(new IllegalArgumentException("bob is not a guide"));

        mockMvc.perform(post("/guides")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("bob is not a guide"));
    }

    @Test
    void whenCreateGuideWithUnknownUser_thenReturn404() throws Exception {
        when(guideService.createGuide(any(GuideRequest.class), eq("guideUser")))
                .thenThrow(new EntityNotFoundException("Account not found: ghost"));

        mockMvc.perform(post("/guides")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenCreateGuideAsTraveler_thenReturnForbidden() throws Exception {
        mockMvc.perform(post("/guides")
                        .with(user(travelerDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());

        verify(guideService, never()).createGuide(any(), any());
    }

    @Test
    void whenUpdateMyGuide_thenReturnSuccess() throws Exception {
        doNothing().when(guideService).updateMyGuide(any(GuideRequest.class), eq("guideUser"));

        mockMvc.perform(put("/guides/me")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Guide successfully updated"));

        verify(guideService, times(1)).updateMyGuide(any(GuideRequest.class), eq("guideUser"));
    }

    @Test
    void whenUpdateMyGuideNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("You have not created a guide location yet"))
                .when(guideService).updateMyGuide(any(GuideRequest.class), eq("guideUser"));

        mockMvc.perform(put("/guides/me")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenUpdateMyGuideConflicts_thenReturn409() throws Exception {
        doThrow(new IllegalStateException("bob already belongs to another guide location"))
                .when(guideService).updateMyGuide(any(GuideRequest.class), eq("guideUser"));

        mockMvc.perform(put("/guides/me")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isConflict());
    }

    @Test
    void whenUpdateMyGuideWithBadUser_thenReturn400() throws Exception {
        doThrow(new IllegalArgumentException("bob is not a guide"))
                .when(guideService).updateMyGuide(any(GuideRequest.class), eq("guideUser"));

        mockMvc.perform(put("/guides/me")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenDeleteMyGuide_thenReturnSuccess() throws Exception {
        doNothing().when(guideService).deleteMyGuide("guideUser");

        mockMvc.perform(delete("/guides/me").with(user(guideDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Guide successfully deleted"));

        verify(guideService, times(1)).deleteMyGuide("guideUser");
    }

    @Test
    void whenDeleteMyGuideNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("You have not created a guide location yet"))
                .when(guideService).deleteMyGuide("guideUser");

        mockMvc.perform(delete("/guides/me").with(user(guideDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenDeleteMyGuideAsTraveler_thenReturnForbidden() throws Exception {
        mockMvc.perform(delete("/guides/me").with(user(travelerDetails)).with(csrf()))
                .andExpect(status().isForbidden());

        verify(guideService, never()).deleteMyGuide(any());
    }
}
