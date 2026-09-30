package __ps_5.group_planner.account.request;

import __ps_5.group_planner.account.enums.Gender;
import __ps_5.group_planner.account.enums.Role;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CreateAccountRequest {
    private String email;
    private String username;
    private String password;
    private Role role;
    private Gender gender;
    private String dob;
    private String age;
    private String bioDescription;
    private String phoneNumber;
    private List<String> activities;
}
