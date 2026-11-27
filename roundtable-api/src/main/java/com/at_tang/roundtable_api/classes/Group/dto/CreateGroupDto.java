package com.at_tang.roundtable_api.classes.Group.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CreateGroupDto
 */

@AllArgsConstructor 
@NoArgsConstructor 
@Data 
public class CreateGroupDto {

    /*
    A DTO sent by the frontend, indicating the parameters
    for a new group
     */

    private String name;
    private String description;

}
