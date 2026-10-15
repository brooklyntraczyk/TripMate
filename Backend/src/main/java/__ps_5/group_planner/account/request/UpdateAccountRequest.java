package __ps_5.group_planner.account.request;

import __ps_5.group_planner.account.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class UpdateAccountRequest {
    private String email;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be a valid E.164 format")
    private String phoneNumber;

    private Gender gender;
    private String dob;
    private String bioDescription;
    private List<String> activities;
    private byte[] profilePic;
}