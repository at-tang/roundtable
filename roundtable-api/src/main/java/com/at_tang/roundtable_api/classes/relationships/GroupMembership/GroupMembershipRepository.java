package com.at_tang.roundtable_api.classes.relationships.GroupMembership;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.at_tang.roundtable_api.classes.Group.Group;

public interface GroupMembershipRepository extends JpaRepository<GroupMembership, GroupUserId> {
        @Query(value="SELECT CASE WHEN EXISTS (SELECT 1 FROM group_memberships WHERE group_id = :groupId AND user_id = :userId) THEN 1 ELSE 0 END", nativeQuery = true) 
    public boolean existsByUserIdAndGroupId(@Param("userId") Long userId, @Param("groupId") Long groupId);


}
