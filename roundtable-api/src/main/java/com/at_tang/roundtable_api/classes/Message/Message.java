package com.at_tang.roundtable_api.classes.Message;

import java.time.Instant;

import com.at_tang.roundtable_api.classes.Channel.Channel;
import com.at_tang.roundtable_api.classes.User.User;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Table(name = "messages")
@Data 
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Rich text
    @Column(columnDefinition = "TEXT")
    private String message = "<p><br></p>";

    private Instant dateCreated = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    @JsonIgnore 
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="channel_id")
    @JsonIgnore 
    private Channel channel;

    private boolean pinned;
}
