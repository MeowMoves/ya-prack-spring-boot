package org.example.dao;

import org.example.api.dto.PostCreateUpdateDto;
import org.example.api.dto.PostDto;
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
class PostDaoTest {

    @Autowired
    private PostDao postDao;

    @Autowired
    private CommentDao commentDao;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void createAndFindById() {
        Long id = postDao.create(post("Title", "Text", List.of("a", "b")));
        commentDao.create(id, "Comment");

        PostDto found = postDao.findById(id);

        assertEquals("Title", found.getTitle());
        assertEquals("Text", found.getText());
        assertEquals(List.of("a", "b"), found.getTags());
        assertEquals(0L, found.getLikesCount());
        assertEquals(1L, found.getCommentsCount());
    }

    @Test
    void findByIdThrowsWhenPostIsMissing() {
        assertThrows(EmptyResultDataAccessException.class, () -> postDao.findById(-1L));
    }

    @Test
    void searchMatchesTitleOrTextNewestFirstWithPaging() {
        Long byTitle = postDao.create(post("Java", "one", List.of()));
        Long byText = postDao.create(post("Other", "about Java", List.of()));
        postDao.create(post("Python", "two", List.of()));

        assertEquals(2, postDao.countBySearch("Java"));
        assertEquals(3, postDao.countBySearch(null));
        assertEquals(byText, postDao.findBySearch("Java", 1, 0).getFirst().getId());
        assertEquals(byTitle, postDao.findBySearch("Java", 1, 1).getFirst().getId());
    }

    @Test
    void updateChangesFields() {
        Long id = postDao.create(post("Old", "Old", List.of("old")));

        postDao.update(id, post("New", "New text", null));

        PostDto found = postDao.findById(id);
        assertEquals("New", found.getTitle());
        assertEquals("New text", found.getText());
        assertTrue(found.getTags().isEmpty());
    }

    @Test
    void incrementLikes() {
        Long id = postDao.create(post("Title", "Text", List.of()));

        postDao.incrementLikes(id);
        postDao.incrementLikes(id);

        assertEquals(2L, postDao.findLikesCount(id));
    }

    @Test
    void storesAndReadsImage() {
        Long id = postDao.create(post("Title", "Text", List.of()));
        assertTrue(postDao.findImage(id).isEmpty());

        postDao.updateImage(id, new byte[]{1, 2, 3});

        assertArrayEquals(new byte[]{1, 2, 3}, postDao.findImage(id).orElseThrow());
        assertTrue(postDao.findImage(-1L).isEmpty());
    }

    @Test
    void deleteById() {
        Long id = postDao.create(post("Title", "Text", List.of()));

        postDao.deleteById(id);

        assertEquals(0, postDao.countBySearch(""));
    }

    private PostCreateUpdateDto post(String title, String text, List<String> tags) {
        PostCreateUpdateDto dto = new PostCreateUpdateDto();
        dto.setTitle(title);
        dto.setText(text);
        dto.setTags(tags);
        return dto;
    }
}
