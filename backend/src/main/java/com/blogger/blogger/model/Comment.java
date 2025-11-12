package com.blogger.blogger.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document("comments")
public class Comment {
    @Id
    private String id;

    @Indexed
    private String postId;
    @Indexed
    private String authorId;

    private String content; // plain text or sanitized markdown/html
    @Builder.Default
    private Instant createdAt = Instant.now();
}
