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
@Document("users")
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String passwordHash;
    private String name;
    @Builder.Default
    private List<String> roles = List.of("ROLE_USER");
    @Builder.Default
    private String status = "ACTIVE";
    @Builder.Default
    private Instant createdAt = Instant.now();
}
