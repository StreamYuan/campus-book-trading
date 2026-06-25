package com.booktrade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("price_alert")
public class PriceAlert {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long bookId;
    private Double targetPrice;
    private Integer isActive;
    private LocalDateTime createTime;
}
