package com.blogger.blogger.api.dto.comment;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class CommentResponse {
    private String id;
    private String postId;
    private String authorId;
    private String content;
    private Instant createdAt;
}
