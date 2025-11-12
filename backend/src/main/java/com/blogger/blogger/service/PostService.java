package com.blogger.blogger.service;

import com.blogger.blogger.api.dto.post.PostCreateRequest;
import com.blogger.blogger.api.dto.post.PostResponse;
import com.blogger.blogger.api.dto.post.PostUpdateRequest;
import com.blogger.blogger.model.Post;
import com.blogger.blogger.repo.PostRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepo posts;

    public Page<PostResponse> listPublic(Pageable pageable) {
        return posts.findByStatusOrderByPublishedAtDesc("PUBLISHED", pageable)
                .map(this::toResp);
    }

    public PostResponse getBySlugPublic(String slug) {
        var post = posts.findBySlugAndStatus(slug, "PUBLISHED")
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        post.setViews(post.getViews() + 1);
        posts.save(post);
        return toResp(post);
    }

    public PostResponse create(String authorId, PostCreateRequest r) {
        var now = Instant.now();
        var p = Post.builder()
                .authorId(authorId)
                .title(r.getTitle())
                .slug(slugify(r.getTitle()))
                .contentHtml(r.getContentHtml())
                .tags(r.getTags() == null ? java.util.List.of() : r.getTags())
                .status(r.getStatus() == null ? "DRAFT" : r.getStatus())
                .publishedAt("PUBLISHED".equals(r.getStatus()) ? now : null)
                .updatedAt(now)
                .build();
        posts.save(p);
        return toResp(p);
    }

    public PostResponse update(String id, PostUpdateRequest r) {
        var p = posts.findById(id).orElseThrow();
        if (r.getTitle() != null) {
            p.setTitle(r.getTitle());
            p.setSlug(slugify(r.getTitle()));
        }
        if (r.getContentHtml() != null)
            p.setContentHtml(r.getContentHtml());
        if (r.getTags() != null)
            p.setTags(r.getTags());
        if (r.getStatus() != null) {
            if ("PUBLISHED".equals(r.getStatus()) && p.getPublishedAt() == null) {
                p.setPublishedAt(Instant.now());
            }
            p.setStatus(r.getStatus());
        }
        p.setUpdatedAt(Instant.now());
        posts.save(p);
        return toResp(p);
    }

    public void delete(String id) {
        posts.deleteById(id);
    }

    private String slugify(String title) {
        return title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private PostResponse toResp(Post p) {
        return PostResponse.builder()
                .id(p.getId())
                .slug(p.getSlug())
                .title(p.getTitle())
                .contentHtml(p.getContentHtml())
                .tags(p.getTags())
                .status(p.getStatus())
                .publishedAt(p.getPublishedAt())
                .updatedAt(p.getUpdatedAt())
                .views(p.getViews())
                .commentsCount(p.getCommentsCount())
                .authorId(p.getAuthorId())
                .build();
    }
}
