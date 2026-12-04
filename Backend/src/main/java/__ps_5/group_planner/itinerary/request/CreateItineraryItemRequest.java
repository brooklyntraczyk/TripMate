package __ps_5.group_planner.itinerary.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateItineraryItemRequest {
    @NotBlank(message = "title is required")
    @Size(max = 100, message = "title must be 100 characters or less")
    private String title;

    @NotNull(message = "date is required (MM-dd-yyyy)")
    @JsonFormat(pattern = "MM-dd-yyyy")
    private LocalDate date;

    @NotNull(message = "time is required (HH:mm)")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime time;

    @NotBlank(message = "location is required")
    @Size(max = 200, message = "location must be 200 characters or less")
    private String location;

    @Size(max = 1000, message = "description must be 1000 characters or less")
    private String description;
}