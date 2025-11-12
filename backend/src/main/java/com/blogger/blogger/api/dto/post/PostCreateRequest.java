package com.blogger.blogger.api.dto.post;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class PostCreateRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String contentHtml;
    private List<String> tags;
    private String status; // DRAFT or PUBLISHED
}
