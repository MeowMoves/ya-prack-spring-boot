package org.example.impl.mapper;

import org.example.api.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BlogFacadeMapper {

    PostFullRequest toPostFullRequest(PostDto dto);

    PostCreateUpdateDto toPostCreateUpdateDto(PostCreateUpdateRequest request);

    CommentRequest toCommentRequest(CommentDto dto);

    CommentDto toCommentDto(CommentRequest request);

    default PageResponseRequest toPageResponseRequest(PageDto dto) {
        if (dto == null) {
            return null;
        }
        PageResponseRequest response = new PageResponseRequest();
        response.setHasPrev(dto.isHasPrev());
        response.setHasNext(dto.isHasNext());
        response.setLastPage(dto.getLastPage());
        response.setPosts(mapPosts(dto.getPosts()));
        return response;
    }

    List<PostSummaryRequest> mapPosts(List<PostDto> posts);

    PostSummaryRequest toPostSummaryRequest(PostDto dto);
}
