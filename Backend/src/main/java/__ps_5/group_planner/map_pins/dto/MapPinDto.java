package __ps_5.group_planner.map_pins.dto;

import lombok.Data;

@Data
public class MapPinDto {
    private Long id;
    private double latitude;
    private double longitude;
    private String title;
    private String description;
    private String category;
    private byte[] locationPicture;
}
