package com.booktrade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 添加评论DTO
 */
@Data
public class CommentAddDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    @NotBlank(message = "评论内容不能为空")
    private String content;

    private Integer rating;
}