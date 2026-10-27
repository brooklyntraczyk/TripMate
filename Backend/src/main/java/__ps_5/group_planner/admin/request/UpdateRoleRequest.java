package __ps_5.group_planner.admin.request;

import __ps_5.group_planner.account.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateRoleRequest {
    @NotNull(message = "role is required")
    private Role role;
}