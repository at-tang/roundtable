package com.at_tang.roundtable_api.classes.relationships.GroupMembership;

import java.time.Instant;

import com.at_tang.roundtable_api.classes.Group.Group;
import com.at_tang.roundtable_api.classes.User.User;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Table(name = "group_memberships")
@Data 
public class GroupMembership {

    @EmbeddedId 
    private GroupUserId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("groupId")
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    private Instant dateJoined = Instant.now();

    private Instant dateLastAccessed = Instant.now();
}
