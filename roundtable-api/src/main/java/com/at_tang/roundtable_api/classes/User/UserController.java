package com.at_tang.roundtable_api.classes.User;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.s3client.PresignUploadRequest;
import com.at_tang.roundtable_api.s3client.PresignUploadResponse;

@RestController
@RequestMapping("/api/private/user")
@CrossOrigin(origins = "${app.frontend.url}")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/update/profile-picture")
    public ResponseEntity<PresignUploadResponse> changeProfilePicture(
        Authentication auth,
        @RequestBody PresignUploadRequest request
    ) {
        return userService.changeProfilePicture(auth, request);
    }

    @PutMapping("/update/username")
    public ResponseEntity<Void> changeUsername(
        Authentication auth,
        @RequestParam String newUsername
    ) {
        return userService.changeUsername(auth, newUsername);
    }
}
