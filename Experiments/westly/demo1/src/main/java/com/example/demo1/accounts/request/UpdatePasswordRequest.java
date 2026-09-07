package com.example.demo1.accounts.request;

import lombok.Data;

@Data
public class UpdatePasswordRequest {
    private String username;
    private String oldPassword;
    private String newPassword;
}
