package com.booktrade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateDTO {

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    private Long addressId;

    private String remark;
}