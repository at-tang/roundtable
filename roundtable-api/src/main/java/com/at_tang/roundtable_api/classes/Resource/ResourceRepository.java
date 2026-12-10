package com.at_tang.roundtable_api.classes.Resource;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    @Query (value = "SELECT COALESCE(MAX(r.position), 0) FROM resource r WHERE folder_id = :folder_id", nativeQuery = true)
    public int findMaximumPosition(@Param("folder_id") Long folderId);

    public Optional<Resource> findByLink(String link);

} 
