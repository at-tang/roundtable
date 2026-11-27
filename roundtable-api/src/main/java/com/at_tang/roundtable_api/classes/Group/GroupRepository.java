package com.at_tang.roundtable_api.classes.Group;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GroupRepository extends JpaRepository<Group, Long> {

    @Query(value="SELECT g.* FROM group_memberships gm JOIN groups g ON gm.group_id = g.id WHERE gm.user_id = :userId", nativeQuery = true)
    public List<Group> getAllGroupsByUser(@Param("userId") Long userId);

    @Query(value=
        """
        SELECT * FROM groups g WHERE g.date_created < :time 
        AND (g.name ILIKE CONCAT('%', :query, '%') ESCAPE \\\\ 
        OR g.description ILIKE CONCAT('%', :query, '%') ESCAPE \\\\) 
        LIMIT :limit OFFSET :offset
        """,nativeQuery=true)
    public List<Group> getGroupsPaginated(@Param("time") Instant time, @Param("query") String query, @Param("limit") int limit, @Param("offset") int offset);

}
