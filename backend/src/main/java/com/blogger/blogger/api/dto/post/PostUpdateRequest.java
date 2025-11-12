package com.blogger.blogger.api.dto.post;

import lombok.Data;

import java.util.List;

@Data
public class PostUpdateRequest {
    private String title;
    private String contentHtml;
    private List<String> tags;
    private String status; // DRAFT or PUBLISHED
}
