package org.example.api;

import org.example.api.dto.CommentRequest;
import org.example.api.dto.PageResponseRequest;
import org.example.api.dto.PostCreateUpdateRequest;
import org.example.api.dto.PostFullRequest;

import java.util.List;

public interface BlogFacade {

    /**
     * Получение списка постов с пагинацией и поиском
     *
     * @param search     - поиск по строке
     * @param pageNumber - номер текущей страницы
     * @param pageSize   - число постов на странице
     */
    PageResponseRequest getPosts(String search, int pageNumber, int pageSize);

    /**
     * Получение поста по айди
     *
     * @param id - айди поста
     */
    PostFullRequest getPost(Long id);

    /**
     * Добавление поста
     *
     * @param request - запрос на добавление поста
     */
    PostFullRequest createPost(PostCreateUpdateRequest request);

    /**
     * Редактирование поста
     *
     * @param id      - айди поста
     * @param request - запрос на редактирование поста
     */
    PostFullRequest updatePost(Long id, PostCreateUpdateRequest request);

    /**
     * Удаление поста
     *
     * @param id - айди поста
     */
    void deletePost(Long id);

    /**
     * Увеличение лайков
     *
     * @param id - айди поста
     */
    Long incrementLikes(Long id);

    /**
     * Обновление картинки поста
     *
     * @param id         - айди поста
     * @param imageBytes - массив байт картинки
     */
    void updateImage(Long id, byte[] imageBytes);

    /**
     * Получение картинки поста
     *
     * @param id - айди поста
     */
    byte[] getImage(Long id);

    /**
     * Получение комментариев поста
     *
     * @param postId - айди поста
     */
    List<CommentRequest> getComments(Long postId);

    /**
     * Получение конкретного комментария
     *
     * @param postId    - айди поста
     * @param commentId - айди комментария
     */
    CommentRequest getComment(Long postId, Long commentId);

    /**
     * Добавление комментария к посту
     *
     * @param postId  - айди поста
     * @param request - запрос на добавление комментария
     */
    CommentRequest addComment(Long postId, CommentRequest request);

    /**
     * Редактирование комментария
     *
     * @param postId    - айди поста
     * @param commentId - айди комментария
     * @param request   - запрос на редактирование комментария
     */
    CommentRequest updateComment(Long postId, Long commentId, CommentRequest request);

    /**
     * Удаление комментария
     *
     * @param postId    - айди поста
     * @param commentId - айди комментария
     */
    void deleteComment(Long postId, Long commentId);
}
