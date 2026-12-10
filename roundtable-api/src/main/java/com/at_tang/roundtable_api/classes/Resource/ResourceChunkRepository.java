package com.at_tang.roundtable_api.classes.Resource;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResourceChunkRepository extends JpaRepository<ResourceChunk, Long>{
boolean existsByResourceId(Long resourceId);

    @Query(value = """
            SELECT *
            FROM resource_chunks
            WHERE resource_id = :resourceId
            ORDER BY embedding <=> CAST(:queryEmbedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<ResourceChunk> findNearestByResourceId(
            @Param("resourceId") Long resourceId,
            @Param("queryEmbedding") String queryEmbedding,
            @Param("limit") int limit
    );

    @Query(value = """
            SELECT rc.*
            FROM resource_chunks rc
            JOIN resources r ON r.id = rc.resource_id
            WHERE r.folder_id = (
                SELECT folder_id FROM resources WHERE id = :resourceId
            )
            ORDER BY rc.embedding <=> CAST(:queryEmbedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<ResourceChunk> findNearestInResourceFolder(
            @Param("resourceId") Long resourceId,
            @Param("queryEmbedding") String queryEmbedding,
            @Param("limit") int limit
    );
    
}
