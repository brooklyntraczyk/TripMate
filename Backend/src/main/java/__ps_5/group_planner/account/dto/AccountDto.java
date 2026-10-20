package __ps_5.group_planner.account.dto;

import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Role;
import lombok.Data;

@Data
public class AccountDto {
    private Long id;
    private String username;
    private Role role;
    private AccountStatus status;
}
