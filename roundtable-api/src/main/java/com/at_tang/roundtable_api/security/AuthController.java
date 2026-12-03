package com.at_tang.roundtable_api.security;

import java.util.UUID;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.classes.User.User;
import com.at_tang.roundtable_api.classes.User.UserRepository;



@RestController
@RequestMapping("/api/private/auth")
public class AuthController {

    private UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;

    }

    
    @Transactional
    @PostMapping("/sync-user")
    public ResponseEntity<User> syncUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()
                || auth.getName() == null || auth.getName().isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = auth.getName();
        return userRepository.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setUsername("user_" + UUID.randomUUID());

                    User userInDB = userRepository.save(newUser);
                    userInDB.setUsername("user_" + userInDB.getId());
                    return ResponseEntity.ok(userRepository.save(userInDB));
                });
    }

    @GetMapping("/test")
    public ResponseEntity<String> test(Authentication auth) {
        return ResponseEntity.ok(auth.getName());
    }
}
