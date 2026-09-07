package com.example.demo1.groups.entity;

import com.example.demo1.accounts.entity.Account;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GroupEntity {
    private Long id;
    // TODO: add list annotations when MySQL is connected for foreign keys
    private String name;
    private String event;
    private String trip;
    private String activity;
    private String destination;
    private List<Account> accounts;
}
