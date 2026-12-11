package com.at_tang.roundtable_api.classes.User;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.at_tang.roundtable_api.s3client.PresignUploadRequest;
import com.at_tang.roundtable_api.s3client.PresignUploadResponse;
import com.at_tang.roundtable_api.s3client.S3Service;
import com.at_tang.roundtable_api.s3client.UploadUrlDto;

import jakarta.transaction.Transactional;

@Service 
public class UserService {

    private final UserRepository userRepository;
    private final S3Service s3;

    public UserService(UserRepository u, S3Service s3) {
        this.s3 = s3;
        this.userRepository = u;
    }

    @Transactional
    public ResponseEntity<PresignUploadResponse> changeProfilePicture(Authentication auth, PresignUploadRequest pur) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();
        if (pur == null || pur.getContentType() == null || pur.getContentType().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        UploadUrlDto uploadUrl = s3.createUploadUrl("", pur.getContentType());
        user.get().setProfilePicture(uploadUrl.getFileName());
        userRepository.save(user.get());

        PresignUploadResponse result = new PresignUploadResponse();
        result.setKey(uploadUrl.getFileName());
        result.setLink(uploadUrl.getUploadUrl());
        return ResponseEntity.ok(result);
    }

    @Transactional
    public ResponseEntity<Void> changeUsername(Authentication auth, String newUsername) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        if (newUsername == null || newUsername.length() < 8) return ResponseEntity.badRequest().build();

        long duplicates = userRepository.countByUsername(newUsername);
        if (duplicates != 0 && !newUsername.equals(user.get().getUsername())) {
            return ResponseEntity.notFound().build();
        }

        user.get().setUsername(newUsername);
        userRepository.save(user.get());

        return ResponseEntity.ok().build();
    }
    
}
