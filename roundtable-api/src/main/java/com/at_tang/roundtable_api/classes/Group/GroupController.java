package com.at_tang.roundtable_api.classes.Group;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.classes.SearchQueryParamsDto;
import com.at_tang.roundtable_api.classes.SearchQueryResultDto;
import com.at_tang.roundtable_api.classes.Group.dto.CreateGroupDto;
import com.at_tang.roundtable_api.classes.Group.dto.EditGroupDescriptionDto;
import com.at_tang.roundtable_api.classes.Group.dto.GroupDetailDto;
import com.at_tang.roundtable_api.classes.Group.dto.GroupThumbnailDto;

@RestController
@RequestMapping("/api/private/group")
@CrossOrigin(origins = "${app.frontend.url}")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping("/add")
    public ResponseEntity<Void> addUserToGroup(Authentication auth, @RequestParam Long groupId) {
        return groupService.addUserToGroup(auth, groupId);
    }

    @DeleteMapping("/remove")
    public ResponseEntity<Void> removeUserFromGroupSelf(Authentication auth, @RequestParam Long groupId) {
        return groupService.removeUserFromGroupSelf(auth, groupId);
    }

    @PostMapping("/create")
    public ResponseEntity<Long> createGroup(Authentication auth, @RequestBody CreateGroupDto cgd) {
        return groupService.createGroup(auth, cgd);
    }

    @PutMapping("/update/profile-picture")
    public ResponseEntity<String> updateGroupProfilePicture(Authentication auth, @RequestParam Long groupId) {
        return groupService.updateGroupProfilePicture(auth, groupId);
    }

    @PutMapping("/update/description")
    public ResponseEntity<Void> updateGroupDescription(Authentication auth, @RequestBody EditGroupDescriptionDto egd, @RequestParam Long groupId) {
        return groupService.updateGroupDescription(auth, egd, groupId);
    }

    @GetMapping("/get/user")
    public ResponseEntity<List<GroupThumbnailDto>> getUserGroups(Authentication auth) {
        return groupService.getUserGroups(auth);
    }

    @GetMapping("/get/paginated")
    public ResponseEntity<SearchQueryResultDto<GroupThumbnailDto>> getGroupsPaginated(
        Authentication auth,
        @ModelAttribute SearchQueryParamsDto searchQueryParams
    ) {
        return groupService.getGroupsPaginated(auth, searchQueryParams);
    }

    @GetMapping("/get/detail")
    public ResponseEntity<GroupDetailDto> getGroupDetails(Authentication auth, @RequestParam Long groupId) {
        return groupService.getGroupDetails(auth, groupId);
    }

}
