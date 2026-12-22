package org.example.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageResponseRequest {

    private List<PostSummaryRequest> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int lastPage;
}
