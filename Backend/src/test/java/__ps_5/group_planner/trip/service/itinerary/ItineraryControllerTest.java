package __ps_5.group_planner.trip.service.itinerary;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.itinerary.controller.ItineraryController;
import __ps_5.group_planner.itinerary.dto.ItineraryItemDto;
import __ps_5.group_planner.itinerary.request.CreateItineraryItemRequest;
import __ps_5.group_planner.itinerary.request.UpdateItineraryItemRequest;
import __ps_5.group_planner.itinerary.service.ItineraryService;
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
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItineraryController.class)
@EnableMethodSecurity
public class ItineraryControllerTest {

    private static final String VALID_CREATE =
            "{\"title\":\"Museum\",\"date\":\"12-05-2026\",\"time\":\"09:30\",\"location\":\"Vatican\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItineraryService itineraryService;

    @Autowired
    private ObjectMapper objectMapper;

    private AccountDetails userDetails;
    private ItineraryItemDto itemDto;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        account.setId(1L);
        account.setUsername("testUser");
        account.setRole(Role.USER);
        userDetails = AccountDetails.build(account);

        itemDto = new ItineraryItemDto();
        itemDto.setId(30L);
        itemDto.setTripId(20L);
        itemDto.setTitle("Museum");
    }

    @Test
    void whenGetItinerary_thenReturnItems() throws Exception {
        when(itineraryService.getItinerary(20L, 1L, null)).thenReturn(List.of(itemDto));

        mockMvc.perform(get("/trip/20/itinerary").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Itinerary found"))
                .andExpect(jsonPath("$.data[0].title").value("Museum"));
    }

    @Test
    void whenGetItineraryWithDate_thenDateIsParsedAndPassed() throws Exception {
        when(itineraryService.getItinerary(20L, 1L, LocalDate.of(2026, 12, 5))).thenReturn(List.of(itemDto));

        mockMvc.perform(get("/trip/20/itinerary").param("date", "12-05-2026").with(user(userDetails)))
                .andExpect(status().isOk());

        verify(itineraryService, times(1)).getItinerary(20L, 1L, LocalDate.of(2026, 12, 5));
    }

    @Test
    void whenGetItineraryWithBadDate_thenReturn400() throws Exception {
        mockMvc.perform(get("/trip/20/itinerary").param("date", "not-a-date").with(user(userDetails)))
                .andExpect(status().isBadRequest());

        verify(itineraryService, never()).getItinerary(any(), any(), any());
    }

    @Test
    void whenGetItineraryTripNotFound_thenReturn404() throws Exception {
        when(itineraryService.getItinerary(99L, 1L, null)).thenThrow(new EntityNotFoundException("Trip with id 99 was not found"));

        mockMvc.perform(get("/trip/99/itinerary").with(user(userDetails)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Trip with id 99 was not found"));
    }

    @Test
    void whenGetItineraryAsOutsider_thenReturn403() throws Exception {
        when(itineraryService.getItinerary(20L, 1L, null))
                .thenThrow(new AccessDeniedException("You are not a member of this trip's group"));

        mockMvc.perform(get("/trip/20/itinerary").with(user(userDetails)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You are not a member of this trip's group"));
    }

    @Test
    void whenGetItineraryItem_thenReturnItem() throws Exception {
        when(itineraryService.getItineraryItem(20L, 30L, 1L)).thenReturn(itemDto);

        mockMvc.perform(get("/trip/20/itinerary/30").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Itinerary activity found"))
                .andExpect(jsonPath("$.data.id").value(30L));
    }

    @Test
    void whenGetItineraryItemNotFound_thenReturn404() throws Exception {
        when(itineraryService.getItineraryItem(20L, 99L, 1L)).thenThrow(new EntityNotFoundException("missing"));

        mockMvc.perform(get("/trip/20/itinerary/99").with(user(userDetails)))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenGetItineraryItemAsOutsider_thenReturn403() throws Exception {
        when(itineraryService.getItineraryItem(20L, 30L, 1L)).thenThrow(new AccessDeniedException("denied"));

        mockMvc.perform(get("/trip/20/itinerary/30").with(user(userDetails)))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenCreateItineraryItem_thenReturnCreatedItem() throws Exception {
        when(itineraryService.createItineraryItem(eq(20L), eq(1L), eq("testUser"), any(CreateItineraryItemRequest.class)))
                .thenReturn(itemDto);

        mockMvc.perform(post("/trip/20/itinerary")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CREATE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Itinerary activity added"))
                .andExpect(jsonPath("$.data.id").value(30L));
    }

    @Test
    void whenCreateItineraryItemWithBlankTitle_thenReturn400() throws Exception {
        mockMvc.perform(post("/trip/20/itinerary")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \",\"date\":\"12-05-2026\",\"time\":\"09:30\",\"location\":\"Vatican\"}"))
                .andExpect(status().isBadRequest());

        verify(itineraryService, never()).createItineraryItem(any(), any(), any(), any());
    }

    @Test
    void whenCreateItineraryItemWithoutDate_thenReturn400() throws Exception {
        mockMvc.perform(post("/trip/20/itinerary")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Museum\",\"time\":\"09:30\",\"location\":\"Vatican\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenCreateItineraryItemWithBadTimeFormat_thenReturn400() throws Exception {
        mockMvc.perform(post("/trip/20/itinerary")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Museum\",\"date\":\"12-05-2026\",\"time\":\"9.30pm\",\"location\":\"Vatican\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenCreateItineraryItemAsOutsider_thenReturn403() throws Exception {
        when(itineraryService.createItineraryItem(eq(20L), eq(1L), eq("testUser"), any(CreateItineraryItemRequest.class)))
                .thenThrow(new AccessDeniedException("denied"));

        mockMvc.perform(post("/trip/20/itinerary")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CREATE))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenCreateItineraryItemTripNotFound_thenReturn404() throws Exception {
        when(itineraryService.createItineraryItem(eq(99L), eq(1L), eq("testUser"), any(CreateItineraryItemRequest.class)))
                .thenThrow(new EntityNotFoundException("Trip with id 99 was not found"));

        mockMvc.perform(post("/trip/99/itinerary")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CREATE))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenUpdateItineraryItem_thenReturnUpdatedItem() throws Exception {
        UpdateItineraryItemRequest request = new UpdateItineraryItemRequest();
        request.setTitle("Late museum");
        when(itineraryService.updateItineraryItem(eq(20L), eq(30L), eq(1L), any(UpdateItineraryItemRequest.class)))
                .thenReturn(itemDto);

        mockMvc.perform(put("/trip/20/itinerary/30")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Itinerary activity updated"));
    }

    @Test
    void whenUpdateItineraryItemWithBlankTitle_thenReturn400() throws Exception {
        when(itineraryService.updateItineraryItem(eq(20L), eq(30L), eq(1L), any(UpdateItineraryItemRequest.class)))
                .thenThrow(new IllegalArgumentException("title cannot be blank"));

        mockMvc.perform(put("/trip/20/itinerary/30")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("title cannot be blank"));
    }

    @Test
    void whenUpdateItineraryItemNotFound_thenReturn404() throws Exception {
        when(itineraryService.updateItineraryItem(eq(20L), eq(99L), eq(1L), any(UpdateItineraryItemRequest.class)))
                .thenThrow(new EntityNotFoundException("missing"));

        mockMvc.perform(put("/trip/20/itinerary/99")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenUpdateItineraryItemAsOutsider_thenReturn403() throws Exception {
        when(itineraryService.updateItineraryItem(eq(20L), eq(30L), eq(1L), any(UpdateItineraryItemRequest.class)))
                .thenThrow(new AccessDeniedException("denied"));

        mockMvc.perform(put("/trip/20/itinerary/30")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void whenUpdateItineraryItemWithTooLongTitle_thenReturn400() throws Exception {
        mockMvc.perform(put("/trip/20/itinerary/30")
                        .with(user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + "t".repeat(101) + "\"}"))
                .andExpect(status().isBadRequest());

        verify(itineraryService, never()).updateItineraryItem(any(), any(), any(), any());
    }

    @Test
    void whenDeleteItineraryItem_thenReturnSuccess() throws Exception {
        doNothing().when(itineraryService).deleteItineraryItem(20L, 30L, 1L);

        mockMvc.perform(delete("/trip/20/itinerary/30").with(user(userDetails)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Itinerary activity deleted"));

        verify(itineraryService, times(1)).deleteItineraryItem(20L, 30L, 1L);
    }

    @Test
    void whenDeleteItineraryItemNotFound_thenReturn404() throws Exception {
        doThrow(new EntityNotFoundException("missing")).when(itineraryService).deleteItineraryItem(20L, 99L, 1L);

        mockMvc.perform(delete("/trip/20/itinerary/99").with(user(userDetails)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenDeleteItineraryItemAsOutsider_thenReturn403() throws Exception {
        doThrow(new AccessDeniedException("denied")).when(itineraryService).deleteItineraryItem(20L, 30L, 1L);

        mockMvc.perform(delete("/trip/20/itinerary/30").with(user(userDetails)).with(csrf()))
                .andExpect(status().isForbidden());
    }
}