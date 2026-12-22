package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.api.dto.CommentRequest;
import org.example.api.dto.PostCreateUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = {org.example.config.TestWebConfig.class})
public class BlogControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("ALTER TABLE posts ALTER COLUMN id RESTART WITH 1");
    }

    @Test
    void testCreatePost_ShouldReturnCreatedPost() throws Exception {
        PostCreateUpdateRequest request = new PostCreateUpdateRequest();
        request.setTitle("New Post");
        request.setText("Post content in Markdown");
        request.setTags(List.of("java", "spring"));

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("New Post"))
                .andExpect(jsonPath("$.tags", hasSize(2)))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0));
    }

    @Test
    void testGetPosts_ShouldReturnPaginatedList() throws Exception {
        // Создаем 3 поста
        createPostViaApi("Post 1", "Text 1");
        createPostViaApi("Post 2", "Text 2");
        createPostViaApi("Post 3", "Text 3");

        mockMvc.perform(get("/api/posts")
                        .param("search", "") // Поиск по всем
                        .param("pageNumber", "1")
                        .param("pageSize", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(2)))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.lastPage").value(2));
    }

    @Test
    void testFilterPostsBySearch() throws Exception {
        createPostViaApi("Java Post", "About Java");
        createPostViaApi("Python Post", "About Python");

        mockMvc.perform(get("/api/posts")
                        .param("search", "Java")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].title").value("Java Post"));
    }

    @Test
    void testDeletePost_ShouldReturnOkAndRemoveFromDb() throws Exception {
        Long postId = createPostViaApi("To Delete", "Text");

        mockMvc.perform(delete("/api/posts/{id}", postId))
                .andExpect(status().isOk());

        // Проверяем, что пост удален из БД
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM posts WHERE id = ?", Integer.class, postId);
        org.junit.jupiter.api.Assertions.assertEquals(0, count);
    }

    @Test
    void testIncrementLikes_ShouldReturnNewCount() throws Exception {
        Long postId = createPostViaApi("Like Me", "Text");

        mockMvc.perform(post("/api/posts/{id}/likes", postId))
                .andExpect(status().isOk())
                .andExpect(content().string("1")); // Должен вернуть 1

        mockMvc.perform(post("/api/posts/{id}/likes", postId))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));
    }

    @Test
    void testAddComment_And_GetComments() throws Exception {
        Long postId = createPostViaApi("Post with Comments", "Text");

        CommentRequest commentRequest = new CommentRequest();
        commentRequest.setText("Great post!");
        commentRequest.setPostId(postId);

        mockMvc.perform(post("/api/posts/{id}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(commentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Great post!"));

        mockMvc.perform(get("/api/posts/{id}/comments", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].text").value("Great post!"));
    }

    @Test
    void testGetPostImage_WhenNoImage_ShouldReturnEmptyBytes() throws Exception {
        Long postId = createPostViaApi("No Image Post", "Text");

        mockMvc.perform(get("/api/posts/{id}/image", postId))
                .andExpect(status().isOk())
                .andExpect(content().bytes(new byte[0])); // Пустой массив байт
    }

    private Long createPostViaApi(String title, String text) throws Exception {
        PostCreateUpdateRequest request = new PostCreateUpdateRequest();
        request.setTitle(title);
        request.setText(text);
        request.setTags(List.of("test"));

        String response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void testGetPost_ShouldReturnPost() throws Exception {
        Long postId = createPostViaApi("Single Post", "Full text");

        mockMvc.perform(get("/api/posts/{id}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postId))
                .andExpect(jsonPath("$.title").value("Single Post"))
                .andExpect(jsonPath("$.text").value("Full text"))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0]").value("test"))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0));
    }
}
