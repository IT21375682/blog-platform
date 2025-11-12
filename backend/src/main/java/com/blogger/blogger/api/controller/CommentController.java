package com.blogger.blogger.api.controller;

import com.blogger.blogger.api.dto.comment.CommentCreateRequest;
import com.blogger.blogger.api.dto.comment.CommentResponse;
import com.blogger.blogger.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService comments;

    @GetMapping("/post/{postId}")
    public Page<CommentResponse> list(@PathVariable String postId, Pageable pageable) {
        return comments.listByPost(postId, pageable);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public CommentResponse create(@RequestAttribute(name = "userId", required = false) String userId,
            @Valid @RequestBody CommentCreateRequest r) {
        if (userId == null)
            userId = (String) org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
        return comments.create(userId, r);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        comments.delete(id);
    }
}
