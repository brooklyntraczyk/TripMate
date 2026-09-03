package com.example.demo1.accounts.entity;

import com.example.demo1.accounts.enums.Gender;
import com.example.demo1.accounts.enums.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Account {
    private Long id;
    private int age;
    private boolean isActivated;
    private String username;
    private String password;
    private String email;
    private String bioDescription;
    private Role role;
    private Gender gender;
    private List<String> favoriteActivities;
}
