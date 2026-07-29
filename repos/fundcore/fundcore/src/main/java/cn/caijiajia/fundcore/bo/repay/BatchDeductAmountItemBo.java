package cn.caijiajia.fundcore.bo.repay;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatchDeductAmountItemBo {

    private Integer stageNo;
    /**
     * 应还成分
     */
    private AmountItemBo dueAmountItem;

    /**
     * 实还成分
     */
    private AmountItemBo actualAmountItem;

    /**
     * 分期状态
     */
    private StagePlanStatusEnum stagePlanStatusEnum;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 本次交易时间
     */
    private Date transDate;

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    public static class AmountItemBo {

        /**
         * 本金
         */
        private Integer principal;

        /**
         * 利息
         */
        private Integer interest;

        /**
         * 保费
         */
        private Integer charge;

        /**
         * 罚息
         */
        private Integer penalty;

        /**
         * 违约金（逾期）
         */
        private Integer breachOverdue;

        /**
         * 违约金（提前结清）
         */
        private Integer breachEarlySettle;

        /**
         * 手续费
         */
        private Integer fee;

        /**
         * 减免
         */
        private Integer reduAmount;

        /**
         * 总金额
         */
        private Integer totalAmount;
    }


}
