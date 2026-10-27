package __ps_5.group_planner.admin.dto;

import __ps_5.group_planner.account.enums.AccountStatus;
import __ps_5.group_planner.account.enums.Role;
import lombok.Data;

@Data
public class AdminUserDto {
    private Long id;
    private String username;
    private String email;
    private String phoneNumber;
    private Role role;
    private AccountStatus status;
}