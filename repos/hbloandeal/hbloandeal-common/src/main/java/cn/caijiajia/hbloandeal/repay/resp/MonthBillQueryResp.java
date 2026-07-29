package cn.caijiajia.hbloandeal.repay.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：x月账单查询返回
 * @date 2024-01-23 14:31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MonthBillQueryResp {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AmcBillInfo {

        /**
         * 顶部卡片信息
         */
        private TopCardInfo topCardInfo;

        /**
         * 账单信息列表
         */
        private List<BillInfo> billInfoList;


    }

    /**
     * AMC 账单信息
     */
    private AmcBillInfo amcBillInfo;

    /**
     * 顶部卡片信息
     */
    private TopCardInfo topCardInfo;

    /**
     * 账单信息列表
     */
    private List<BillInfo> billInfoList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BillInfo {

        /**
         * 账单日期
         */
        private String billDay;

        /**
         * 借款总金额
         */
        private String lendTotalAmt;

        /**
         * 账单待还金额
         */
        private String billPendingRepayAmt;

        /**
         * 账单待还描述
         */
        private String billPendingDesc;

        /**
         * 期数
         */
        private String stageStr;

        /**
         * 订单状态
         */
        private String orderStatus;

        /**
         * 还款日描述
         */
        private String repayDayDesc;

        /**
         * 账单还款方式
         */
        private String billRepayType;

        /**
         * 还享花账期
         */
        private String billCycle;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 订单类型
         */
        private String orderBusinessType;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopCardInfo {

        /**
         * 待还金额
         */
        private String pendingRepayAmt;

        /**
         * 已还金额
         */
        private String hadRepayAmt;

    }

}
