package __ps_5.group_planner.group.request;

import lombok.Data;

@Data
public class UpdateTripGroupRequest {
    private String groupName;
    private int numOfMembers;
    private int maxMembers;
    private String status;
    private boolean isPrivate;
    private String inviteCode;
    private byte[] groupPicture;
}
