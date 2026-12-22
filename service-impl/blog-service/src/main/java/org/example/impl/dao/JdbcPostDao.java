package org.example.impl.dao;

import org.example.api.dto.PostCreateUpdateDto;
import org.example.api.dto.PostDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.*;

@Repository
public class JdbcPostDao implements PostDao {

    private static final String SELECT_POSTS = """
            SELECT p.id, p.title, p.text, p.tags, p.likes_count,
                   (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comments_count
            FROM posts p
            """;

    private static final String SEARCH_CONDITION = " WHERE title LIKE ? OR text LIKE ?";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<PostDto> postRowMapper = (rs, rowNum) -> {
        PostDto post = new PostDto();
        post.setId(rs.getLong("id"));
        post.setTitle(rs.getString("title"));
        post.setText(rs.getString("text"));
        post.setTags(parseTags(rs.getString("tags")));
        post.setLikesCount(rs.getLong("likes_count"));
        post.setCommentsCount(rs.getLong("comments_count"));
        return post;
    };

    public JdbcPostDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long countBySearch(String search) {
        String pattern = likePattern(search);
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM posts" + SEARCH_CONDITION, Long.class, pattern, pattern);
        return count != null ? count : 0L;
    }

    @Override
    public List<PostDto> findBySearch(String search, int limit, int offset) {
        String pattern = likePattern(search);
        return jdbcTemplate.query(
                SELECT_POSTS + SEARCH_CONDITION + " ORDER BY id DESC LIMIT ? OFFSET ?",
                postRowMapper, pattern, pattern, limit, offset);
    }

    @Override
    public PostDto findById(Long id) {
        return jdbcTemplate.queryForObject(SELECT_POSTS + " WHERE p.id = ?", postRowMapper, id);
    }

    @Override
    public Long create(PostCreateUpdateDto post) {
        String sql = "INSERT INTO posts (title, text, tags, likes_count) VALUES (?, ?, ?, 0)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getText());
            ps.setString(3, joinTags(post.getTags()));
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    @Override
    public void update(Long id, PostCreateUpdateDto post) {
        jdbcTemplate.update("UPDATE posts SET title = ?, text = ?, tags = ? WHERE id = ?",
                post.getTitle(), post.getText(), joinTags(post.getTags()), id);
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM posts WHERE id = ?", id);
    }

    @Override
    public void incrementLikes(Long id) {
        jdbcTemplate.update("UPDATE posts SET likes_count = likes_count + 1 WHERE id = ?", id);
    }

    @Override
    public Long findLikesCount(Long id) {
        return jdbcTemplate.queryForObject("SELECT likes_count FROM posts WHERE id = ?", Long.class, id);
    }

    @Override
    public void updateImage(Long id, byte[] imageBytes) {
        jdbcTemplate.update("UPDATE posts SET image_data = ? WHERE id = ?", imageBytes, id);
    }

    @Override
    public Optional<byte[]> findImage(Long id) {
        return jdbcTemplate.query("SELECT image_data FROM posts WHERE id = ?",
                        (rs, rowNum) -> rs.getBytes("image_data"), id)
                .stream()
                .filter(Objects::nonNull)
                .findFirst();
    }

    private String likePattern(String search) {
        return "%" + (search == null ? "" : search) + "%";
    }

    private List<String> parseTags(String tags) {
        if (tags == null || tags.isBlank()) return Collections.emptyList();
        return Arrays.stream(tags.split(",")).map(String::trim).toList();
    }

    private String joinTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) return "";
        return String.join(",", tags);
    }
}
