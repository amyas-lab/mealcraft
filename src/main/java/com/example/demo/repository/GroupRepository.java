package com.example.demo.repository;

import com.example.demo.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface GroupRepository extends JpaRepository<Group, Integer> {

    List<Group> findByCreatedById(Integer userId);

    /** Groups the given user is a member of */
    @Query("""
        SELECT g FROM Group g
        JOIN g.members m
        WHERE m.user.id = :userId
    """)
    List<Group> findGroupsByMemberId(@Param("userId") Integer userId);
}
