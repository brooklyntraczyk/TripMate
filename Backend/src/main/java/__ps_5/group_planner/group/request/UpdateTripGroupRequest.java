package __ps_5.group_planner.group.request;

import lombok.Data;

@Data
public class UpdateTripGroupRequest {
    private Long id;
    private String groupName;
    private int numOfMembers;
    private int maxMembers;
    private int plannerId;
    private String status;
    private boolean isPrivate;
    private byte[] groupPicture;
}
