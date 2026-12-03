package com.at_tang.roundtable_api.classes.Folder;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FolderRepository extends JpaRepository<Folder, Long> {
    @Query (value = "SELECT COALESCE(MAX(f.position), 0) FROM folders f WHERE group_id = :group_id", nativeQuery = true)
    public int findMaximumPosition(@Param("group_id") Long groupId);

    @Query (value="SELECT * FROM folders f WHERE f.group_id = :group_id ORDER BY f.position ASC LIMIT :limit OFFSET :offset", nativeQuery = true)
    public List<Folder> findFoldersByGroup(@Param("group_id") Long groupId, @Param("limit") int limit, @Param("offset") int offset);

    @Query (value="SELECT * FROM folders f WHERE f.group_id = :group_id ORDER BY f.position ASC", nativeQuery = true)
    public List<Folder> findAllFoldersByGroup(@Param("group_id") Long groupId);
}
