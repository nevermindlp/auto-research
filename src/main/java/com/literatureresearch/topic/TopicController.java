package com.literatureresearch.topic;

import com.literatureresearch.topic.dto.KeywordParseRequest;
import com.literatureresearch.topic.dto.KeywordParseResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * F1 主题解析 API
 */
@RestController
@RequestMapping("/api/topic")
public class TopicController {

    private final TopicParseService topicParseService;

    public TopicController(TopicParseService topicParseService) {
        this.topicParseService = topicParseService;
    }

    @PostMapping("/parse")
    public ResponseEntity<KeywordParseResponse> parseKeywords(@Valid @RequestBody KeywordParseRequest request) {
        KeywordParseResponse response = topicParseService.parseKeywords(request.getTopic());
        return ResponseEntity.ok(response);
    }
}
