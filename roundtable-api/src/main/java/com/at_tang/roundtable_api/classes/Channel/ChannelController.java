package com.at_tang.roundtable_api.classes.Channel;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.at_tang.roundtable_api.classes.SearchQueryParamsDto;
import com.at_tang.roundtable_api.classes.SearchQueryResultDto;
import com.at_tang.roundtable_api.classes.Channel.dto.CreateChannelDto;
import com.at_tang.roundtable_api.classes.Message.dto.MessageDto;

@RestController
@RequestMapping("/api/private/channel")
@CrossOrigin(origins = "${app.frontend.url}")
public class ChannelController {

    private final ChannelService channelService;

    public ChannelController(ChannelService channelService) {
        this.channelService = channelService;
    }

    @PostMapping("/create")
    public ResponseEntity<Long> createChannel(
        Authentication auth,
        @RequestBody CreateChannelDto createChannelDto
    ) {
        return channelService.createChannel(auth, createChannelDto);
    }

    @GetMapping("/get/detail")
    public ResponseEntity<CreateChannelDto> getChannelDetails(
        Authentication auth,
        @RequestParam Long channelId
    ) {
        return channelService.getChannelDetails(auth, channelId);
    }

    @PutMapping("/edit/metadata")
    public ResponseEntity<Void> editChannelMetadata(
        Authentication auth,
        @RequestBody CreateChannelDto createChannelDto
    ) {
        return channelService.editChannelMetadata(auth, createChannelDto);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteChannel(Authentication auth, @RequestParam Long channelId) {
        return channelService.deleteChannel(auth, channelId);
    }

    @PostMapping("/message/create")
    public ResponseEntity<MessageDto> createMessage(
        Authentication auth,
        @RequestBody MessageDto messageDto
    ) {
        return channelService.createMessage(auth, messageDto);
    }

    @PostMapping("/message/get")
    public ResponseEntity<SearchQueryResultDto<MessageDto>> getMessagesPaginated(
        Authentication auth,
        @ModelAttribute SearchQueryParamsDto searchQueryParams
    ) {
        return channelService.getMessagesPaginated(auth, searchQueryParams);
    }

    @GetMapping("/message/get/pinned/one")
    public ResponseEntity<List<MessageDto>> getLatestPinnedMessageByChannel(
        Authentication auth,
        @RequestParam Long channelId
    ) {
        return channelService.getLatestPinnedMessage(auth, channelId);
    }
}
