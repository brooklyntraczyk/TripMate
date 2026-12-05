package __ps_5.group_planner.ai.request;

import lombok.Data;

@Data
public class ItineraryRequest {
    private int days;
    private String destination;
    private String interests;
    private Long tripId;
}
