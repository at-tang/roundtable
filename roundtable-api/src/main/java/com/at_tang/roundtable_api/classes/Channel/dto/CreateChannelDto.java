package com.at_tang.roundtable_api.classes.Channel.dto;

public record CreateChannelDto(
    Long id,
    String name,
    String description,
    String type,
    Long groupId,
    Long folderId,
    int totalMessages,
    String groupProfilePicture,
    String groupName
) {
    
}
