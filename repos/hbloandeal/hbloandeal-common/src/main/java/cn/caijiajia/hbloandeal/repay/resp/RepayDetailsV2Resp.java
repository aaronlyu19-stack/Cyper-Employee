package cn.caijiajia.hbloandeal.repay.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：还款详情查询返回
 * @date 2024-01-24 10:11
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayDetailsV2Resp {

    /**
     * 主卡片信息
     */
    private MainCardInfo mainCardInfo;

    /**
     * 返现信息
     */
    private RebateInfo rebateInfo;

    /**
     * 还款详情列表
     */
    private List<RepayDetails> repayDetailsList;

    /**
     * 扣款明细列表
     */
    private DeductDetails deductDetails;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeductDetails {

        /**
         * 扣款提示说明
         */
        private String deductTips;

        /**
         * 扣款详细信息
         */
        private List<DeductInfo> deductInfoList;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeductInfo {

        /**
         * 扣款类型说明
         */
        private String deductTypeDesc;

        /**
         * 扣款金额
         */
        private String deductAmtStr;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayDetails {

        /**
         * 账单类型
         */
        private String businessType;

        /**
         *
         */
        private String lendBillTitle;

        /**
         * 借款金额描述
         */
        private String repayAmtStr;

        /**
         * 期数信息
         */
        private String stageStr;

        /**
         * 借款日/还享花账单周期
         */
        private String lendDate;

        /**
         * 还款状态
         */
        private String repayStatus;

        /**
         * 还款状态描述
         */
        private String repayStatusDesc;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 账期号
         */
        private String billCycle;

        /**
         * api订单渠道名称
         */
        private String apiChannelName;

        /**
         * api渠道图标
         */
        private String apiIcon;

        /**
         * api渠道描述
         */
        private String apiDesc;

        /**
         * 是否是amc
         */
        private Boolean isAmc;

        /**
         * 还款订单类型
         */
        private String repayOrderType;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MainCardInfo {

        /**
         * 还款金额
         */
        private Integer repayAmt;

        /**
         * 还款金额
         */
        private String repayAmtStr;


        /**
         * 支付方式 招商银行(1234)
         */
        private String payType;

        /**
         * 还款方式  主动还款，被动还款
         */
        private RepayType repayType;

        /**
         * 还款时间 2016.02.22
         */
        private String repayDate;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RebateInfo {

        /**
         * 返现提示信息
         */
        private String rebateTips;

        /**
         * 返现说明
         */
        private String rebateTipExplain;

        /**
         * 银行logo
         */
        private String bankLogoUrl;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayType {

        /**
         * 还款方式名称
         */
        private String value;

        /**
         * 还款方式展示底色
         */
        private String color;

    }

}
