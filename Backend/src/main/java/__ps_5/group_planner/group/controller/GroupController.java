package __ps_5.group_planner.group.controller;

import __ps_5.group_planner.group.request.CreateGroupRequest;
import __ps_5.group_planner.group.request.UpdateGroupRequest;
import __ps_5.group_planner.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/group")
@RequiredArgsConstructor
public class GroupController {

    // TODO: implement functionality

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getGroupById(@PathVariable Long id) {
        return null;
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllGroups() {
        return null;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createGroup(@RequestBody CreateGroupRequest request) {
        return null;
    }

    @PutMapping
    public ResponseEntity<ApiResponse> updateGroup(@RequestBody UpdateGroupRequest request) {
        return null;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteGroupById(@PathVariable Long id) {
        return null;
    }

}
