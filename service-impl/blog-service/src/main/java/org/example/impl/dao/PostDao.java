package org.example.impl.dao;

import org.example.api.dto.PostCreateUpdateDto;
import org.example.api.dto.PostDto;

import java.util.List;
import java.util.Optional;

public interface PostDao {

    long countBySearch(String search);

    List<PostDto> findBySearch(String search, int limit, int offset);

    PostDto findById(Long id);

    Long create(PostCreateUpdateDto post);

    void update(Long id, PostCreateUpdateDto post);

    void deleteById(Long id);

    void incrementLikes(Long id);

    Long findLikesCount(Long id);

    void updateImage(Long id, byte[] imageBytes);

    Optional<byte[]> findImage(Long id);
}
