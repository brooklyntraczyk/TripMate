package com.example.demo1.accounts.request;

import com.example.demo1.accounts.enums.Role;
import lombok.Data;

@Data
public class CreateAccountRequest {
    private String username;
    private String password;
    private String email;
    private Role role;
}
