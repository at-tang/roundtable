package com.at_tang.roundtable_api.classes.Message.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class MessageDto {

    private Long id;
    private String username;
    private Long userId;
    private String profilePicture;
    private String content;
    private String dateCreated;
    private Long channelId;
    private boolean pinned;
    
}
