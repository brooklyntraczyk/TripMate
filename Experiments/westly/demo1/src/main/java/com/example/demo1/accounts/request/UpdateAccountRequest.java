package com.example.demo1.accounts.request;

import com.example.demo1.accounts.enums.Gender;
import lombok.Data;

import java.util.List;

@Data
public class UpdateAccountRequest {
    private int age;
    private String username;
    private String password;
    private String email;
    private String bioDescription;
    private Gender gender;
    private List<String> favoriteActivities;
}
