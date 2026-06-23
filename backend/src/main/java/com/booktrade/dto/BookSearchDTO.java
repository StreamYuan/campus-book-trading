package com.booktrade.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 图书搜索DTO
 */
@Data
public class BookSearchDTO {

    /** 搜索关键词 */
    private String keyword;

    /** 分类ID */
    private Long categoryId;

    /** 最低价格 */
    private BigDecimal minPrice;

    /** 最高价格 */
    private BigDecimal maxPrice;

    /** 新旧程度 */
    private Integer quality;

    /** 排序方式：time-最新 price_asc-价格升 price_desc-价格降 hot-最热 */
    private String sort = "time";

    /** 页码（默认1） */
    private Integer page = 1;

    /** 每页数量（默认12） */
    private Integer size = 12;
}