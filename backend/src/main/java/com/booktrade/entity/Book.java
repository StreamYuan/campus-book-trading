package com.booktrade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 图书实体
 */
@Data
@TableName("book")
public class Book {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布用户ID */
    private Long userId;

    /** 书名 */
    private String bookName;

    /** 作者 */
    private String author;

    /** ISBN */
    private String isbn;

    /** 出版社 */
    private String publisher;

    /** 分类ID */
    private Long categoryId;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 售价 */
    private BigDecimal sellPrice;

    /** 新旧程度：1-5 */
    private Integer quality;

    /** 封面图片URL */
    private String coverImg;

    /** 描述 */
    private String description;

    /** 状态：0-待审核，1-上架，2-已售出，3-下架 */
    private Integer status;

    /** 浏览量 */
    private Integer viewCount;

    private Integer allowSwap;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}