package cn.caijiajia.hbloandeal.repay.bo;

import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/3/8 下午1:36
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PendingRepayTrialBo {
    //用户uid
    private String uid;

    //还款维度
    private String repayDimension;

    //总还款金额
    private Integer totalRepayAmount;

    //总还款金额
    private Integer actualRepayAmount;

    //返现金额
    private Integer rabateAmount;

    //超挡板退款金额
    private Integer refundAmount;

    //分期还款信息
    private List<RepayOrderInfo> repayOrderInfoList;

    private RepayBillInfo repayBillInfo;

    private Boolean earlySettle = false;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayOrderInfo {

        //订单号
        private String orderNo;

        //业务类型
        private String businessType;

        //产品
        private String product;

        //资方
        private String bank;

        //总期数
        private Integer totalStage;

        /**
         * 分期列表
         */
        private List<StageRepayInfo> stageRepayInfoList;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StageRepayInfo {

        //分期号
        private String stagePlanNo;

        //期次号
        private Integer stageNo;

        //剩余还款金额
        private Integer leftAmount;

        //分期应还总金额
        private Integer repayAmount;

        //剩余本金
        private Integer leftPrincipal;

        //剩余手续费
        private Integer leftFee;

        //剩余保费
        private Integer leftWarrantyFee;

        //剩余滞纳金
        private Integer leftLateFee;

        //剩余罚息
        private Integer leftInterest;

        //剩余提前结清手续费
        private Integer leftEarlySettleFee;

        //还款日
        private Date repayDate;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayBillInfo {

        /**
         * 还款账期
         */
        private List<String> billCycleList;

        /**
         * 还款明细
         */
        private List<List<RepayTrialResp.PaymentType>> paymentTypeList;

        /**
         * 还享花分期明细
         */
        private List<RepayTrialResp.StageRepayTrial> planRepayTrialList;
    }
}
