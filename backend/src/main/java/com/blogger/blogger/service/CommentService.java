package com.blogger.blogger.service;

import com.blogger.blogger.api.dto.comment.CommentCreateRequest;
import com.blogger.blogger.api.dto.comment.CommentResponse;
import com.blogger.blogger.model.Comment;
import com.blogger.blogger.model.Post;
import com.blogger.blogger.repo.CommentRepo;
import com.blogger.blogger.repo.PostRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepo comments;
    private final PostRepo posts;
    private final SimpMessagingTemplate broker;


    public Page<CommentResponse> listByPost(String postId, Pageable pageable) {
        return comments.findByPostIdOrderByCreatedAtAsc(postId, pageable)
                .map(this::toResp);
    }

    public CommentResponse create(String authorId, CommentCreateRequest r) {
        Post post = posts.findById(r.getPostId()).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        if (!"PUBLISHED".equals(post.getStatus()))
            throw new IllegalArgumentException("Cannot comment on unpublished post");

        var c = Comment.builder()
                .postId(r.getPostId())
                .authorId(authorId)
                .content(r.getContent())
                .build();
        comments.save(c);

        post.setCommentsCount(post.getCommentsCount() + 1);
        posts.save(post);

        CommentResponse resp = toResp(c);
        // 🔊 broadcast to subscribers of that post
        // private final SimpMessagingTemplate broker;
        broker.convertAndSend("/topic/posts/" + r.getPostId() + "/comments", resp);

        return toResp(c);
    }

    public void delete(String commentId) {
        comments.deleteById(commentId);
    }

    private CommentResponse toResp(Comment c) {
        return CommentResponse.builder()
                .id(c.getId())
                .postId(c.getPostId())
                .authorId(c.getAuthorId())
                .content(c.getContent())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
