package com.at_tang.roundtable_api.classes.Folder;

import java.time.Instant;
import java.util.List;

import com.at_tang.roundtable_api.classes.Group.Group;
import com.at_tang.roundtable_api.classes.Resource.Resource;
import com.at_tang.roundtable_api.classes.User.User;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Table(name = "folders")
@Data 
public class Folder {

    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    // Basic metadata
    private String name;
    private String description;

    private boolean editPublic;
    private boolean viewPublic;

    // Scoring analytics
    private Double totalScore;
    private int totalUsersScored;
    private int views;

    // Date metadata
    private Instant dateCreated = Instant.now(); 
    private Instant dateLastUpdated = Instant.now();

    // Foreign Keys
    @OneToMany(mappedBy="folder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Resource> resources;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    @JsonIgnore 
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="group_id")
    @JsonIgnore 
    private Group group;



    
    
}
