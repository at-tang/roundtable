package com.at_tang.roundtable_api.classes.Folder.dto;

public record EditFolderMetadataDto(
    Long folderId,
    String name,
    String description
) {
    
}
