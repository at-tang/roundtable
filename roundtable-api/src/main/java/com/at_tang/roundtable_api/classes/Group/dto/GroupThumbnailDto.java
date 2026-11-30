package com.at_tang.roundtable_api.classes.Group.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor 
@NoArgsConstructor 
@Data 
public class GroupThumbnailDto {

    private Long id;
    private String name;
    private String description;
    private String profilePicture;
    private String banner;
    private int memberCount;
    private boolean userJoined;


    
}

