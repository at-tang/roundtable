package com.at_tang.roundtable_api.classes.Resource.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class ResourceDetailDto {

    private String name;
    private String type;
    private String link;
    private Long id;
    private Long folderId;
    private Long groupId;
    private int position;
    
}
