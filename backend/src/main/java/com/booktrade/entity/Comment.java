package com.booktrade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论实体
 */
@Data
@TableName("tb_comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 评论用户ID */
    private Long userId;

    /** 图书ID */
    private Long bookId;

    /** 评论内容 */
    private String content;

    /** 评分：1-5 */
    private Integer rating;

    /** 创建时间 */
    private LocalDateTime createTime;
}