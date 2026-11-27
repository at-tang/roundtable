package com.at_tang.roundtable_api.s3client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class UploadUrlDto {

    private String uploadUrl;
    private String fileName;
    
}
