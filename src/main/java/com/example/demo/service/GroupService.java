package com.example.demo.service;

import com.example.demo.dto.GroupDto;
import com.example.demo.dto.CreateGroupRequest;
import com.example.demo.dto.MessageDto;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Transactional
    public GroupDto createGroup(String email, CreateGroupRequest req) {
        User creator = findUser(email);
        Group group = Group.builder()
                .name(req.name())
                .description(req.description())
                .grabLink(req.grabLink())
                .createdBy(creator)
                .build();
        groupRepository.save(group);

        // Creator becomes admin
        GroupMember admin = GroupMember.builder()
                .group(group)
                .user(creator)
                .role(GroupMember.Role.admin)
                .build();
        groupMemberRepository.save(admin);
        return toDto(group, 1);
    }

    public List<GroupDto> getMyGroups(String email) {
        User user = findUser(email);
        return groupRepository.findGroupsByMemberId(user.getId()).stream()
                .map(g -> toDto(g, g.getMembers().size()))
                .toList();
    }

    public GroupDto getGroup(Integer groupId) {
        Group g = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        return toDto(g, g.getMembers().size());
    }

    @Transactional
    public void joinGroup(String email, Integer groupId) {
        User user = findUser(email);
        if (groupMemberRepository.existsByGroupIdAndUserId(groupId, user.getId())) {
            throw new IllegalStateException("Already a member");
        }
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        groupMemberRepository.save(
            GroupMember.builder().group(group).user(user).role(GroupMember.Role.member).build()
        );
    }

    @Transactional
    public void leaveGroup(String email, Integer groupId) {
        User user = findUser(email);
        groupMemberRepository.deleteByGroupIdAndUserId(groupId, user.getId());
    }

    public List<MessageDto> getGroupMessages(Integer groupId) {
        return messageRepository.findByGroupIdOrderByCreatedAtAsc(groupId).stream()
                .map(this::toMessageDto)
                .toList();
    }

    @Transactional
    public MessageDto sendMessage(String email, Integer groupId, String content) {
        User sender = findUser(email);
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, sender.getId())) {
            throw new IllegalStateException("Not a member of this group");
        }
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        Message msg = Message.builder()
                .group(group)
                .sender(sender)
                .content(content)
                .build();
        messageRepository.save(msg);
        return toMessageDto(msg);
    }

    @Transactional
    public void updateGrabLink(String email, Integer groupId, String grabLink) {
        User user = findUser(email);
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, user.getId())
                .orElseThrow(() -> new IllegalStateException("Not a member"));
        if (member.getRole() != GroupMember.Role.admin) {
            throw new IllegalStateException("Only admin can update grab link");
        }
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        group.setGrabLink(grabLink);
        groupRepository.save(group);
    }

    // -- helpers --
    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private GroupDto toDto(Group g, int memberCount) {
        return new GroupDto(
            g.getId(), g.getName(), g.getDescription(), g.getGrabLink(),
            g.getCreatedBy().getId(), g.getCreatedBy().getDisplayName(),
            g.getCreatedAt(), memberCount
        );
    }

    private MessageDto toMessageDto(Message m) {
        return new MessageDto(
            m.getId(), m.getGroup().getId(),
            m.getSender().getId(), m.getSender().getDisplayName(),
            m.getSender().getAvatarUrl(), m.getContent(), m.getCreatedAt()
        );
    }
}
