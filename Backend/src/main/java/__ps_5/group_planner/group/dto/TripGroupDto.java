package __ps_5.group_planner.group.dto;

import lombok.Data;

@Data
public class TripGroupDto {
    private Long id;
    private Long ownerId;
    private String groupName;
    private int numOfMembers;
    private int maxMembers;
    private String status;
    private String createdAt;
    private boolean isPrivate;
    private String inviteCode;
    private byte[] groupPicture;

}
