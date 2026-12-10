package com.at_tang.roundtable_api.classes.Folder;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.classes.SearchQueryParamsDto;
import com.at_tang.roundtable_api.classes.SearchQueryResultDto;
import com.at_tang.roundtable_api.classes.Folder.dto.CreateFolderDto;
import com.at_tang.roundtable_api.classes.Folder.dto.EditFolderMetadataDto;
import com.at_tang.roundtable_api.classes.Folder.dto.FolderDetailDto;
import com.at_tang.roundtable_api.classes.Resource.dto.CreateNewResourceDto;
import com.at_tang.roundtable_api.classes.Resource.dto.ResourceDetailDto;
import com.at_tang.roundtable_api.s3client.PresignUploadResponse;

@RestController
@RequestMapping("/api/private/folder")
@CrossOrigin(origins = "${app.frontend.url}")
public class FolderController {

    private final FolderService folderService;

    public FolderController(FolderService folderService) {
        this.folderService = folderService;
    }

    @PostMapping("/create")
    public ResponseEntity<Long> createFolder(Authentication auth, @RequestBody CreateFolderDto cfd) {
        return folderService.createFolder(auth, cfd);
    }

    @PutMapping("/edit/metadata")
    public ResponseEntity<Void> editFolderMetadata(Authentication auth, @RequestBody EditFolderMetadataDto efm) {
        return folderService.editFolderMetadata(auth, efm);
    }

    @GetMapping("/get/group")
    public ResponseEntity<SearchQueryResultDto<FolderDetailDto>> getGroupFoldersPaginated(
        Authentication auth,
        @ModelAttribute SearchQueryParamsDto sq,
        @RequestParam Long groupId
    ) {
        return folderService.getGroupFoldersPaginated(auth, sq, groupId);
    }

    @GetMapping("/get/detail")
    public ResponseEntity<FolderDetailDto> getFolderDetail(Authentication auth, @RequestParam Long folderId) {
        return folderService.getFolderDetail(auth, folderId);
    }

    @DeleteMapping("/delete/group")
    public ResponseEntity<Void> deleteFolderFromGroup(Authentication auth, @RequestParam Long folderId) {
        return folderService.deleteFolderFromGroup(auth, folderId);
    }

    @PostMapping("/resource/create/external")
    public ResponseEntity<PresignUploadResponse> createExternalResource(
        Authentication auth,
        @RequestBody CreateNewResourceDto cnr
    ) {
        return folderService.createExternalResource(auth, cnr);
    }

    @PostMapping("/resource/chunks")
    public ResponseEntity<Void> createResourceChunksUsingKey(
        Authentication auth,
        @RequestParam String key
    ) {
        return folderService.createResourceChunksUsingKey(auth, key);
    }

    @PostMapping("/resource/create/richtext")
    public ResponseEntity<Long> createRichTextResource(
        Authentication auth,
        @RequestBody CreateNewResourceDto cnr
    ) {
        return folderService.createRichTextResource(auth, cnr);
    }

    @PutMapping("/resource/edit/richtext")
    public ResponseEntity<?> editRichTextResource(
        Authentication auth,
        @RequestBody CreateNewResourceDto cnr
    ) {
        return folderService.editRichTextResource(auth, cnr);
    }

    @DeleteMapping("/resource/delete/folder")
    public ResponseEntity<Void> removeResourceFromFolder(
        Authentication auth,
        @RequestParam Long resourceId
    ) {
        return folderService.removeResourceFromFolder(auth, resourceId);
    }

    @GetMapping("/resource/get/detail")
    public ResponseEntity<ResourceDetailDto> getResourceDetail(
        Authentication auth,
        @RequestParam Long resourceId
    ) {
        return folderService.getResourceDetail(auth, resourceId);
    }

    @PostMapping("/rating/create")
    public ResponseEntity<Void> createFolderRating(
        Authentication auth,
        @RequestParam Long folderId,
        @RequestParam Double rating
    ) {
        return folderService.createFolderRating(auth, folderId, rating);
    }

    @PutMapping("/rating/edit")
    public ResponseEntity<Void> editFolderRating(
        Authentication auth,
        @RequestParam Long folderId,
        @RequestParam Double rating
    ) {
        return folderService.editFolderRating(auth, folderId, rating);
    }

    @DeleteMapping("/rating/delete")
    public ResponseEntity<Void> removeFolderRating(Authentication auth, @RequestParam Long folderId) {
        return folderService.removeFolderRating(auth, folderId);
    }
}
