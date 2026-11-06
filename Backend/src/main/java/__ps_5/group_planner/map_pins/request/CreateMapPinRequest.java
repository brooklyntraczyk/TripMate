package __ps_5.group_planner.map_pins.request;

import lombok.Data;

@Data
public class CreateMapPinRequest {
    private double latitude;
    private double longitude;
    private String title;
    private String description;
    private String category;
    private byte[] locationPicture;
}
