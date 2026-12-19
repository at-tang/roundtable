package com.at_tang.roundtable_api.classes.Message;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query(value="SELECT msg.* FROM (SELECT * FROM messages m WHERE m.date_created < :time AND m.channel_id = :channel_id ORDER BY m.date_created DESC, m.id DESC LIMIT :limit OFFSET :offset) AS msg ORDER BY msg.date_created ASC, msg.id ASC", nativeQuery = true)
    public List<Message> getMessagesPaginated(@Param("limit") int limit, @Param("offset") int offset, @Param("time") Instant time, @Param("channel_id") Long channelId);

    @Query(value="SELECT * FROM messages m WHERE date_created < :time AND channel_id = :channel_id AND pinned = true ORDER BY date_created ASC",nativeQuery = true)
    public List<Message> getPinnedMessagesByChannel(@Param("time") Instant time, @Param("channel_id") Long channelId);

    @Query(value="SELECT * FROM messages m WHERE pinned = true AND channel_id = :channel_id ORDER BY date_created DESC LIMIT 1", nativeQuery = true)
    public Optional<Message> getLatestPinnedMessageByChannel(@Param("channel_id") Long channelId);

    @Query(value="SELECT COUNT(*) FROM messages m WHERE m.channel_id = :channelId", nativeQuery = true)
    public int countMessagesByChannelId(@Param("channelId") Long channelId);
}
