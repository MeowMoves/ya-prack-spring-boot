package org.example.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostCreateUpdateRequest {

    private Long id;
    private String title;
    private String text;
    private List<String> tags;
}
