package com.at_tang.roundtable_api.classes.relationships.FolderRating;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FolderRatingRepository extends JpaRepository<FolderRating, FolderRatingId> {
    void deleteAllByFolder_Id(Long folderId);
}
