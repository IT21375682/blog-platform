package com.blogger.blogger.api.controller;

import com.blogger.blogger.api.dto.post.PostCreateRequest;
import com.blogger.blogger.api.dto.post.PostResponse;
import com.blogger.blogger.api.dto.post.PostUpdateRequest;
import com.blogger.blogger.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService posts;

    @GetMapping
    public Page<PostResponse> list(Pageable pageable) {
        return posts.listPublic(pageable);
    }

    @GetMapping("/{slug}")
    public PostResponse get(@PathVariable String slug) {
        return posts.getBySlugPublic(slug);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public PostResponse create(@RequestAttribute(name = "userId", required = false) String userId,
            @Valid @RequestBody PostCreateRequest r) {
        if (userId == null)
            userId = (String) org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
        return posts.create(userId, r);
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{id}")
    public PostResponse update(@PathVariable String id, @Valid @RequestBody PostUpdateRequest r) {
        return posts.update(id, r);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        posts.delete(id);
    }
}
