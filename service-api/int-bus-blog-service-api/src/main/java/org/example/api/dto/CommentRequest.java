package org.example.api.dto;

import lombok.Data;

@Data
public class CommentRequest {

    private Long id;
    private String text;
    private Long postId;
}
