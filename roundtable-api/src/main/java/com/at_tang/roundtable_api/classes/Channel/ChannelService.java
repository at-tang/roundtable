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
import com.at_tang.roundtable_api.classes.Folder.Folder;
import com.at_tang.roundtable_api.classes.Folder.FolderRepository;
import com.at_tang.roundtable_api.classes.Message.Message;
import com.at_tang.roundtable_api.classes.Message.MessageRepository;
import com.at_tang.roundtable_api.classes.Message.dto.MessageDto;
import com.at_tang.roundtable_api.classes.User.User;
import com.at_tang.roundtable_api.classes.User.UserRepository;
import com.at_tang.roundtable_api.classes.relationships.GroupMembership.GroupMembershipRepository;
import com.at_tang.roundtable_api.s3client.S3Service;

@Service 
public class ChannelService {
    /*
    A service containing the business logic for Channels and their corresponding Message classes

    Channel - a forum where users in the same group can chat
    Messages - the messages the comprise the discussion
     */

    private final GroupRepository groupRepository;
    private final ChannelRepository channelRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final GroupMembershipRepository groupMembershipRepository;
    private final S3Service s3;

    public ChannelService(
        GroupRepository gr,
        ChannelRepository cr,
        MessageRepository mr,
        UserRepository ur,
        SimpMessagingTemplate smt,
        GroupMembershipRepository gm,
        S3Service s3
    ) {
        this.groupRepository = gr;
        this.channelRepository = cr;
        this.messageRepository = mr;
        this.userRepository = ur;
        this.messagingTemplate = smt;
        this.groupMembershipRepository = gm;
        this.s3 = s3;
    }

    public MessageDto convertMessageToDto(Message m) {
        /*
        Helper class that converts a Message to its DTO form,
        mainly for sending to the frontend

        Pre-condition: Message m is a valid message
        Post-condition: Returns a MessageDTO
         */
        MessageDto md = new MessageDto();

        User user = m.getUser();

        md.setId(m.getId());
        if (user != null) {
            md.setUsername(user.getUsername());
            md.setUserId(user.getId());
            if (user.getProfilePicture().charAt(0) == '/') {
                md.setProfilePicture(user.getProfilePicture());
            }
            else {
                md.setProfilePicture(s3.createDownloadUrl(user.getProfilePicture()));
            }
            
        }

        md.setContent(m.getMessage());
        if (m.getDateCreated() != null) {
            md.setDateCreated(m.getDateCreated().toString());
        }
        if (m.getChannel() != null) {
            md.setChannelId(m.getChannel().getId());
        }

        md.setPinned(m.isPinned());

        return md;
    }

    // Channel Functions :========================================================

    private Optional<Group> getChannelGroup(Channel channel) {
        Folder folder = channel.getFolder();
        if (folder != null && folder.getGroup() != null) {
            return Optional.of(folder.getGroup());
        }
        return Optional.ofNullable(channel.getGroup());
    }


    public ResponseEntity<Long> createChannel(Authentication auth, CreateChannelDto cc) {
        if (cc.groupId() == null || cc.folderId() != null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(cc.groupId());
        if (group.isEmpty()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();

        Channel c = new Channel();
        c.setDescription(cc.description());
        c.setName(cc.name());
        c.setGroup(group.get());

        Channel channel = channelRepository.save(c);

        return ResponseEntity.ok(channel.getId());
    }

    public ResponseEntity<CreateChannelDto> getChannelDetails(Authentication auth, Long channelId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Channel> channel = channelRepository.findById(channelId);
        if (!user.isPresent() || !channel.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = getChannelGroup(channel.get());
        if (!group.isPresent()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();

        Channel c = channel.get();

        // Group Profile Picture, convert to s3 link if stored on AWS
        String groupProfilePicture = c.getGroup().getProfilePicture();
        if (c.getGroup().getProfilePicture().charAt(0) != '/'){
            groupProfilePicture = s3.createDownloadUrl(groupProfilePicture);
        }

        CreateChannelDto cc = new CreateChannelDto(
            c.getId(),
            c.getName(),
            c.getDescription(),
            "",
            c.getFolder() == null ? c.getGroup().getId() : null,
            c.getFolder() == null ? null : c.getFolder().getId(),
            messageRepository.countMessagesByChannelId(channelId),
            groupProfilePicture,
            c.getGroup().getName()
        );
        return ResponseEntity.ok(cc);

    }


    public ResponseEntity<Void> editChannelMetadata(Authentication auth, CreateChannelDto cc) {
        if (cc.groupId() == null || cc.folderId() != null || cc.id() == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Channel> c = channelRepository.findById(cc.id());
        if (user.isEmpty() || c.isEmpty()) return ResponseEntity.notFound().build();
        if (c.get().getFolder() != null) return ResponseEntity.badRequest().build();

        Optional<Group> currentGroup = getChannelGroup(c.get());
        Optional<Group> targetGroup = groupRepository.findById(cc.groupId());

        if (currentGroup.isEmpty() || targetGroup.isEmpty()) return ResponseEntity.notFound().build();
        if (!currentGroup.get().getId().equals(targetGroup.get().getId())) {
            return ResponseEntity.badRequest().build();
        }
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), targetGroup.get().getId())) {
            return ResponseEntity.status(401).build();
        }

        c.get().setDescription(cc.description());
        c.get().setName(cc.name());
        c.get().setGroup(targetGroup.get());
        channelRepository.save(c.get());
        return ResponseEntity.ok().build();
    }


    public ResponseEntity<Void> deleteChannel(Authentication auth, Long channelId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Channel> channel = channelRepository.findById(channelId);
        if (!user.isPresent() || !channel.isPresent()) return ResponseEntity.notFound().build();
        if (channel.get().getFolder() != null) return ResponseEntity.badRequest().build();

        Optional<Group> group = getChannelGroup(channel.get());
        if (!group.isPresent()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();

        channelRepository.deleteById(channelId);
        return ResponseEntity.ok().build();
    }


    // Message Functions :========================================================


    public ResponseEntity<MessageDto> createMessage(Authentication auth, MessageDto m) {
        Optional<User> user = userRepository.findByEmail(auth.getName());

        Optional<Channel> channel = channelRepository.findById(m.getChannelId());
        if (!channel.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = getChannelGroup(channel.get());
        if (!user.isPresent() || !group.isPresent()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();

        Message message = new Message();
        message.setChannel(channel.get());
        message.setMessage(m.getContent());
        message.setPinned(m.isPinned());
        message.setUser(user.get());
        MessageDto result = convertMessageToDto(messageRepository.save(message));

        messagingTemplate.convertAndSend("/private/topic/channel/" + result.getChannelId(), result);
        return ResponseEntity.ok(result);
    }

    
    public ResponseEntity<SearchQueryResultDto<MessageDto>> getMessagesPaginated(Authentication auth, SearchQueryParamsDto sq) {
        /*
        Get all messages, paginated

         */
        Optional<User> user = userRepository.findByEmail(auth.getName());
         Optional<Channel> channel = channelRepository.findById(sq.id());
         if (!user.isPresent() || channel.isEmpty()) return ResponseEntity.notFound().build();

         Optional<Group> group = getChannelGroup(channel.get());
         if (group.isEmpty()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();
        
        List<Message> messages = messageRepository.getMessagesPaginated(sq.limit() + 1, sq.offset(), sq.time(), sq.id());

        List<MessageDto> elements = new ArrayList<>();
        for (Message m : messages) {
            elements.add(convertMessageToDto(m));
        }

        SearchQueryResultDto<MessageDto> result = new SearchQueryResultDto<>();
        

        if (messages.size() <= sq.limit()) result.setNextPage(false);
        else result.setNextPage(true);

        if (elements.size() > 0) elements.removeFirst();
        
        result.setElements(elements);
    

        return ResponseEntity.ok(result);
        
    }


    public ResponseEntity<List<MessageDto>> getLatestPinnedMessage(Authentication auth, Long channelId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Channel> channel = channelRepository.findById(channelId);
        if (!user.isPresent() || !channel.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = getChannelGroup(channel.get());
        if (!group.isPresent()) return ResponseEntity.notFound().build();
        
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();
        
        // Though list size is 1, this function returns a list to make error
        // handling or NULL cases on the front end much more managable
        Optional<Message> latestPinned = messageRepository.getLatestPinnedMessageByChannel(channelId);
        ArrayList<MessageDto> result = new ArrayList<>();
        if (latestPinned.isPresent()) result.add(convertMessageToDto(latestPinned.get()));

        return ResponseEntity.ok(result);
    }
    
}
