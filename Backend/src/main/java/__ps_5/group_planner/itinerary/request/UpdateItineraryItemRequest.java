package __ps_5.group_planner.itinerary.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class UpdateItineraryItemRequest {
    @Size(max = 100, message = "title must be 100 characters or less")
    private String title;

    @JsonFormat(pattern = "MM-dd-yyyy")
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime time;

    @Size(max = 200, message = "location must be 200 characters or less")
    private String location;

    @Size(max = 1000, message = "description must be 1000 characters or less")
    private String description;
}