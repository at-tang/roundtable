package com.at_tang.roundtable_api.classes.Channel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.at_tang.roundtable_api.classes.SearchQueryParamsDto;
import com.at_tang.roundtable_api.classes.SearchQueryResultDto;
import com.at_tang.roundtable_api.classes.Channel.dto.CreateChannelDto;
import com.at_tang.roundtable_api.classes.Group.Group;
import com.at_tang.roundtable_api.classes.Group.GroupRepository;
import com.at_tang.roundtable_api.classes.Message.Message;
import com.at_tang.roundtable_api.classes.Message.MessageRepository;
import com.at_tang.roundtable_api.classes.Message.dto.MessageDto;
import com.at_tang.roundtable_api.classes.User.User;
import com.at_tang.roundtable_api.classes.User.UserRepository;

@Service 
public class ChannelService {

    private final GroupRepository groupRepository;
    private final ChannelRepository channelRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ChannelService(
        GroupRepository gr,
        ChannelRepository cr,
        MessageRepository mr,
        UserRepository ur,
        SimpMessagingTemplate smt
    ) {
        this.groupRepository = gr;
        this.channelRepository = cr;
        this.messageRepository = mr;
        this.userRepository = ur;
        this.messagingTemplate = smt;
    }

    public MessageDto convertMessageToDto(Message m) {
        MessageDto md = new MessageDto();

        User user = m.getUser();
        if (user != null) {
            md.setUsername(user.getUsername());
            md.setUserId(user.getId());
            md.setProfilePicture(user.getProfilePicture());
        }

        md.setContent(m.getMessage());
        if (m.getDateCreated() != null) {
            md.setDateCreated(m.getDateCreated().toString());
        }
        if (m.getChannel() != null) {
            md.setChannelId(m.getChannel().getId());
        }

        return md;
    }

    public ResponseEntity<Long> createChannel(Authentication auth, CreateChannelDto cc) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Group> group = groupRepository.findById(cc.groupId());
        if (!user.isPresent() || !group.isPresent()) return ResponseEntity.notFound().build();

        Channel c = new Channel();
        c.setDescription(cc.description());
        c.setGroup(group.get());
        c.setName(cc.name());

        Channel channel = channelRepository.save(c);

        return ResponseEntity.ok(channel.getId());
    }

    public ResponseEntity<Void> editChannelMetadata(Authentication auth, CreateChannelDto cc) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Group> group = groupRepository.findById(cc.groupId());
        if (!user.isPresent() || !group.isPresent()) return ResponseEntity.notFound().build();

        Optional<Channel> c = channelRepository.findById(cc.id());
        if (!c.isPresent()) return ResponseEntity.notFound().build();
        c.get().setDescription(cc.description());
        c.get().setName(cc.name());

        channelRepository.save(c.get());

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<?> deleteChannel() {
        return null;
    }

    public ResponseEntity<MessageDto> createMessage(Authentication auth, MessageDto m) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Channel> channel = channelRepository.findById(m.getChannelId());
        if (!channel.isPresent()) return ResponseEntity.notFound().build();

        Message message = new Message();
        message.setChannel(channel.get());
        message.setMessage(m.getContent());
        message.setUser(user.get());
        MessageDto result = convertMessageToDto(messageRepository.save(message));

        messagingTemplate.convertAndSend("/topic/channel/" + result.getChannelId(), result);
        return ResponseEntity.ok(result);
    }

    public ResponseEntity<SearchQueryResultDto<MessageDto>> getMessagesPaginated(Authentication auth, SearchQueryParamsDto sq) {
        List<Message> messages = messageRepository.getMessagesPaginated(sq.limit() + 1, sq.offset(), sq.time(), sq.id());

        List<MessageDto> elements = new ArrayList<>();
        for (Message m : messages) {
            elements.add(convertMessageToDto(m));
        }

        SearchQueryResultDto<MessageDto> result = new SearchQueryResultDto<>();
        result.setElements(elements);
        if (messages.size() <= sq.limit()) result.setNextPage(false);
        else result.setNextPage(true);
        return ResponseEntity.ok(result);
        
    }
    
}
