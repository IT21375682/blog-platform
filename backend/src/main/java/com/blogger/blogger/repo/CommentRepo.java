package com.blogger.blogger.repo;

import com.blogger.blogger.model.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CommentRepo extends MongoRepository<Comment, String> {
    Page<Comment> findByPostIdOrderByCreatedAtAsc(String postId, Pageable pageable);
}
