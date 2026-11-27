package com.at_tang.roundtable_api.classes.Folder.dto;

public record CreateFolderDto(
    String name,
    String description,
    Long groupId
) {
    
}
