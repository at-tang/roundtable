package com.at_tang.roundtable_api.security;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.classes.User.User;
import com.at_tang.roundtable_api.classes.User.UserDto;
import com.at_tang.roundtable_api.classes.User.UserRepository;



@RestController
@RequestMapping("/api/public/auth")
public class AuthController {

    private UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;

    }

    
    @PostMapping("/sync-user")
    public ResponseEntity<?> syncUser(@RequestBody UserDto dto) {
        /*
        Notifies the database that a user has logged in via NextAuth
        Creates a user profile for said user if it is a new user

         */
        User user = userRepository.findByEmail(dto.getEmail()).map(existing -> {
            // Pre-existing user signs back in

            return userRepository.save(existing);


        }).orElseGet(() -> {

            // Create a new user
            User newUser = new User();
            newUser.setEmail(dto.getEmail());
            newUser.setUsername("user_" + dto.getEmail());

            User userInDB =  userRepository.save(newUser);
            userInDB.setUsername("user_" + userInDB.getUserId());
            return userRepository.save(userInDB);

        });

        return ResponseEntity.ok(user);
    }
}
