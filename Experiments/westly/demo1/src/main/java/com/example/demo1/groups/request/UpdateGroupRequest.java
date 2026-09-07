package com.example.demo1.groups.request;

import com.example.demo1.accounts.entity.Account;
import lombok.Data;

import java.util.List;

@Data
public class UpdateGroupRequest {
    private String name;
    private String event;
    private String trip;
    private String activity;
    private String destination;
    private List<Account> accounts;
}
