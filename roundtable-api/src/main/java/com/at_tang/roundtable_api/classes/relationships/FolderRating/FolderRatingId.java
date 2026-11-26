package com.at_tang.roundtable_api.classes.relationships.FolderRating;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Embeddable
@AllArgsConstructor 
@NoArgsConstructor 
@Data 
public class FolderRatingId {
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "folder_id", nullable = false)
    private Long folderId;    


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FolderRatingId that)) return false;
        return Objects.equals(userId, that.userId) &&
               Objects.equals(folderId, that.folderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, folderId);
    }   
}



