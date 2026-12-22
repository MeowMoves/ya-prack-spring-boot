package org.example.impl;

import org.example.api.BlogFacade;
import org.example.api.BlogService;
import org.example.api.dto.CommentRequest;
import org.example.api.dto.PageResponseRequest;
import org.example.api.dto.PostCreateUpdateRequest;
import org.example.api.dto.PostFullRequest;
import org.example.impl.mapper.BlogFacadeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogFacadeImpl implements BlogFacade {

    private final BlogService blogService;
    private final BlogFacadeMapper mapper; // Внедряем MapStruct-маппер

    public BlogFacadeImpl(BlogService blogService, BlogFacadeMapper mapper) {
        this.blogService = blogService;
        this.mapper = mapper;
    }

    @Override
    public PageResponseRequest getPosts(String search, int pageNumber, int pageSize) {
        return mapper.toPageResponseRequest(blogService.getPosts(search, pageNumber, pageSize));
    }

    @Override
    public PostFullRequest getPost(Long id) {
        return mapper.toPostFullRequest(blogService.getPost(id));
    }

    @Override
    public PostFullRequest createPost(PostCreateUpdateRequest request) {
        return mapper.toPostFullRequest(blogService.createPost(mapper.toPostCreateUpdateDto(request)));
    }

    @Override
    public PostFullRequest updatePost(Long id, PostCreateUpdateRequest request) {
        return mapper.toPostFullRequest(blogService.updatePost(id, mapper.toPostCreateUpdateDto(request)));
    }

    @Override
    public void deletePost(Long id) {
        blogService.deletePost(id);
    }

    @Override
    public Long incrementLikes(Long id) {
        return blogService.incrementLikes(id);
    }

    @Override
    public void updateImage(Long id, byte[] imageBytes) {
        blogService.updateImage(id, imageBytes);
    }

    @Override
    public byte[] getImage(Long id) {
        return blogService.getImage(id);
    }

    @Override
    public List<CommentRequest> getComments(Long postId) {
        return blogService.getComments(postId).stream()
                .map(mapper::toCommentRequest)
                .toList();
    }

    @Override
    public CommentRequest getComment(Long postId, Long commentId) {
        return mapper.toCommentRequest(blogService.getComment(postId, commentId));
    }

    @Override
    public CommentRequest addComment(Long postId, CommentRequest request) {
        return mapper.toCommentRequest(blogService.addComment(postId, mapper.toCommentDto(request)));
    }

    @Override
    public CommentRequest updateComment(Long postId, Long commentId, CommentRequest request) {
        return mapper.toCommentRequest(blogService.updateComment(postId, commentId, mapper.toCommentDto(request)));
    }

    @Override
    public void deleteComment(Long postId, Long commentId) {
        blogService.deleteComment(postId, commentId);
    }
}
