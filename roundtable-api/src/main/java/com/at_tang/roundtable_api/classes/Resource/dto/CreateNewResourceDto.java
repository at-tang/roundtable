package com.at_tang.roundtable_api.classes.Resource.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class CreateNewResourceDto {
    private Long id;
    private String name;
    private String type;
    private Long folderId;

    private String contentType;
    private Long fileSize;
    private String rtfContent = "";
}