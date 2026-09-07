package com.example.demo1.groups.controller;

import com.example.demo1.groups.request.UpdateGroupRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/group")
public class GroupController {

    @GetMapping("/{id}")
    public void getGroupById(@PathVariable Long id) {
        // TODO
    }

    @GetMapping("/name/{name}")
    public void getGroupByName(@PathVariable String name) {
        // TODO
    }

    @PostMapping
    public void createGroup(@RequestBody List<Long> accountIds) {
        // TODO
    }

    @PutMapping
    public void updateGroup(@RequestBody UpdateGroupRequest request) {
        // TODO
    }

    @DeleteMapping("/{id}")
    public void deleteGroupById(@PathVariable Long id) {
        // TODO
    }

    @DeleteMapping("/name/{name}")
    public void deleteGroupByName(@PathVariable String name) {
        // TODO
    }
}
