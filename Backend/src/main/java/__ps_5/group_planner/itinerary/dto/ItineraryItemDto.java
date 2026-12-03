package __ps_5.group_planner.itinerary.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ItineraryItemDto {
    private Long id;
    private Long tripId;
    private String title;
    @JsonFormat(pattern = "MM-dd-yyyy")
    private LocalDate date;
    @JsonFormat(pattern = "HH:mm")
    private LocalTime time;
    private String location;
    private String description;
    private String createdBy;
}