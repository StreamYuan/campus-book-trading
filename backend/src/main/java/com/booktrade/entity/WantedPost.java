package com.booktrade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wanted_post")
public class WantedPost {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String bookName;
    private String author;
    private String publisher;
    private Double maxPrice;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
