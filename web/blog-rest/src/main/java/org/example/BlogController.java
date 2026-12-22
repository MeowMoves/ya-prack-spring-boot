package org.example;

import org.example.api.BlogFacade;
import org.example.api.dto.CommentRequest;
import org.example.api.dto.PageResponseRequest;
import org.example.api.dto.PostCreateUpdateRequest;
import org.example.api.dto.PostFullRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class BlogController {

    private final BlogFacade blogFacade;

    public BlogController(BlogFacade blogFacade) {
        this.blogFacade = blogFacade;
    }

    /**
     * Получение списка постов с пагинацией и поиском
     *
     * @param search     - поиск по строке
     * @param pageNumber - номер текущей страницы
     * @param pageSize   - число постов на странице
     */
    @GetMapping
    public ResponseEntity<PageResponseRequest> getPosts(
            @RequestParam("search") String search,
            @RequestParam("pageNumber") int pageNumber,
            @RequestParam("pageSize") int pageSize) {
        return ResponseEntity.ok(blogFacade.getPosts(search, pageNumber, pageSize));
    }

    /**
     * Получение поста по айди
     *
     * @param id - айди поста
     */
    @GetMapping("/{id}")
    public ResponseEntity<PostFullRequest> getPost(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(blogFacade.getPost(id));
    }

    /**
     * Добавление поста
     *
     * @param request - запрос на добавление поста
     */
    @PostMapping
    public ResponseEntity<PostFullRequest> createPost(
            @RequestBody PostCreateUpdateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogFacade.createPost(request));
    }

    /**
     * Редактирование поста
     *
     * @param id      - айди поста
     * @param request - запрос на редактирование поста
     */
    @PutMapping("/{id}")
    public ResponseEntity<PostFullRequest> updatePost(
            @PathVariable("id") Long id,
            @RequestBody PostCreateUpdateRequest request) {
        return ResponseEntity.ok(blogFacade.updatePost(id, request));
    }

    /**
     * Удаление поста
     *
     * @param id - айди поста
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable("id") Long id) {
        blogFacade.deletePost(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Увеличение лайков
     *
     * @param id - айди поста
     */
    @PostMapping("/{id}/likes")
    public ResponseEntity<Long> incrementLikes(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(blogFacade.incrementLikes(id));
    }

    /**
     * Получение картинки поста
     *
     * @param id - айди поста
     */
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(
            @PathVariable("id") Long id) {
        byte[] imageBytes = blogFacade.getImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(imageBytes);
    }

    /**
     * Обновление картинки поста
     *
     * @param id    - айди поста
     * @param image - файл картинки
     */
    @PutMapping("/{id}/image")
    public ResponseEntity<Void> updateImage(
            @PathVariable("id") Long id,
            @RequestParam("image") MultipartFile image) throws IOException {
        blogFacade.updateImage(id, image.getBytes());
        return ResponseEntity.ok().build();
    }

    /**
     * Получение комментариев поста
     *
     * @param id - айди поста
     */
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentRequest>> getComments(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(blogFacade.getComments(id));
    }

    /**
     * Получение конкретного комментария
     *
     * @param id        - айди поста
     * @param commentId - айди комментария
     */
    @GetMapping("/{id}/comments/{commentId}")
    public ResponseEntity<CommentRequest> getComment(
            @PathVariable("id") Long id,
            @PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok(blogFacade.getComment(id, commentId));
    }

    /**
     * Добавление комментария
     *
     * @param id      - айди поста
     * @param request - запрос на добавление комментария
     */
    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentRequest> addComment(
            @PathVariable("id") Long id,
            @RequestBody CommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogFacade.addComment(id, request));
    }

    /**
     * Редактирование комментария
     *
     * @param id        - айди поста
     * @param commentId - айди комментария
     * @param request   - запрос на редактирование комментария
     */
    @PutMapping("/{id}/comments/{commentId}")
    public ResponseEntity<CommentRequest> updateComment(
            @PathVariable("id") Long id,
            @PathVariable("commentId") Long commentId,
            @RequestBody CommentRequest request) {
        return ResponseEntity.ok(blogFacade.updateComment(id, commentId, request));
    }

    /**
     * Удаление комментария
     *
     * @param id        - айди поста
     * @param commentId - айди комментария
     */
    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable("id") Long id,
            @PathVariable("commentId") Long commentId) {
        blogFacade.deleteComment(id, commentId);
        return ResponseEntity.ok().build();
    }
}
