package org.example.impl.dao;

import org.example.api.dto.CommentDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;

@Repository
public class JdbcCommentDao implements CommentDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<CommentDto> commentRowMapper = (rs, rowNum) -> {
        CommentDto comment = new CommentDto();
        comment.setId(rs.getLong("id"));
        comment.setText(rs.getString("text"));
        comment.setPostId(rs.getLong("post_id"));
        return comment;
    };

    public JdbcCommentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<CommentDto> findByPostId(Long postId) {
        return jdbcTemplate.query("SELECT * FROM comments WHERE post_id = ? ORDER BY id ASC",
                commentRowMapper, postId);
    }

    @Override
    public CommentDto findById(Long postId, Long commentId) {
        return jdbcTemplate.queryForObject("SELECT * FROM comments WHERE post_id = ? AND id = ?",
                commentRowMapper, postId, commentId);
    }

    @Override
    public Long create(Long postId, String text) {
        String sql = "INSERT INTO comments (post_id, text) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, postId);
            ps.setString(2, text);
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    @Override
    public void update(Long postId, Long commentId, String text) {
        jdbcTemplate.update("UPDATE comments SET text = ? WHERE post_id = ? AND id = ?",
                text, postId, commentId);
    }

    @Override
    public void deleteById(Long postId, Long commentId) {
        jdbcTemplate.update("DELETE FROM comments WHERE post_id = ? AND id = ?", postId, commentId);
    }

    @Override
    public void deleteByPostId(Long postId) {
        jdbcTemplate.update("DELETE FROM comments WHERE post_id = ?", postId);
    }
}
