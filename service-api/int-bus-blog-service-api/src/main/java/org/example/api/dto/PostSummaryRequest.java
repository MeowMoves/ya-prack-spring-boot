package org.example.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostSummaryRequest {

    private Long id;
    private String title;
    private String text;
    private List<String> tags;
    private Long likesCount;
    private Long commentsCount;
}
