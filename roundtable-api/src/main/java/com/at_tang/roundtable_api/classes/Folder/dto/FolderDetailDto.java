package com.at_tang.roundtable_api.classes.Folder.dto;

import java.util.List;

import com.at_tang.roundtable_api.classes.Channel.dto.ChannelThumbnailDto;
import com.at_tang.roundtable_api.classes.Resource.dto.ResourceDetailDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor 
@NoArgsConstructor 
@Data 
public class FolderDetailDto {

    private Long id;
    private String name;
    private String description;
    private Double totalScore;
    private int totalUsersScored;
    private int views;
    private String dateCreated;
    private String dateLastUpdated;
    private List<ChannelThumbnailDto> channels;
    private List<ResourceDetailDto> resources;
    private Long groupId; 

    
}
