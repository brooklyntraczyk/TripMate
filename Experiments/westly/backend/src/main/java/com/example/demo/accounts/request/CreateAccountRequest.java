package com.example.demo.accounts.request;

import lombok.Data;

@Data
public class CreateAccountRequest {
    private String username;
    private String password;
}
