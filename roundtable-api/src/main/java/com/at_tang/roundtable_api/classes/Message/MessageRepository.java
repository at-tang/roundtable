package com.at_tang.roundtable_api.classes.Message;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query(value="SELECT * FROM messages m WHERE date_created < :time AND channel_id = :channel_id ORDER BY date_created DESC LIMIT :limit OFFSET :offset", nativeQuery = true)
    public List<Message> getMessagesPaginated(@Param("limit") int limit, @Param("offset") int offset, @Param("time") Instant time, @Param("channel_id") Long channelId);
}
