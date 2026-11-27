package com.at_tang.roundtable_api.s3client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class PresignUploadRequest {
    private String contentType;
    private Long fileSize;
}
