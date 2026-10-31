package __ps_5.group_planner.map_pins.request;

import lombok.Data;

@Data
public class GetNearbyCategoryPinsRequest {
    private String category;
    private double latitude;
    private double longitude;
    double radius;
}
