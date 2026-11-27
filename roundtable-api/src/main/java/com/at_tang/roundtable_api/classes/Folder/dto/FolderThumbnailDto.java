package com.at_tang.roundtable_api.classes.Folder.dto;

public record FolderThumbnailDto(
    Long id,
    String name,
    String description,
    Double totalScore
) {
    
}
