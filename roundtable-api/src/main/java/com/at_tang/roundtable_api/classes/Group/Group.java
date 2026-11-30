package com.at_tang.roundtable_api.classes.Group;

import java.time.Instant;
import java.util.List;

import com.at_tang.roundtable_api.classes.Channel.Channel;
import com.at_tang.roundtable_api.classes.Folder.Folder;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Table(name = "groups")
@Data 
public class Group {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length=50, unique=true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description = "<p><br></p>";

    @Column(columnDefinition = "TEXT")
    private String profilePicture = "/profile_picture_placeholder.png";

    @Column(columnDefinition = "TEXT")
    private String banner = "/placeholder_background.png";


    private Instant dateCreated = Instant.now(); 
    private Instant dateLastUpdated = Instant.now();

    @Column(name = "member_count")
    private int memberCount = 0;


    // Foreign Keys
    @OneToMany(mappedBy="group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Folder> folders;

    @OneToMany(mappedBy="group", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Channel> channels;


    
}
