package com.at_tang.roundtable_api.classes.Group;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GroupRepository extends JpaRepository<Group, Long> {

    @Query(value="SELECT g.* FROM group_memberships gm JOIN groups g ON gm.group_id = g.id WHERE gm.user_id = :userId", nativeQuery = true)
    public List<Group> getAllGroupsByUser(@Param("userId") Long userId);

    @Query(value="""
        SELECT * FROM groups g
        WHERE (g.date_created < :time)
        AND (:query IS NULL OR :query = ''
             OR g.name ILIKE CONCAT('%', :query, '%')
             OR g.description ILIKE CONCAT('%', :query, '%'))
        ORDER BY g.date_created DESC, g.id DESC
        LIMIT :limit OFFSET :offset
        """, nativeQuery = true)
    public List<Group> getGroupsPaginated(@Param("time") Instant time, @Param("query") String query, @Param("limit") int limit, @Param("offset") int offset);

    @Query(value="""
        SELECT COUNT(*) FROM groups g
        WHERE (g.date_created < :time)
        AND (:query IS NULL OR :query = ''
             OR g.name ILIKE CONCAT('%', :query, '%')
             OR g.description ILIKE CONCAT('%', :query, '%'))
        """, nativeQuery = true)
    public long countGroupsMatching(@Param("time") Instant time, @Param("query") String query);

}
