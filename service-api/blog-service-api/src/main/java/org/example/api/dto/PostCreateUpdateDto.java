package org.example.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostCreateUpdateDto {

    private String title;
    private String text;
    private List<String> tags;
}
