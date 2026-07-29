package cn.caijiajia.repayengine.repository.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 出让订单还款成功统计结果
 */
@Getter
@Setter
public class SoldRepaySuccessStatistics {

    /**
     * 还款成功总金额(分)
     */
    private Long totalAmount;

    /**
     * 还款成功总条数
     */
    private Long totalCount;
}