package com.booktrade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 发布图书DTO
 */
@Data
public class BookPublishDTO {

    @NotBlank(message = "书名不能为空")
    private String bookName;

    @NotBlank(message = "作者不能为空")
    private String author;

    private String isbn;

    private String publisher;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private BigDecimal originalPrice;

    @NotNull(message = "售价不能为空")
    private BigDecimal sellPrice;

    private Integer quality;

    private String coverImg;

    private String description;
}