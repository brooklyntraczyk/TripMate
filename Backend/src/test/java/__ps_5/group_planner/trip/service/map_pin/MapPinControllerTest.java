package __ps_5.group_planner.trip.service.map_pin;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.map_pins.controller.MapPinController;
import __ps_5.group_planner.map_pins.dto.MapPinDto;
import __ps_5.group_planner.map_pins.request.CreateMapPinRequest;
import __ps_5.group_planner.map_pins.request.UpdateMapPinRequest;
import __ps_5.group_planner.map_pins.service.MapPinService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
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

@WebMvcTest(MapPinController.class)
@EnableMethodSecurity
public class MapPinControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MapPinService mapPinService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails guideDetails;
    private MapPinDto mockPinDto;

    @BeforeEach
    void setUp() {
        Account guideAccount = new Account();
        guideAccount.setId(1L);
        guideAccount.setUsername("guideUser");
        guideAccount.setRole(Role.valueOf("GUIDE"));
        guideDetails = AccountDetails.build(guideAccount);

        mockPinDto = new MapPinDto();
    }

    @Test
    @WithMockUser
    void whenGetMapPinByIdSuccess_thenReturnPin() throws Exception {
        Long pinId = 10L;
        when(mapPinService.getMapPinById(pinId)).thenReturn(mockPinDto);

        mockMvc.perform(get("/map-pin/{id}", pinId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Map pin successfully found"));

        verify(mapPinService, times(1)).getMapPinById(pinId);
    }

    @Test
    @WithMockUser
    void whenGetMapPinByIdNotFound_thenReturnNotFound() throws Exception {
        Long pinId = 10L;
        when(mapPinService.getMapPinById(pinId)).thenThrow(new EntityNotFoundException("Pin not found"));

        mockMvc.perform(get("/map-pin/{id}", pinId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Pin not found"));

        verify(mapPinService, times(1)).getMapPinById(pinId);
    }

    @Test
    @WithMockUser
    void whenGetAllMapPinsSuccess_thenReturnList() throws Exception {
        when(mapPinService.getAllPins()).thenReturn(List.of(mockPinDto));

        mockMvc.perform(get("/map-pin/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All map pins were found"))
                .andExpect(jsonPath("$.data").isArray());

        verify(mapPinService, times(1)).getAllPins();
    }

    @Test
    @WithMockUser
    void whenGetPinsWithinRadiusSuccess_thenReturnList() throws Exception {
        when(mapPinService.getPinsWithinRadius(40.7128, -74.0060, 5.0)).thenReturn(List.of(mockPinDto));

        mockMvc.perform(get("/map-pin/nearby")
                        .param("latitude", "40.7128")
                        .param("longitude", "-74.0060")
                        .param("radius", "5.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Nearby map pins successfully found"));

        verify(mapPinService, times(1)).getPinsWithinRadius(40.7128, -74.0060, 5.0);
    }

    @Test
    @WithMockUser
    void whenGetNearbyPinsByCategorySuccess_thenReturnList() throws Exception {
        String category = "restaurant";
        when(mapPinService.getPinsWithinRadiusAndCategory(category, 40.7128, -74.0060, 5.0))
                .thenReturn(List.of(mockPinDto));

        mockMvc.perform(get("/map-pin/nearby/category/{category}", category)
                        .param("latitude", "40.7128")
                        .param("longitude", "-74.0060")
                        .param("radius", "5.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Nearby map pins with category restaurant were found"));

        verify(mapPinService, times(1)).getPinsWithinRadiusAndCategory(category, 40.7128, -74.0060, 5.0);
    }

    @Test
    @WithMockUser(roles = "GUIDE")
    void whenCreateMapPinSuccess_thenReturnPinId() throws Exception {
        CreateMapPinRequest request = new CreateMapPinRequest();
        when(mapPinService.createMapPin(eq(1L), any(CreateMapPinRequest.class))).thenReturn(100L);

        mockMvc.perform(post("/map-pin")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Map pin successfully created"))
                .andExpect(jsonPath("$.data").value(100L));

        verify(mapPinService, times(1)).createMapPin(eq(1L), any(CreateMapPinRequest.class));
    }

    @Test
    @WithMockUser(roles = "GUIDE")
    void whenCreateMapPinAccountNotFound_thenReturnNotFound() throws Exception {
        CreateMapPinRequest request = new CreateMapPinRequest();
        when(mapPinService.createMapPin(eq(1L), any(CreateMapPinRequest.class)))
                .thenThrow(new EntityNotFoundException("Account not found"));

        mockMvc.perform(post("/map-pin")
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found"));

        verify(mapPinService, times(1)).createMapPin(eq(1L), any(CreateMapPinRequest.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void whenCreateMapPinAsRegularUser_thenForbidden() throws Exception {
        CreateMapPinRequest request = new CreateMapPinRequest();

        mockMvc.perform(post("/map-pin")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(mapPinService);
    }

    @Test
    @WithMockUser(roles = "GUIDE")
    void whenUpdateMapPinSuccess_thenReturnSuccess() throws Exception {
        Long pinId = 10L;
        UpdateMapPinRequest request = new UpdateMapPinRequest();
        doNothing().when(mapPinService).updateMapPin(eq(pinId), eq("guideUser"), any(UpdateMapPinRequest.class));

        mockMvc.perform(put("/map-pin/{id}", pinId)
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Map pin with id 10 was successfully updated"));

        verify(mapPinService, times(1)).updateMapPin(eq(pinId), eq("guideUser"), any(UpdateMapPinRequest.class));
    }

    @Test
    @WithMockUser(roles = "GUIDE")
    void whenUpdateMapPinAccessDenied_thenReturnForbidden() throws Exception {
        Long pinId = 10L;
        UpdateMapPinRequest request = new UpdateMapPinRequest();
        doThrow(new AccessDeniedException("Not owner")).when(mapPinService)
                .updateMapPin(eq(pinId), eq("guideUser"), any(UpdateMapPinRequest.class));

        mockMvc.perform(put("/map-pin/{id}", pinId)
                        .with(user(guideDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verify(mapPinService, times(1)).updateMapPin(eq(pinId), eq("guideUser"), any(UpdateMapPinRequest.class));
    }

    @Test
    @WithMockUser
    void whenDeleteMapPinSuccess_thenReturnSuccess() throws Exception {
        Long pinId = 10L;
        doNothing().when(mapPinService).deleteMapPinById(pinId, "guideUser");

        mockMvc.perform(delete("/map-pin/{id}", pinId)
                        .with(user(guideDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Map pin with id 10 was successfully removed"));

        verify(mapPinService, times(1)).deleteMapPinById(pinId, "guideUser");
    }

    @Test
    @WithMockUser
    void whenDeleteMapPinAccessDenied_thenReturnForbidden() throws Exception {
        Long pinId = 10L;
        doThrow(new AccessDeniedException("Not owner")).when(mapPinService).deleteMapPinById(pinId, "guideUser");

        mockMvc.perform(delete("/map-pin/{id}", pinId)
                        .with(user(guideDetails))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(mapPinService, times(1)).deleteMapPinById(pinId, "guideUser");
    }
}