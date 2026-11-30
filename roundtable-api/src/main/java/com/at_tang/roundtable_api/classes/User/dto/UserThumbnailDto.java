package com.at_tang.roundtable_api.classes.User.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class UserThumbnailDto {
    private Long id;
    private String username;
    private String profilePicture;
}
