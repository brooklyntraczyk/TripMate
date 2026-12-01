package __ps_5.group_planner.trip.service.trip;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.trip.controller.TripController;
import __ps_5.group_planner.trip.dto.TripDto;
import __ps_5.group_planner.trip.request.UpdateTripRequest;
import __ps_5.group_planner.trip.service.TripService;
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

@WebMvcTest(TripController.class)
@EnableMethodSecurity
public class TripControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripService tripService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails accountDetails;
    private TripDto mockTripDto;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        account.setId(1L);
        account.setUsername("testUser");
        account.setRole(Role.USER);
        accountDetails = AccountDetails.build(account);

        mockTripDto = new TripDto();
    }

    @Test
    @WithMockUser
    void whenGetTripByIdSuccess_thenReturnTrip() throws Exception {
        Long tripId = 1L;
        when(tripService.getTripById(tripId)).thenReturn(mockTripDto);

        mockMvc.perform(get("/trip/{id}", tripId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Trip was found!"));

        verify(tripService, times(1)).getTripById(tripId);
    }

    @Test
    @WithMockUser
    void whenGetTripByIdNotFound_thenReturnNotFound() throws Exception {
        Long tripId = 1L;
        when(tripService.getTripById(tripId)).thenThrow(new EntityNotFoundException("Trip not found"));

        mockMvc.perform(get("/trip/{id}", tripId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trip not found"));

        verify(tripService, times(1)).getTripById(tripId);
    }

    @Test
    @WithMockUser
    void whenGetAllTripsSuccess_thenReturnList() throws Exception {
        when(tripService.getAllTrips()).thenReturn(List.of(mockTripDto));

        mockMvc.perform(get("/trip/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All trips successfully found!"))
                .andExpect(jsonPath("$.data").isArray());

        verify(tripService, times(1)).getAllTrips();
    }

    @Test
    void whenUpdateTripSuccess_thenReturnSuccess() throws Exception {
        Long tripId = 1L;
        UpdateTripRequest request = new UpdateTripRequest();
        doNothing().when(tripService).updateTrip(eq(tripId), any(UpdateTripRequest.class), eq("testUser"));

        mockMvc.perform(put("/trip/{id}", tripId)
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Update trip success!"));

        verify(tripService, times(1)).updateTrip(eq(tripId), any(UpdateTripRequest.class), eq("testUser"));
    }

    @Test
    void whenUpdateTripNotFound_thenReturnNotFound() throws Exception {
        Long tripId = 1L;
        UpdateTripRequest request = new UpdateTripRequest();
        doThrow(new EntityNotFoundException("Trip not found")).when(tripService)
                .updateTrip(eq(tripId), any(UpdateTripRequest.class), eq("testUser"));

        mockMvc.perform(put("/trip/{id}", tripId)
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trip not found"));

        verify(tripService, times(1)).updateTrip(eq(tripId), any(UpdateTripRequest.class), eq("testUser"));
    }

    @Test
    void whenUpdateTripAccessDenied_thenReturnForbidden() throws Exception {
        Long tripId = 1L;
        UpdateTripRequest request = new UpdateTripRequest();
        doThrow(new AccessDeniedException("Access denied")).when(tripService)
                .updateTrip(eq(tripId), any(UpdateTripRequest.class), eq("testUser"));

        mockMvc.perform(put("/trip/{id}", tripId)
                        .with(user(accountDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verify(tripService, times(1)).updateTrip(eq(tripId), any(UpdateTripRequest.class), eq("testUser"));
    }

    @Test
    void whenDeleteTripByIdSuccess_thenReturnSuccess() throws Exception {
        Long tripId = 1L;
        doNothing().when(tripService).deleteTripById(tripId, "testUser");

        mockMvc.perform(delete("/trip/{id}", tripId)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Trip with id 1 was successfully deleted"));

        verify(tripService, times(1)).deleteTripById(tripId, "testUser");
    }

    @Test
    void whenDeleteTripByIdNotFound_thenReturnNotFound() throws Exception {
        Long tripId = 1L;
        doThrow(new EntityNotFoundException("Trip not found")).when(tripService).deleteTripById(tripId, "testUser");

        mockMvc.perform(delete("/trip/{id}", tripId)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trip not found"));

        verify(tripService, times(1)).deleteTripById(tripId, "testUser");
    }

    @Test
    void whenDeleteTripByIdAccessDenied_thenReturnForbidden() throws Exception {
        Long tripId = 1L;
        doThrow(new AccessDeniedException("Access denied")).when(tripService).deleteTripById(tripId, "testUser");

        mockMvc.perform(delete("/trip/{id}", tripId)
                        .with(user(accountDetails))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(tripService, times(1)).deleteTripById(tripId, "testUser");
    }
}