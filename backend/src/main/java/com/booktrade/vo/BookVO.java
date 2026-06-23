package com.booktrade.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 图书信息VO
 */
@Data
public class BookVO {

    private Long id;

    private Long userId;

    private String bookName;

    private String author;

    private String isbn;

    private String publisher;

    private Long categoryId;

    private String categoryName;

    private BigDecimal originalPrice;

    private BigDecimal sellPrice;

    private Integer quality;

    private String coverImg;

    private String description;

    /** 状态：0-待审核，1-上架，2-已售出，3-下架 */
    private Integer status;

    private Integer viewCount;

    /** 卖家名称 */
    private String sellerName;

    private LocalDateTime createTime;
}