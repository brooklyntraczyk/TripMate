package __ps_5.group_planner.trip.service.preferences;

import __ps_5.group_planner.account.controller.PreferencesController;
import __ps_5.group_planner.account.dto.PreferencesDto;
import __ps_5.group_planner.account.request.PreferencesRequest;
import __ps_5.group_planner.account.service.PreferencesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PreferencesController.class)
@EnableMethodSecurity
public class PreferencesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PreferencesService preferencesService;

    @Autowired
    private ObjectMapper objectMapper;

    private PreferencesDto mockDto;

    @BeforeEach
    void setUp() {
        mockDto = new PreferencesDto();
        mockDto.setId(5L);
        mockDto.setAccountId(1L);
        mockDto.setCountries("Italy");
        mockDto.setBudget("1000");
    }

    private String body() throws Exception {
        PreferencesRequest request = new PreferencesRequest();
        request.setCountries("Italy");
        request.setBudget("1000");
        return objectMapper.writeValueAsString(request);
    }

    @Test
    @WithMockUser
    void whenCreatePreferences_thenReturnSavedPreferences() throws Exception {
        when(preferencesService.savePreferences(eq("testUser"), any(PreferencesRequest.class))).thenReturn(mockDto);

        mockMvc.perform(post("/preferences/testUser")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Preferences saved successfully"))
                .andExpect(jsonPath("$.data.id").value(5L))
                .andExpect(jsonPath("$.data.countries").value("Italy"));

        verify(preferencesService, times(1)).savePreferences(eq("testUser"), any(PreferencesRequest.class));
    }

    @Test
    @WithMockUser
    void whenCreatePreferencesForUnknownAccount_thenReturn404() throws Exception {
        when(preferencesService.savePreferences(eq("ghost"), any(PreferencesRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        mockMvc.perform(post("/preferences/ghost")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void whenGetPreferences_thenReturnPreferences() throws Exception {
        when(preferencesService.getPreferences("testUser")).thenReturn(mockDto);

        mockMvc.perform(get("/preferences/testUser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Preferences retrieved successfully"))
                .andExpect(jsonPath("$.data.accountId").value(1L));
    }

    @Test
    @WithMockUser
    void whenGetPreferencesNotSet_thenReturn404() throws Exception {
        when(preferencesService.getPreferences("testUser"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Preferences not set for this account"));

        mockMvc.perform(get("/preferences/testUser"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void whenListPreferences_thenReturnArray() throws Exception {
        when(preferencesService.listAllPreferences()).thenReturn(List.of(mockDto));

        mockMvc.perform(get("/preferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Preferences list retrieved successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(5L));
    }

    @Test
    @WithMockUser
    void whenListPreferencesIsEmpty_thenReturnEmptyArray() throws Exception {
        when(preferencesService.listAllPreferences()).thenReturn(List.of());

        mockMvc.perform(get("/preferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @WithMockUser
    void whenUpdatePreferences_thenReturnUpdatedMessage() throws Exception {
        when(preferencesService.savePreferences(eq("testUser"), any(PreferencesRequest.class))).thenReturn(mockDto);

        mockMvc.perform(put("/preferences/testUser")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Preferences updated successfully"))
                .andExpect(jsonPath("$.data.budget").value("1000"));
    }

    @Test
    @WithMockUser
    void whenDeletePreferences_thenReturnSuccess() throws Exception {
        doNothing().when(preferencesService).deletePreferences("testUser");

        mockMvc.perform(delete("/preferences/testUser").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Preferences deleted successfully"));

        verify(preferencesService, times(1)).deletePreferences("testUser");
    }

    @Test
    @WithMockUser
    void whenDeletePreferencesNotSet_thenReturn404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Preferences not set for this account"))
                .when(preferencesService).deletePreferences("testUser");

        mockMvc.perform(delete("/preferences/testUser").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenAnonymousGetsPreferences_thenAccessIsDenied() throws Exception {
        mockMvc.perform(get("/preferences/testUser"))
                .andExpect(status().is4xxClientError());

        verify(preferencesService, never()).getPreferences(any());
    }
}
