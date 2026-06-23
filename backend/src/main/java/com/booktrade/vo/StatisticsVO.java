package com.booktrade.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class StatisticsVO {

    private Long totalUsers;

    private Long totalBooks;

    private Long totalOrders;

    private BigDecimal totalAmount;

    private Long todayDealCount;

    private BigDecimal todayAmount;

    private List<MonthlyStat> monthlyStats;

    @Data
    public static class MonthlyStat {
        private String month;
        private Long orderCount;
        private BigDecimal amount;
    }
}
