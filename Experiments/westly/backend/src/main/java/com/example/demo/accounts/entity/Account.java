package com.example.demo.accounts.entity;

import com.example.demo.accounts.enums.Gender;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Account {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password;
    private String role = "ROLE_USER";
    private String bioDescription;
    private List<String> favoriteActivities;
    private int age;
    private Gender gender;
    private String email; // TODO: I believe there's jakarta validation to ensure email is accurate
}
