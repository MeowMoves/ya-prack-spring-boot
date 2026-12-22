package org.example.api.dto;

import lombok.Data;
import lombok.Getter;

import java.util.List;

@Data
public class PostDto {

    private Long id;
    private String title;
    private String text;
    private List<String> tags;
    private Long likesCount;
    private Long commentsCount;
}
