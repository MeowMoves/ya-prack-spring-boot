package org.example;

import org.example.api.BlogService;
import org.example.api.dto.CommentDto;
import org.example.api.dto.PageDto;
import org.example.api.dto.PostCreateUpdateDto;
import org.example.api.dto.PostDto;
import org.example.config.TestDatabaseConfig;
import org.example.impl.BlogServiceImpl;
import org.example.impl.dao.JdbcCommentDao;
import org.example.impl.dao.JdbcPostDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {TestDatabaseConfig.class, BlogServiceImpl.class, JdbcPostDao.class, JdbcCommentDao.class})
public class BlogServiceImplTest {

    @Autowired
    private BlogService blogService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1");
    }

    @Test
    void testCreateAndGetPost() {
        PostCreateUpdateDto request = new PostCreateUpdateDto();
        request.setTitle("Test Title");
        request.setText("Test Text");
        request.setTags(List.of("tag1", "tag2"));

        PostDto createdPost = blogService.createPost(request);
        PostDto fetchedPost = blogService.getPost(createdPost.getId());

        assertNotNull(createdPost.getId());
        assertEquals("Test Title", fetchedPost.getTitle());
        assertEquals("Test Text", fetchedPost.getText());
        assertEquals(2, fetchedPost.getTags().size());
        assertEquals(0L, fetchedPost.getLikesCount());
        assertEquals(0L, fetchedPost.getCommentsCount());
    }

    @Test
    void testGetPostsWithPaginationAndSearch() {
        createPost("Java Post", "About Java");
        createPost("Spring Post", "About Spring");
        createPost("Python Post", "About Python");

        PageDto page = blogService.getPosts("Post", 1, 2);

        assertEquals(2, page.getPosts().size()); // На странице 2 поста
        assertTrue(page.isHasNext()); // Есть следующая страница
        assertFalse(page.isHasPrev()); // Это первая страница
        assertEquals(2, page.getLastPage()); // Всего 2 страницы (3 элемента по 2)
    }

    @Test
    void testPostTextIsTruncatedInFeed() {
        String longText = "A".repeat(150);
        createPost("Long Post", longText);

        PageDto page = blogService.getPosts("", 1, 10);
        String feedText = page.getPosts().getFirst().getText();

        assertTrue(feedText.endsWith("..."));
        assertEquals("A".repeat(128) + "...", feedText);
    }

    @Test
    void testIncrementLikes() {
        PostDto post = createPost("Like Post", "Text");

        Long newLikes = blogService.incrementLikes(post.getId());

        assertEquals(1L, newLikes);
    }

    @Test
    void testAddComment() {
        PostDto post = createPost("Comment Post", "Text");
        CommentDto comment = new CommentDto();
        comment.setText("Test");

        CommentDto addedComment = blogService.addComment(post.getId(), comment);

        assertNotNull(addedComment.getId());
        assertEquals("Test", addedComment.getText());
        assertEquals(post.getId(), addedComment.getPostId());
    }

    @Test
    void testGetComments() {
        PostDto post = createPost("Comment Post", "Text");
        CommentDto comment = new CommentDto();
        comment.setText("Test");
        blogService.addComment(post.getId(), comment);

        List<CommentDto> comments = blogService.getComments(post.getId());

        assertEquals(1, comments.size());
        assertEquals("Test", comments.getFirst().getText());
        assertEquals(post.getId(), comments.getFirst().getPostId());
    }

    @Test
    void testDeletePostCascadeDeletesComments() {
        PostDto post = createPost("Delete Me", "Text");
        CommentDto comment = new CommentDto();
        comment.setText("Comment to be deleted");
        blogService.addComment(post.getId(), comment);

        blogService.deletePost(post.getId());

        Integer commentCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM comments WHERE post_id = ?", Integer.class, post.getId());
        assertEquals(0, commentCount);

        assertThrows(Exception.class, () -> blogService.getPost(post.getId()));
    }

    private PostDto createPost(String title, String text) {
        PostCreateUpdateDto dto = new PostCreateUpdateDto();
        dto.setTitle(title);
        dto.setText(text);
        dto.setTags(List.of("test"));
        return blogService.createPost(dto);
    }
}
