package com.at_tang.roundtable_api.security;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.classes.User.User;
import com.at_tang.roundtable_api.classes.User.UserDto;
import com.at_tang.roundtable_api.classes.User.UserRepository;



@RestController
@RequestMapping("/api/private/auth")
public class AuthController {

    private UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;

    }

    
    @PostMapping("/sync-user")
    public ResponseEntity<User> syncUser(Authentication auth, @RequestBody UserDto dto) {
        /*
        Notifies the database that a user has logged in via NextAuth
        Creates a user profile for said user if it is a new user
         */
        User user = userRepository.findByEmail(auth.getName()).map(existing -> {
            // Pre-existing user signs back in

            return userRepository.save(existing);

        }).orElseGet(() -> {

            // Create a new user
            User newUser = new User();
            newUser.setEmail(dto.getEmail());
            newUser.setUsername("user_" + UUID.randomUUID()); // Temporary username

            User userInDB =  userRepository.save(newUser);
            userInDB.setUsername("user_" + userInDB.getId()); // Default username
            return userRepository.save(userInDB);

        });

        return ResponseEntity.ok(user);
    }
}
