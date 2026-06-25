package com.booktrade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("rating")
public class Rating {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long raterId;
    private Long ratedUserId;
    private Integer score;
    private String comment;
    private LocalDateTime createTime;
}
