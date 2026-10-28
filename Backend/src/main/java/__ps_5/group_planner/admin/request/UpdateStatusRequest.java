package __ps_5.group_planner.admin.request;

import __ps_5.group_planner.account.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @NotNull(message = "status is required")
    private AccountStatus status;
}