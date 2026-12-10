package com.at_tang.roundtable_api.s3client;

import java.time.Duration;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Service 
public class S3Service {
    private final S3Presigner s3Presigner;
    private final S3Client s3client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public S3Service(S3Presigner s3Presigner, S3Client s3client) {
        this.s3Presigner = s3Presigner;
        this.s3client = s3client;
    }


    public UploadUrlDto createUploadUrl(String fileName, String contentType) {
        /*
        Generates a URL for the frontend to upload a file onto S3

        Returns
        uploadUrl - send to frontend to upload file
        fileName - place inside database for future reference

         */
        String uniqueFileName = UUID.randomUUID().toString();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueFileName)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10)) // URL valid for 10 minutes
                .putObjectRequest(putObjectRequest)
                .build();

        String uploadUrl = s3Presigner.presignPutObject(presignRequest).url().toString();

        return new UploadUrlDto(uploadUrl, uniqueFileName);

 
    }

    public String createDownloadUrl(String s3Key) {
        /*
        Create a URL for the frontend user to view an image
         */
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15))
                .getObjectRequest(getObjectRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

    public byte[] getObjectAsBytes(GetObjectRequest gor) {
        return s3client.getObjectAsBytes(gor).asByteArray();
    }




    
}
