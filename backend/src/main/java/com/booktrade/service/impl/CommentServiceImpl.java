package com.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.booktrade.dto.CommentAddDTO;
import com.booktrade.entity.Comment;
import com.booktrade.mapper.CommentMapper;
import com.booktrade.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    @Override
    public void addComment(Long userId, CommentAddDTO dto) {
        var comment = new Comment();
        comment.setUserId(userId);
        comment.setBookId(dto.getBookId());
        comment.setContent(dto.getContent());
        comment.setRating(dto.getRating() != null ? dto.getRating() : 5);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
    }

    @Override
    public List<Comment> getBookComments(Long bookId) {
        return commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getBookId, bookId)
                        .orderByDesc(Comment::getCreateTime));
    }
}