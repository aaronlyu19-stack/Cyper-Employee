package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.repay.bo.AmcPopupInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：逾期订单合并还款信息返回
 * @date 2024-01-30 13:48
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OverDueOrderMergeRepayInfoResp {

    private AmcPopupInfoBo amcPopupInfo;

    /**
     * 逾期订单弹窗标题
     */
    private String overDueOrderPopupTitle;

    /**
     * 还款说明
     */
    private String repayExplain;

    /**
     * 借款总金额
     */
    private String lendAmt;

    /**
     * 是否协商还款
     */
    private Boolean negotiateRepay;

    /**
     * 还款类型tag
     */
    private String billRepayTypeTag;

    /**
     * 可合并一起还的逾期还款计划列表
     */
    private List<MyPagePendingRepayV3Resp.BillRepayInfo> repayPlanDetails;

    /**
     * 是否允许合并还款
     */
    private Boolean allowMergeRepay;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OverDueOrderRepayPlanInfo {

        /**
         * 还款日
         */
        private String repayDayStr;

        /**
         * 还款期数
         */
        private String repayStageStr;

        /**
         * 还款金额
         */
        private Integer repayAmt;

        /**
         * 还款金额字符串
         */
        private String repayAmtStr;

        /**
         * 已还金额字符串
         */
        private String hadRepayAmtStr;

        /**
         * 返现金额描述
         */
        private String rebateAmountDesc;

        /**
         * 逾期天数描述
         */
        private String overDueDaysDesc;

    }
}
