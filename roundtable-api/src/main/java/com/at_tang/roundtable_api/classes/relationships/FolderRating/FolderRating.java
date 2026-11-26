package com.at_tang.roundtable_api.classes.relationships.FolderRating;


import java.time.Instant;

import com.at_tang.roundtable_api.classes.User.User;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Data 
@Table (name = "folder_ratings")
public class FolderRating {

    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private FolderRatingId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("folderId")
    @JoinColumn(name = "folder_id", nullable = false)
    private User folder;

    private Double rating;

    private Instant ratedAt = Instant.now();
}
