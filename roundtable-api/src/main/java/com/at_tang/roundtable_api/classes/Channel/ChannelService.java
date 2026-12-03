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
import com.at_tang.roundtable_api.classes.Channel.dto.ChannelThumbnailDto;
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
    private final FolderRepository folderRepository;

    public ChannelService(
        GroupRepository gr,
        ChannelRepository cr,
        MessageRepository mr,
        UserRepository ur,
        SimpMessagingTemplate smt,
        GroupMembershipRepository gm,
        FolderRepository fr
    ) {
        this.groupRepository = gr;
        this.channelRepository = cr;
        this.messageRepository = mr;
        this.userRepository = ur;
        this.messagingTemplate = smt;
        this.groupMembershipRepository = gm;
        this.folderRepository = fr;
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

    // Channel Functions :========================================================


    public ResponseEntity<Long> createChannel(Authentication auth, CreateChannelDto cc) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Group> group = groupRepository.findById(cc.groupId());
        if (!user.isPresent() || !group.isPresent()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();

        Channel c = new Channel();
        c.setDescription(cc.description());
        c.setGroup(group.get());
        c.setName(cc.name());
        if (cc.folderId() != null) {
            Optional<Folder> folder = folderRepository.findById(cc.folderId());
            if (folder.isEmpty() || folder.get().getGroup() == null
                || !folder.get().getGroup().getId().equals(group.get().getId())) {
                return ResponseEntity.badRequest().build();
            }
            c.setFolder(folder.get());
        }

        Channel channel = channelRepository.save(c);

        return ResponseEntity.ok(channel.getId());
    }

    public ResponseEntity<CreateChannelDto> getChannelDetails(Authentication auth, Long channelId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Channel> channel = channelRepository.findById(channelId);
        if (!user.isPresent() || !channel.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(channel.get().getGroup().getId());
        if (!group.isPresent()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();

        Channel c = channel.get();

        CreateChannelDto cc = new CreateChannelDto(c.getId(), c.getName(), c.getDescription(), "", c.getGroup().getId(), null);
        return ResponseEntity.ok(cc);

    }


    public ResponseEntity<Void> editChannelMetadata(Authentication auth, CreateChannelDto cc) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Group> group = groupRepository.findById(cc.groupId());
        if (!user.isPresent() || !group.isPresent()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();

        Optional<Channel> c = channelRepository.findById(cc.id());
        if (!c.isPresent()) return ResponseEntity.notFound().build();

        c.get().setDescription(cc.description());
        c.get().setName(cc.name());
        c.get().setFolder(null);
        if (cc.folderId() != null) {
            Optional<Folder> folder = folderRepository.findById(cc.folderId());
            if (folder.isEmpty() || folder.get().getGroup() == null
                || !folder.get().getGroup().getId().equals(group.get().getId())) {
                return ResponseEntity.badRequest().build();
            }
            c.get().setFolder(folder.get());
        }

        channelRepository.save(c.get());
        return ResponseEntity.ok().build();
    }


    public ResponseEntity<Void> deleteChannel(Authentication auth, Long channelId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Channel> channel = channelRepository.findById(channelId);
        if (!user.isPresent() || !channel.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(channel.get().getGroup().getId());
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

        Optional<Group> group = groupRepository.findById(channel.get().getGroup().getId());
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
        Optional<Group> group = groupRepository.findById(sq.id());
        if (!user.isPresent() || !group.isPresent()) return ResponseEntity.notFound().build();
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), group.get().getId())) return ResponseEntity.status(401).build();
        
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

    public ResponseEntity<List<MessageDto>> getLatestPinnedMessage(Authentication auth, Long channelId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        Optional<Channel> channel = channelRepository.findById(channelId);
        if (!user.isPresent() || !channel.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(channel.get().getGroup().getId());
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
