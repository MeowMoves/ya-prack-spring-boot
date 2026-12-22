package org.example.api.dto;

import lombok.Data;

@Data
public class CommentDto {

    private Long id;
    private String text;
    private Long postId;
}
