package com.blogger.blogger.repo;

import com.blogger.blogger.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PostRepo extends MongoRepository<Post, String> {
    Optional<Post> findBySlugAndStatus(String slug, String status);

    Page<Post> findByStatusOrderByPublishedAtDesc(String status, Pageable pageable);
}
