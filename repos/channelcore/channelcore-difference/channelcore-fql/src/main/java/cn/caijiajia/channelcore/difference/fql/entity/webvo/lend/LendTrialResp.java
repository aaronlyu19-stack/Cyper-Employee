package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/3/23 16:58
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialResp {
    /**
     * 分期数
     */
    private Integer fqNum;

    /**
     * 查询试算详情流水号
     * 特殊合作方使用，如果需要请联系分期乐产品
     */
    private String querySeqNo;

    /**
     * 该分期下的试算信息
     */
    private FeeDetail feeDetail;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FeeDetail {
        /**
         * 应还金额
         * 对应分期下的应还金额，单位元 (本金+实际费用 )
         */
        private Double dueAmount;

        /**
         * 实际综合费用
         * 对应分期下的实际综合费用，单位元 (综合费用-优惠金额)
         */
        private Double realFeeAmount;

        /**
         * 综合费用
         * 对应分期下的综合费用，单位元(服务费+担保费)
         */
        private Double feeAmount;

        /**
         * 服务费
         * 综合费用的一部分，单位元
         */
        private Double serviceFee;

        /**
         * 担保费
         * 综合费用的一部分，单位元
         */
        private Double guaranteeFee;

        /**
         * 优惠金额
         * 对应分期下的优惠金额，单位元
         */
        private Double feeDiscount;

        /**
         * 月供
         * 对应分期下的月供，单位元
         */
        private Double monPay;

        /**
         * 优惠前月供
         * 单位元
         */
        private Double preMonPay;

        /**
         * 年化利率(万基准整数)irr口径
         * 例：年化24%表示为：2400
         */
        private Integer ratioYear;

        /**
         * 每月还款日
         */
        private Integer repayDay;
    }
}
