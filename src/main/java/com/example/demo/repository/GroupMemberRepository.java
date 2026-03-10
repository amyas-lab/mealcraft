package com.example.demo.repository;

import com.example.demo.entity.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Integer> {
    Optional<GroupMember> findByGroupIdAndUserId(Integer groupId, Integer userId);
    List<GroupMember> findByGroupId(Integer groupId);
    boolean existsByGroupIdAndUserId(Integer groupId, Integer userId);
    void deleteByGroupIdAndUserId(Integer groupId, Integer userId);
}
