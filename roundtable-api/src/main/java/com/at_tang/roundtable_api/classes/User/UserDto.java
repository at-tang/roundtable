package com.at_tang.roundtable_api.classes.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UserDto
 * Contains all non-post user data
 */
@NoArgsConstructor 
@AllArgsConstructor 
@Data 
public class UserDto {
    private String email = "";
    private String name = "";


}
