package com.at_tang.roundtable_api.classes.User;



import jakarta.persistence.Column;

import jakarta.persistence.Entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String email;
    

    @Column(unique = true, nullable = false)
    private String username;

    @Column(name="profile_picture")
    private String profilePicture = "/profile_picture_placeholder.png";




}
