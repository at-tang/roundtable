package com.at_tang.roundtable_api.classes.Group.dto;

import java.time.Instant;
import java.util.List;

import com.at_tang.roundtable_api.classes.Channel.dto.ChannelThumbnailDto;
import com.at_tang.roundtable_api.classes.Folder.dto.FolderDetailDto;



public record GroupDetailDto (
     Long id,
     String name,
     String description,
     String profilePicture,
     String banner,
     int memberCount,

     List<ChannelThumbnailDto> channels,
     List<FolderDetailDto> folders,
     Instant dateCreated,
     Instant dateLastUpdated
    
){}
