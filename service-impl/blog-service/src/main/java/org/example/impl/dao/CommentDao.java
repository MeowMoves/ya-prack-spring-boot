package org.example.impl.dao;

import org.example.api.dto.CommentDto;

import java.util.List;

public interface CommentDao {

    List<CommentDto> findByPostId(Long postId);

    CommentDto findById(Long postId, Long commentId);

    Long create(Long postId, String text);

    void update(Long postId, Long commentId, String text);

    void deleteById(Long postId, Long commentId);

    void deleteByPostId(Long postId);
}
