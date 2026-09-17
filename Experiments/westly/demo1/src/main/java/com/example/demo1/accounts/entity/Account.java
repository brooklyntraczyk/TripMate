package com.example.demo1.accounts.entity;

import com.example.demo1.accounts.enums.Gender;
import com.example.demo1.accounts.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "Accounts")
@Getter
@Setter
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int age;
    private boolean isActivated;
    @NonNull
    @Column(unique = true)
    private String username;
    @NonNull
    private String password;
    @NonNull
    private String email;
    private String bioDescription;
    private Role role;
    private Gender gender;
    private List<String> favoriteActivities;
}
