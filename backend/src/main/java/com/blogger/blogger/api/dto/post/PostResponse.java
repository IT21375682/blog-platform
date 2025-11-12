package com.blogger.blogger.api.dto.post;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class PostResponse {
    private String id;
    private String slug;
    private String title;
    private String contentHtml;
    private List<String> tags;
    private String status;
    private Instant publishedAt;
    private Instant updatedAt;
    private long views;
    private long commentsCount;
    private String authorId;
}
