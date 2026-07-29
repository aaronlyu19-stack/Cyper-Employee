package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * <pre>
 * sparkl输出订单信息
 * </pre>
 * Created by maxinyu on 2021-05-29.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SparklOrderInfoBo {
    /**
     * 订单号
     */
    String orderNo;

    /**
     * 提前结清类型
     */
    String earlySettleType;

    /**
     * sparkling试算策略
     */
    String strategyEnum;

    /**
     * 还款结果
     */
    String repayResult;

    /**
     * 结息日期
     */
    Date settleFeeDate;

}
