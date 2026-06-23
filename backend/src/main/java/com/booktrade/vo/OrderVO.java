package com.booktrade.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单信息VO
 */
@Data
public class OrderVO {

    private Long id;

    private String orderNo;

    private Long buyerId;

    private String buyerName;

    private Long sellerId;

    private String sellerName;

    private Long bookId;

    private String bookName;

    private String bookCover;

    private BigDecimal amount;

    /** 状态：0-待付款，1-待发货，2-已发货，3-已收货，4-已完成，5-已取消 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}