package com.at_tang.roundtable_api.classes.Group.dto;

import java.time.Instant;
import java.util.List;

import com.at_tang.roundtable_api.classes.Channel.dto.ChannelThumbnailDto;



public record GroupDetailDto (
     Long id,
     String name,
     String description,
     String profilePicture,
     String banner,
     int memberCount,

     List<ChannelThumbnailDto> channels,
     Instant dateCreated,
     Instant dateLastUpdated
    
){}
