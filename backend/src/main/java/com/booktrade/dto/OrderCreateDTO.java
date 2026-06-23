package com.booktrade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建订单DTO
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    @NotNull(message = "地址ID不能为空")
    private Long addressId;

    /** 备注 */
    private String remark;
}