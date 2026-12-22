package org.example.impl;

import org.example.api.BlogService;
import org.example.api.dto.CommentDto;
import org.example.api.dto.PageDto;
import org.example.api.dto.PostCreateUpdateDto;
import org.example.api.dto.PostDto;
import org.example.impl.dao.CommentDao;
import org.example.impl.dao.PostDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BlogServiceImpl implements BlogService {

    private static final int FEED_TEXT_LENGTH = 128;

    private final PostDao postDao;
    private final CommentDao commentDao;

    public BlogServiceImpl(PostDao postDao, CommentDao commentDao) {
        this.postDao = postDao;
        this.commentDao = commentDao;
    }

    @Override
    public PageDto getPosts(String search, int pageNumber, int pageSize) {
        long totalPosts = postDao.countBySearch(search);

        int lastPage = (int) Math.ceil((double) totalPosts / pageSize);
        if (lastPage == 0) lastPage = 1; // Если постов нет, считаем, что страница одна

        List<PostDto> posts = postDao.findBySearch(search, pageSize, (pageNumber - 1) * pageSize);
        posts.forEach(post -> post.setText(truncateText(post.getText())));

        PageDto response = new PageDto();
        response.setPosts(posts);
        response.setHasPrev(pageNumber > 1);
        response.setHasNext(pageNumber < lastPage);
        response.setLastPage(lastPage);
        return response;
    }

    @Override
    public PostDto getPost(Long id) {
        return postDao.findById(id);
    }

    @Override
    @Transactional
    public PostDto createPost(PostCreateUpdateDto request) {
        return postDao.findById(postDao.create(request));
    }

    @Override
    @Transactional
    public PostDto updatePost(Long id, PostCreateUpdateDto request) {
        postDao.update(id, request);
        return postDao.findById(id);
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        commentDao.deleteByPostId(id);
        postDao.deleteById(id);
    }

    @Override
    @Transactional
    public Long incrementLikes(Long id) {
        postDao.incrementLikes(id);
        return postDao.findLikesCount(id);
    }

    @Override
    public void updateImage(Long id, byte[] imageBytes) {
        postDao.updateImage(id, imageBytes);
    }

    @Override
    public byte[] getImage(Long id) {
        return postDao.findImage(id).orElseGet(() -> new byte[0]);
    }

    @Override
    public List<CommentDto> getComments(Long postId) {
        return commentDao.findByPostId(postId);
    }

    @Override
    public CommentDto getComment(Long postId, Long commentId) {
        return commentDao.findById(postId, commentId);
    }

    @Override
    @Transactional
    public CommentDto addComment(Long postId, CommentDto request) {
        return commentDao.findById(postId, commentDao.create(postId, request.getText()));
    }

    @Override
    @Transactional
    public CommentDto updateComment(Long postId, Long commentId, CommentDto request) {
        commentDao.update(postId, commentId, request.getText());
        return commentDao.findById(postId, commentId);
    }

    @Override
    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        commentDao.deleteById(postId, commentId);
    }

    private String truncateText(String text) {
        if (text == null || text.length() <= FEED_TEXT_LENGTH) return text;
        return text.substring(0, FEED_TEXT_LENGTH) + "...";
    }
}
