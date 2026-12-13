package com.at_tang.roundtable_api.classes.Group;

import com.at_tang.roundtable_api.classes.Folder.FolderService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.at_tang.roundtable_api.classes.SearchQueryParamsDto;
import com.at_tang.roundtable_api.classes.SearchQueryResultDto;
import com.at_tang.roundtable_api.classes.Channel.Channel;
import com.at_tang.roundtable_api.classes.Channel.dto.ChannelThumbnailDto;
import com.at_tang.roundtable_api.classes.Folder.Folder;
import com.at_tang.roundtable_api.classes.Folder.FolderRepository;
import com.at_tang.roundtable_api.classes.Folder.dto.FolderDetailDto;
import com.at_tang.roundtable_api.classes.Group.dto.CreateGroupDto;
import com.at_tang.roundtable_api.classes.Group.dto.EditGroupDescriptionDto;
import com.at_tang.roundtable_api.classes.Group.dto.GroupDetailDto;
import com.at_tang.roundtable_api.classes.Group.dto.GroupThumbnailDto;
import com.at_tang.roundtable_api.classes.User.User;
import com.at_tang.roundtable_api.classes.User.UserRepository;
import com.at_tang.roundtable_api.classes.relationships.GroupMembership.GroupMembership;
import com.at_tang.roundtable_api.classes.relationships.GroupMembership.GroupMembershipRepository;
import com.at_tang.roundtable_api.classes.relationships.GroupMembership.GroupUserId;
import com.at_tang.roundtable_api.s3client.S3Service;
import com.at_tang.roundtable_api.s3client.UploadUrlDto;

import jakarta.transaction.Transactional;

@Service 
public class GroupService {

    private final FolderService folderService;
    private final GroupRepository groupRepository;
    private final GroupMembershipRepository groupMembershipRepository;
    private final UserRepository userRepository;
    private final FolderRepository folderRepository;
    private final S3Service s3;

    public GroupService(
        GroupRepository gr,
        GroupMembershipRepository gmr,
        UserRepository ur,
        FolderRepository fr,
        S3Service s3, 
        FolderService folderService
    ) {
        this.groupRepository = gr;
        this.groupMembershipRepository = gmr;
        this.folderRepository = fr;
        this.userRepository = ur;
        this.s3 = s3;
        this.folderService = folderService;
    }


    @Transactional 
    public ResponseEntity<Void> addUserToGroup(Authentication auth, Long groupId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(groupId);
        if (!group.isPresent()) return ResponseEntity.notFound().build();

        boolean alreadyJoined = groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), groupId);
        if (!alreadyJoined) {
            GroupMembership gm = new GroupMembership();
            gm.setGroup(group.get());
            gm.setUser(user.get());
            groupMembershipRepository.save(gm);
            
            group.get().setMemberCount(group.get().getMemberCount() + 1);
            groupRepository.save(group.get());

            return ResponseEntity.ok().build();
        }
        
        return ResponseEntity.badRequest().build();
    }


    @Transactional 
    public ResponseEntity<Void> removeUserFromGroupSelf(Authentication auth, Long groupId) {
        /*
        A method that allows a user to voluntarily leave a group
         */
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build(); 

        Optional<Group> group = groupRepository.findById(groupId);
        if (!group.isPresent()) return ResponseEntity.notFound().build(); 

        groupMembershipRepository.deleteById(new GroupUserId(user.get().getId(), groupId));
        group.get().setMemberCount(group.get().getMemberCount() - 1);

        return ResponseEntity.ok().build();
    }

    @Transactional 
    public ResponseEntity<Long> createGroup(Authentication auth, CreateGroupDto cgd) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.badRequest().build(); 

        Group group = new Group();

        String cleanName = cgd.getName().trim();
        group.setName(cleanName);
        group.setDescription(cgd.getDescription());
        Group groupInDB = groupRepository.save(group);

        this.addUserToGroup(auth, groupInDB.getId());

        return ResponseEntity.ok(groupInDB.getId());
    }

    @Transactional 
    public ResponseEntity<String> updateGroupProfilePicture(Authentication auth, Long groupId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(groupId);
        if (!group.isPresent()) return ResponseEntity.notFound().build();  
        
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), groupId)) {
            return ResponseEntity.notFound().build();
        }
        
        UploadUrlDto u = s3.createUploadUrl("", "image/webp");

        group.get().setProfilePicture(u.getFileName());
        groupRepository.save(group.get());

        return ResponseEntity.ok(u.getUploadUrl());
    }

    @Transactional 
    public ResponseEntity<Void> swapFolderPositions(Authentication auth, Long folderId1, Long folderId2) {
        /*
        Swaps the position of two folders in a group

        Pre-condition: folder1, folder2 are folders in the same group
         */
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Folder> folder1 = folderRepository.findById(folderId1);
        if (!folder1.isPresent()) return ResponseEntity.notFound().build();

        Optional<Folder> folder2 = folderRepository.findById(folderId2);
        if (!folder2.isPresent()) return ResponseEntity.notFound().build();

        if (folder1.get().getGroup() != folder2.get().getGroup()) return ResponseEntity.badRequest().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), folder1.get().getGroup().getId());
        if (!userInGroup) return ResponseEntity.badRequest().build();

        // Logic :==============================

        int folder1Position = folder1.get().getPosition();

        folder1.get().setPosition(folder2.get().getPosition());
        folder2.get().setPosition(folder1Position);

        folderRepository.save(folder1.get());
        folderRepository.save(folder2.get());
        
        return ResponseEntity.ok().build();
    }

    
    @Transactional 
    public ResponseEntity<Void> updateGroupDescription(Authentication auth, EditGroupDescriptionDto egd, Long groupId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(groupId);
        if (!group.isPresent()) return ResponseEntity.notFound().build();  
        
        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), groupId)) {
            return ResponseEntity.notFound().build();
        }
        
        group.get().setDescription(egd.getDescription());
        groupRepository.save(group.get());
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<List<GroupThumbnailDto>> getUserGroups(Authentication auth) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();   

        List<Group> groups = groupRepository.getAllGroupsByUser(user.get().getId());
        List<GroupThumbnailDto> result = new ArrayList<>();

        for (Group g : groups) {
            result.add(convertGroupToThumbnail(g, true));
        }
        
        return ResponseEntity.ok(result);
    }

    @Transactional
    public ResponseEntity<SearchQueryResultDto<GroupThumbnailDto>> getGroupsPaginated(
        Authentication auth,
        SearchQueryParamsDto searchQuery
    ) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();
        if (searchQuery.limit() <= 0 || searchQuery.limit() > 100 || searchQuery.offset() < 0) {
            return ResponseEntity.badRequest().build();
        }

        System.out.println("Time is " + searchQuery.time());

        List<Group> groups = groupRepository.getGroupsPaginated(
            searchQuery.time(),
            searchQuery.query(),
            searchQuery.limit() + 1,
            searchQuery.offset()
        );
        boolean nextPage = groups.size() > searchQuery.limit();
        if (nextPage) groups.removeLast();

        List<GroupThumbnailDto> elements = new ArrayList<>();
        for (Group group : groups) {
            boolean userJoined = groupMembershipRepository.existsByUserIdAndGroupId(
                user.get().getId(),
                group.getId()
            );
            elements.add(convertGroupToThumbnail(group, userJoined));
        }

        SearchQueryResultDto<GroupThumbnailDto> result = new SearchQueryResultDto<>();
        result.setNextPage(nextPage);
        result.setTotalEntries(Math.toIntExact(
            groupRepository.countGroupsMatching(searchQuery.time(), searchQuery.query())
        ));
        result.setElements(elements);
        return ResponseEntity.ok(result);
    }


    public ResponseEntity<GroupDetailDto> getGroupDetails(Authentication auth, Long groupId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.badRequest().build();

        Optional<Group> group = groupRepository.findById(groupId);
        if (!group.isPresent()) return ResponseEntity.notFound().build();

        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), groupId)) {
            System.out.println("Could not find group membership");
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(this.convertGroupToDetail(group.get()));
    }

    // Helpers :========================================

    public GroupThumbnailDto convertGroupToThumbnail(Group g, boolean userJoined) {
        GroupThumbnailDto t = new GroupThumbnailDto();

        t.setId(g.getId());
        t.setName(g.getName());
        t.setDescription(g.getDescription());
        t.setMemberCount(g.getMemberCount());
        if (g.getProfilePicture().charAt(0) == '/') t.setProfilePicture(g.getProfilePicture());
        else t.setProfilePicture(s3.createDownloadUrl(g.getProfilePicture()));
        
        if (g.getBanner().charAt(0) == '/') t.setBanner(g.getBanner());
        else t.setBanner(s3.createDownloadUrl(g.getBanner()));
        
        t.setUserJoined(userJoined);

        return t;
    }

    public GroupDetailDto convertGroupToDetail(Group g) {
        ArrayList<ChannelThumbnailDto> channels = new ArrayList<>();
        if (g.getChannels() != null) {
            for (Channel c : g.getChannels()) {
                ChannelThumbnailDto th = new ChannelThumbnailDto(c.getId(), c.getName(), c.getDescription());
                channels.add(th);
            }
        }

        List<Folder> folders = folderRepository.findAllFoldersByGroup(g.getId());
        ArrayList<FolderDetailDto> allFolders = new ArrayList<>();
        for (Folder f : folders) {
            allFolders.add(folderService.convertFolderToDetailDto(f));
        }

        String profilePicture = g.getProfilePicture();
        if (profilePicture != null && !profilePicture.startsWith("/")) {
            profilePicture = s3.createDownloadUrl(profilePicture);
        }

        String banner = g.getBanner();
        if (banner != null && !banner.startsWith("/")) {
            banner = s3.createDownloadUrl(banner);
        }

        GroupDetailDto t = new GroupDetailDto(
            g.getId(), g.getName(), g.getDescription(),
            profilePicture, banner, g.getMemberCount(),
            channels, allFolders, g.getDateCreated(), 
            g.getDateLastUpdated());
        return t;
    }

    
}
