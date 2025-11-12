package com.blogger.blogger.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document("posts")
public class Post {
    @Id
    private String id;

    @Indexed
    private String authorId;
    @Indexed(unique = true)
    private String slug;

    private String title;
    private String contentHtml;

    @Builder.Default
    private List<String> tags = List.of();
    @Builder.Default
    private String status = "DRAFT"; // DRAFT/PUBLISHED
    private Instant publishedAt;
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @Builder.Default
    private long views = 0;
    @Builder.Default
    private long commentsCount = 0;
}
