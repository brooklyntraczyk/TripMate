package com.example.demo.accounts.request;

import lombok.Data;

@Data
public class AccountLoginRequest {
    private String username;
    private String password;
}
