package org.example.dao;

import org.example.api.dto.CommentDto;
import org.example.api.dto.PostCreateUpdateDto;
import org.example.config.TestDatabaseConfig;
import org.example.impl.dao.CommentDao;
import org.example.impl.dao.JdbcCommentDao;
import org.example.impl.dao.JdbcPostDao;
import org.example.impl.dao.PostDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {TestDatabaseConfig.class, JdbcPostDao.class, JdbcCommentDao.class})
class CommentDaoTest {

    @Autowired
    private CommentDao commentDao;

    @Autowired
    private PostDao postDao;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long postId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");

        PostCreateUpdateDto post = new PostCreateUpdateDto();
        post.setTitle("Title");
        post.setText("Text");
        postId = postDao.create(post);
    }

    @Test
    void createAndFind() {
        Long first = commentDao.create(postId, "First");
        Long second = commentDao.create(postId, "Second");

        CommentDto found = commentDao.findById(postId, first);

        assertEquals("First", found.getText());
        assertEquals(postId, found.getPostId());
        assertEquals(List.of(first, second),
                commentDao.findByPostId(postId).stream().map(CommentDto::getId).toList());
    }

    @Test
    void updateAndDeleteRequireMatchingPost() {
        Long id = commentDao.create(postId, "Text");

        commentDao.update(-1L, id, "Wrong");
        commentDao.deleteById(-1L, id);
        assertEquals("Text", commentDao.findById(postId, id).getText());

        commentDao.update(postId, id, "Updated");
        assertEquals("Updated", commentDao.findById(postId, id).getText());

        commentDao.deleteById(postId, id);
        assertThrows(EmptyResultDataAccessException.class, () -> commentDao.findById(postId, id));
    }

    @Test
    void deleteByPostId() {
        commentDao.create(postId, "First");
        commentDao.create(postId, "Second");

        commentDao.deleteByPostId(postId);

        assertTrue(commentDao.findByPostId(postId).isEmpty());
    }
}
