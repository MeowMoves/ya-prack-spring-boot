package org.example.api;


import org.example.api.dto.CommentDto;
import org.example.api.dto.PageDto;
import org.example.api.dto.PostCreateUpdateDto;
import org.example.api.dto.PostDto;

import java.util.List;

public interface BlogService {

    /**
     * Получение списка постов с пагинацией и поиском
     *
     * @param search     - поиск по строке
     * @param pageNumber - номер текущей страницы
     * @param pageSize   - число постов на странице
     */
    PageDto getPosts(String search, int pageNumber, int pageSize);

    /**
     * Получение поста по айди
     *
     * @param id - айди поста
     */
    PostDto getPost(Long id);

    /**
     * Добавление поста
     *
     * @param request - запрос на добавление поста
     */
    PostDto  createPost(PostCreateUpdateDto request);

    /**
     * Редактирование поста
     *
     * @param id      - айди поста
     * @param request - запрос на редактирование поста
     */
    PostDto  updatePost(Long id, PostCreateUpdateDto request);

    /**
     * Удаление поста (вместе со всеми комментариями)
     *
     * @param id - айди поста
     */
    void deletePost(Long id);

    /**
     * Увеличение лайков поста
     *
     * @param id - айди поста
     * @return новое количество лайков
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
     * Получение всех комментариев поста
     *
     * @param postId - айди поста
     */
    List<CommentDto> getComments(Long postId);

    /**
     * Получение конкретного комментария
     *
     * @param postId    - айди поста
     * @param commentId - айди комментария
     */
    CommentDto  getComment(Long postId, Long commentId);

    /**
     * Добавление комментария к посту
     *
     * @param postId  - айди поста
     * @param request - запрос на добавление комментария
     */
    CommentDto  addComment(Long postId, CommentDto request);

    /**
     * Редактирование комментария
     *
     * @param postId    - айди поста
     * @param commentId - айди комментария
     * @param request   - запрос на редактирование комментария
     */
    CommentDto  updateComment(Long postId, Long commentId, CommentDto request);

    /**
     * Удаление комментария
     *
     * @param postId    - айди поста
     * @param commentId - айди комментария
     */
    void deleteComment(Long postId, Long commentId);
}
