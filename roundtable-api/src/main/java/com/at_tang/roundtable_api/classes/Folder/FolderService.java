package com.at_tang.roundtable_api.classes.Folder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.at_tang.roundtable_api.classes.SearchQueryParamsDto;
import com.at_tang.roundtable_api.classes.SearchQueryResultDto;
import com.at_tang.roundtable_api.classes.Folder.dto.CreateFolderDto;
import com.at_tang.roundtable_api.classes.Folder.dto.EditFolderMetadataDto;
import com.at_tang.roundtable_api.classes.Folder.dto.FolderDetailDto;
import com.at_tang.roundtable_api.classes.Group.Group;
import com.at_tang.roundtable_api.classes.Group.GroupRepository;
import com.at_tang.roundtable_api.classes.Channel.Channel;
import com.at_tang.roundtable_api.classes.Channel.dto.ChannelThumbnailDto;
import com.at_tang.roundtable_api.classes.Resource.Resource;
import com.at_tang.roundtable_api.classes.Resource.ResourceChunk;
import com.at_tang.roundtable_api.classes.Resource.ResourceChunkRepository;
import com.at_tang.roundtable_api.classes.Resource.ResourceRepository;
import com.at_tang.roundtable_api.classes.Resource.dto.CreateNewResourceDto;
import com.at_tang.roundtable_api.classes.Resource.dto.ResourceDetailDto;
import com.at_tang.roundtable_api.classes.User.User;
import com.at_tang.roundtable_api.classes.User.UserRepository;
import com.at_tang.roundtable_api.classes.relationships.FolderRating.FolderRating;
import com.at_tang.roundtable_api.classes.relationships.FolderRating.FolderRatingId;
import com.at_tang.roundtable_api.classes.relationships.FolderRating.FolderRatingRepository;
import com.at_tang.roundtable_api.classes.relationships.GroupMembership.GroupMembershipRepository;
import com.at_tang.roundtable_api.s3client.PresignUploadRequest;
import com.at_tang.roundtable_api.s3client.PresignUploadResponse;
import com.at_tang.roundtable_api.s3client.S3Service;
import com.at_tang.roundtable_api.s3client.UploadUrlDto;

import jakarta.transaction.Transactional;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

@Service
public class FolderService {
    
    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    private final ResourceChunkRepository resourceChunkRepository;
    private final FolderRepository folderRepository;
    private final FolderRatingRepository folderRatingRepository;
    private final GroupRepository groupRepository;
    private final S3Service s3;
    private final UserRepository userRepository;
    private final GroupMembershipRepository groupMembershipRepository;
    private final ResourceRepository resourceRepository;
    private final EmbeddingModel embeddingModel;

    public FolderService(
        FolderRepository fr,
        FolderRatingRepository frr,
        GroupRepository gr,
        S3Service s3,
        UserRepository ur,
        GroupMembershipRepository gmr,
        ResourceRepository rr,
        ResourceChunkRepository rc,
        EmbeddingModel em
    ) {
        this.folderRepository = fr;
        this.folderRatingRepository = frr;
        this.groupRepository = gr;
        this.s3 = s3;
        this.userRepository = ur;
        this.groupMembershipRepository = gmr;
        this.resourceRepository = rr;
        this.resourceChunkRepository = rc;
        this.embeddingModel = em;
    }

    // Helpers :==============================================================

    public ResponseEntity<Void> checkFolderPermissions(Authentication auth, Long folderId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();        

        Optional<Folder> folder = folderRepository.findById(folderId);
        if (!folder.isPresent()) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), folder.get().getGroup().getId());
        if (!userInGroup) return ResponseEntity.badRequest().build();

        return ResponseEntity.ok().build();
    }


    public ResourceDetailDto convertResourceToDetailDto(Resource r) {
        ResourceDetailDto resource = new ResourceDetailDto();
        resource.setId(r.getId());
        resource.setFolderId(r.getFolder().getId());
        resource.setGroupId(r.getFolder().getGroup().getId());
        resource.setLink(s3.createDownloadUrl(r.getLink()));
        resource.setName(r.getName());
        resource.setPosition(r.getPosition());
        resource.setType(r.getType());
        return resource;
    }


    public FolderDetailDto convertFolderToDetailDto(Folder f) {
        FolderDetailDto fd = new FolderDetailDto();
        fd.setId(f.getId());
        fd.setName(f.getName());
        fd.setDescription(f.getDescription());
        fd.setTotalScore(f.getTotalScore());
        fd.setTotalUsersScored(f.getTotalUsersScored());
        fd.setViews(f.getViews());
        fd.setDateCreated(f.getDateCreated().toString());
        fd.setDateLastUpdated(f.getDateLastUpdated().toString());

        List<ChannelThumbnailDto> channels = new ArrayList<>();
        if (f.getChannel() != null) {
            Channel channel = f.getChannel();
            channels.add(new ChannelThumbnailDto(
                    channel.getId(),
                    channel.getName(),
                    channel.getDescription()
            ));
        }
        fd.setChannels(channels);

        List<ResourceDetailDto> resources = new ArrayList<>();
        for (Resource resource : f.getResources()) {
            resources.add(convertResourceToDetailDto(resource));
        }
        fd.setResources(resources);
        fd.setGroupId(f.getGroup() == null ? null : f.getGroup().getId());

        return fd;
    }


    // Folder :=================================================================

    @Transactional 
    public ResponseEntity<Long> createFolder(Authentication auth, CreateFolderDto cfd) {

        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(cfd.groupId());
        if (!group.isPresent()) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), cfd.groupId());
        if (!userInGroup) return ResponseEntity.badRequest().build();

        Folder newFolder = new Folder();

        newFolder.setName(cfd.name());
        newFolder.setDescription(cfd.description());
        newFolder.setGroup(group.get());

        // Every folder gets its own comments channel for viewers to 
        // contribute suggestions, criticisms, and compliments
        Channel commentsChannel = new Channel();
        commentsChannel.setName("Comments");
        commentsChannel.setDescription("Comments for " + newFolder.getName());
        commentsChannel.setFolder(newFolder);
        newFolder.setChannel(commentsChannel);

        Folder folder = folderRepository.save(newFolder);
        return ResponseEntity.ok(folder.getId());
    }


    @Transactional 
    public ResponseEntity<Void> editFolderMetadata(Authentication auth, EditFolderMetadataDto efm) {
        ResponseEntity<Void> valid = this.checkFolderPermissions(auth, efm.folderId());
        if (valid.getStatusCode().isError()) return valid;

        Optional<Folder> folder = folderRepository.findById(efm.folderId());
        folder.get().setName(efm.name());
        folder.get().setDescription(efm.description());
        folderRepository.save(folder.get());
        return ResponseEntity.ok().build();

    }


    public ResponseEntity<SearchQueryResultDto<FolderDetailDto>> getGroupFoldersPaginated(Authentication auth, SearchQueryParamsDto sq, Long groupId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Group> group = groupRepository.findById(groupId);
        if (!group.isPresent()) return ResponseEntity.notFound().build();

        List<Folder> folders = folderRepository.findFoldersByGroup(groupId, sq.limit() + 1, sq.offset());
        List<FolderDetailDto> elements = new ArrayList<>();
        for (Folder f : folders) {
            elements.add(convertFolderToDetailDto(f));
        }
        
        SearchQueryResultDto<FolderDetailDto> sqr = new SearchQueryResultDto<FolderDetailDto>();
        
        // I purposely request more than one element than the limit
        // to test how many elements are left after this query
        // If I get <= limit, then there are no more elements left
        if (elements.size() <= sq.limit()) sqr.setNextPage(false);
        else sqr.setNextPage(true);

        if (elements.size() > sq.limit()) {
            elements.removeLast();
        }

        sqr.setElements(elements);

        return ResponseEntity.ok(sqr);
    }


    public ResponseEntity<FolderDetailDto> getFolderDetail(Authentication auth, Long folderId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(folderId);
        if (!folder.isPresent()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(convertFolderToDetailDto(folder.get())); 
    }


    @Transactional
    public ResponseEntity<Void> deleteFolderFromGroup(Authentication auth, Long folderId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(folderId);
        if (folder.isEmpty()) return ResponseEntity.notFound().build();

        Group group = folder.get().getGroup();
        if (group == null) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(
            user.get().getId(),
            group.getId()
        );
        if (!userInGroup) return ResponseEntity.badRequest().build();

        folderRatingRepository.deleteAllByFolder_Id(folderId);
        folderRepository.delete(folder.get());
        return ResponseEntity.ok().build();
    }


     // Resources :===========================================


    @Transactional 
    public ResponseEntity<PresignUploadResponse> createExternalResource(Authentication auth, CreateNewResourceDto cnr) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(cnr.getFolderId());
        if (!folder.isPresent()) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), folder.get().getGroup().getId());
        if (!userInGroup) return ResponseEntity.badRequest().build();
        

        if (cnr.getFileSize() > 25) return ResponseEntity.badRequest().build();

        UploadUrlDto uud = s3.createUploadUrl("", cnr.getType());

        Resource r = new Resource();
        r.setPosition(resourceRepository.findMaximumPosition(folder.get().getId()) + 1);
        r.setFolder(folder.get());
        r.setName(cnr.getName());
        r.setLink(uud.getFileName());
        r.setType(cnr.getType());
        resourceRepository.save(r);

        PresignUploadResponse pur = new PresignUploadResponse();
        pur.setLink(uud.getUploadUrl());
        pur.setKey(r.getLink());
        return ResponseEntity.ok(pur);
    }

    @Transactional 
    public ResponseEntity<Long> createRichTextResource(Authentication auth, CreateNewResourceDto cnr) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(cnr.getFolderId());
        if (!folder.isPresent()) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), folder.get().getGroup().getId());
        if (!userInGroup) return ResponseEntity.badRequest().build();

        Resource r = new Resource();
        r.setPosition(resourceRepository.findMaximumPosition(folder.get().getId()) + 1);
        r.setFolder(folder.get());
        r.setName(cnr.getName());
        r.setLink(cnr.getRtfContent());
        r.setType(cnr.getContentType());

        Resource resource = resourceRepository.save(r);
        return ResponseEntity.ok(resource.getId());        
    }


    @Transactional 
    public ResponseEntity<?> editRichTextResource(Authentication auth, CreateNewResourceDto cnr) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(cnr.getFolderId());
        if (!folder.isPresent()) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), folder.get().getGroup().getId());
        if (!userInGroup) return ResponseEntity.badRequest().build();

        Optional<Resource> resource = resourceRepository.findById(cnr.getId());
        resource.get().setLink(cnr.getRtfContent());


        return ResponseEntity.ok().build();
    }


    @Transactional
    public ResponseEntity<Void> removeResourceFromFolder(Authentication auth, Long resourceId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Resource> resource = resourceRepository.findById(resourceId);
        if (resource.isEmpty()) return ResponseEntity.notFound().build();

        Folder folder = resource.get().getFolder();
        if (folder == null || folder.getGroup() == null) {
            return ResponseEntity.notFound().build();
        }

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(
            user.get().getId(),
            folder.getGroup().getId()
        );
        if (!userInGroup) return ResponseEntity.badRequest().build();

        resourceRepository.delete(resource.get());
        return ResponseEntity.ok().build();
    }


    public ResponseEntity<ResourceDetailDto> getResourceDetail(Authentication auth, Long resourceId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (!user.isPresent()) return ResponseEntity.notFound().build(); 
        
        Optional<Resource> resource = resourceRepository.findById(resourceId);
        if (!resource.isPresent()) return ResponseEntity.notFound().build();

        if (!groupMembershipRepository.existsByUserIdAndGroupId(user.get().getId(), resource.get().getFolder().getGroup().getId())) {
            return ResponseEntity.badRequest().build();
        } 
        return ResponseEntity.ok(this.convertResourceToDetailDto(resource.get()));
    }

    // Resource Chunk :================================================================

    public ResponseEntity<List<String>> findRelevantResourceChunks(
        Authentication auth,
        Long resourceId,
        String query
    ) {
        // Obligatory Checks
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Resource> resource = resourceRepository.findById(resourceId);
        if (resource.isEmpty()) return ResponseEntity.notFound().build();

        Folder folder = resource.get().getFolder();
        if (folder == null || folder.getGroup() == null) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(
            user.get().getId(),
            folder.getGroup().getId()
        );
        if (!userInGroup) return ResponseEntity.badRequest().build();

        // Actual Code

        String queryEmbedding = Arrays.toString(embeddingModel.embed(query));
        List<String> relevantChunks = resourceChunkRepository
            .findNearestByResourceId(resourceId, queryEmbedding, 10) // Find chunks
            .stream()
            .map(ResourceChunk::getContent)
            .toList();

        return ResponseEntity.ok(relevantChunks);
    }

    public ResponseEntity<List<String>> findRelevantResourceChunksByFolder(
        Authentication auth,
        Long folderId,
        String query
    ) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(folderId);
        if (!folder.isPresent()) return ResponseEntity.notFound().build(); 
        
        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(
            user.get().getId(),
            folder.get().getGroup().getId()
        );
        if (!userInGroup) return ResponseEntity.badRequest().build(); 

        if (folder.get().getResources().size() == 0) {
            return ResponseEntity.badRequest().build();
        }

        String queryEmbedding = Arrays.toString(embeddingModel.embed(query));
        List<String> relevantChunks = resourceChunkRepository
            .findNearestInResourceFolder(folderId, queryEmbedding, 12) // Find chunks
            .stream()
            .map(ResourceChunk::getContent)
            .toList();

        return ResponseEntity.ok(relevantChunks);

    }



   

    @Transactional
    public ResponseEntity<Void> createResourceChunksUsingKey(Authentication auth, String key) {
        /*
        Main function. Called back when frontend completes the upload process in S3
        Converts PDF to chunks for AI usage
         */
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Resource> resource = resourceRepository.findByLink(key);
        if (resource.isEmpty()) return ResponseEntity.notFound().build();

        Folder folder = resource.get().getFolder();
        if (folder == null || folder.getGroup() == null) return ResponseEntity.notFound().build();

        boolean userInGroup = groupMembershipRepository.existsByUserIdAndGroupId(
            user.get().getId(),
            folder.getGroup().getId()
        );
        if (!userInGroup) return ResponseEntity.badRequest().build();

        createResourceChunksUsingKey(key);
        return ResponseEntity.ok().build();
    }

    @Transactional
    public List<ResourceChunk> createResourceChunksUsingKey(String key) throws IOException {
        /*
        Helper function
        Creates chunks for each PDF resource, mainly for AI access
         */
        Resource resource = resourceRepository.findByLink(key)
                .orElseThrow(() -> new IllegalArgumentException("Resource not found for key: " + key));

        if (resourceChunkRepository.existsByResourceId(resource.getId())) {
            return List.of();
        }

        // Download PDF bytes from S3
        byte[] pdfBytes = s3.getObjectAsBytes(GetObjectRequest.builder().bucket(bucketName).key(key).build());

        PagePdfDocumentReader reader = new PagePdfDocumentReader(new ByteArrayResource(pdfBytes));
        List<Document> pages = reader.get();
        
        TokenTextSplitter tts = TokenTextSplitter.builder().withChunkSize(800).build();
        List<Document> splitDocs = tts.apply(pages);



        // Build and save ResourceChunk entities
        List<ResourceChunk> chunks = splitDocs.stream()
                .map(doc -> {
                    String text = doc.getText();
                    ResourceChunk chunk = new ResourceChunk();
                    chunk.setResource(resource);
                    chunk.setContent(text);
                    chunk.setEmbedding(embeddingModel.embed(text));
                    return chunk;
                })
                .toList();


        // Images
        try (PDDocument pdfDoc = Loader.loadPDF(pdfBytes)) {
            for (int i = 0; i < pdfDoc.getNumberOfPages(); i++) {
                int pageNumber = i + 1;
                PDResources resources = pdfDoc.getPage(i).getResources();
                if (resources == null) continue;

                for (COSName name : resources.getXObjectNames()) {
                    PDXObject xObject = resources.getXObject(name);
                    if (xObject instanceof PDImageXObject imageXObject) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        ImageIO.write(imageXObject.getImage(), "png", baos);
                        String base64Png = Base64.getEncoder().encodeToString(baos.toByteArray());

                        float[] imageEmbedding = embedImageWithOllama("embeddinggemma-2:440m", base64Png);

                        ResourceChunk imgChunk = new ResourceChunk();
                        imgChunk.setResource(resource);
                        imgChunk.setContent("[Image - Page " + pageNumber + "]");
                        imgChunk.setEmbedding(imageEmbedding);
                        chunks.add(imgChunk);
                    }
                }
            }
        }

        return resourceChunkRepository.saveAll(chunks);
    }

    private float[] embedImageWithOllama(String model, String base64Image) {
        Map<String, Object> payload = Map.of(
                "model", model,
                "input", List.of(base64Image)
        );

        OllamaEmbedResponse response = ollamaRestClient.post()
                .uri("/api/embed")
                .body(payload)
                .retrieve()
                .body(OllamaEmbedResponse.class);

        if (response == null || response.embeddings() == null || response.embeddings().isEmpty()) {
            throw new IllegalStateException("No embedding returned from Ollama for image");
        }
        return response.embeddings().getFirst();
    }

    public record OllamaEmbedResponse(List<float[]> embeddings) {}



    // Ratings :===========================================

    @Transactional 
    public ResponseEntity<Void> createFolderRating(Authentication auth, Long folderId, Double rating) {
        if (rating > 5.0 || rating < 0.0) return ResponseEntity.badRequest().build();

        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(folderId);
        if (folder.isEmpty()) return ResponseEntity.notFound().build();

        FolderRatingId ratingId = new FolderRatingId(user.get().getId(), folder.get().getId());
        if (folderRatingRepository.existsById(ratingId)) {
            return ResponseEntity.badRequest().build();
        }

        FolderRating folderRating = new FolderRating();
        folderRating.setId(ratingId);
        folderRating.setUser(user.get());
        folderRating.setFolder(folder.get());
        folderRating.setRating(rating);
        folderRatingRepository.save(folderRating);

        folder.get().setTotalScore(folder.get().getTotalScore() + rating);
        folder.get().setTotalUsersScored(folder.get().getTotalUsersScored() + 1);
        folderRepository.save(folder.get());

        return ResponseEntity.ok().build();
    }


    @Transactional 
    public ResponseEntity<Void> editFolderRating(Authentication auth, Long folderId, Double rating) {
        if (rating > 5.0 || rating < 0.0) return ResponseEntity.badRequest().build();

        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(folderId);
        if (folder.isEmpty()) return ResponseEntity.notFound().build();

        FolderRatingId ratingId = new FolderRatingId(user.get().getId(), folder.get().getId());
        Optional<FolderRating> folderRating = folderRatingRepository.findById(ratingId);
        if (folderRating.isEmpty()) return ResponseEntity.notFound().build();

        folder.get().setTotalScore(folder.get().getTotalScore() - folderRating.get().getRating() + rating);
        folderRepository.save(folder.get());

        folderRating.get().setRating(rating);
        folderRatingRepository.save(folderRating.get());

        return ResponseEntity.ok().build();
    }


    @Transactional 
    public ResponseEntity<Void> removeFolderRating(Authentication auth, Long folderId) {
        Optional<User> user = userRepository.findByEmail(auth.getName());
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        Optional<Folder> folder = folderRepository.findById(folderId);
        if (folder.isEmpty()) return ResponseEntity.notFound().build();

        FolderRatingId ratingId = new FolderRatingId(user.get().getId(), folder.get().getId());
        Optional<FolderRating> folderRating = folderRatingRepository.findById(ratingId);
        if (folderRating.isEmpty()) return ResponseEntity.notFound().build();

        folder.get().setTotalScore(folder.get().getTotalScore() - folderRating.get().getRating());
        folder.get().setTotalUsersScored(folder.get().getTotalUsersScored() - 1);
        folderRepository.save(folder.get());

        folderRatingRepository.delete(folderRating.get());
        return ResponseEntity.ok().build();
    }

}
