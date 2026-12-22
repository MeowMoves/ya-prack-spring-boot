package org.example.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageDto {

    private List<PostDto> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int lastPage;
}
