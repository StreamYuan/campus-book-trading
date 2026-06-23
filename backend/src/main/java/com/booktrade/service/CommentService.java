package com.booktrade.service;

import com.booktrade.dto.CommentAddDTO;
import com.booktrade.entity.Comment;
import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService {

    void addComment(Long userId, CommentAddDTO dto);

    List<Comment> getBookComments(Long bookId);
}