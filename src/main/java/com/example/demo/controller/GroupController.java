package com.example.demo.controller;

import com.example.demo.dto.CreateGroupRequest;
import com.example.demo.dto.GroupDto;
import com.example.demo.dto.MessageDto;
import com.example.demo.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    /** POST /api/groups — create a group */
    @PostMapping
    public ResponseEntity<GroupDto> createGroup(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody CreateGroupRequest req) {
        return ResponseEntity.ok(groupService.createGroup(user.getUsername(), req));
    }

    /** GET /api/groups — all groups I belong to */
    @GetMapping
    public ResponseEntity<List<GroupDto>> getMyGroups(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(groupService.getMyGroups(user.getUsername()));
    }

    /** GET /api/groups/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<GroupDto> getGroup(@PathVariable Integer id) {
        return ResponseEntity.ok(groupService.getGroup(id));
    }

    /** POST /api/groups/{id}/join */
    @PostMapping("/{id}/join")
    public ResponseEntity<Void> joinGroup(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Integer id) {
        groupService.joinGroup(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    /** DELETE /api/groups/{id}/leave */
    @DeleteMapping("/{id}/leave")
    public ResponseEntity<Void> leaveGroup(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Integer id) {
        groupService.leaveGroup(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/groups/{id}/messages — message history */
    @GetMapping("/{id}/messages")
    public ResponseEntity<List<MessageDto>> getMessages(@PathVariable Integer id) {
        return ResponseEntity.ok(groupService.getGroupMessages(id));
    }

    /** POST /api/groups/{id}/messages — REST fallback for sending */
    @PostMapping("/{id}/messages")
    public ResponseEntity<MessageDto> sendMessage(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(groupService.sendMessage(user.getUsername(), id, body.get("content")));
    }

    /** PATCH /api/groups/{id}/grab-link — update Grab order link */
    @PatchMapping("/{id}/grab-link")
    public ResponseEntity<Void> updateGrabLink(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        groupService.updateGrabLink(user.getUsername(), id, body.get("grabLink"));
        return ResponseEntity.noContent().build();
    }
}
