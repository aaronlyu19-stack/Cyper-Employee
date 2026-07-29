package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import java.util.List;

/**
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreRepaySubmitBo {

    //总还款金额
    private Integer totalRepayAmount;

    private String payInstrumentNo;

    private String productType;

    //总还款金额
    private Integer actualRepayAmount;

    private List<RepayOrderInfo> repayOrderInfoList;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayOrderInfo {

        private String orderNo;

        private String businessType;

        private String product;

        private Integer repayAmount;

        private Integer totalAmount;

        private boolean clear;

        private String bank;

        /**
         * 分期列表
         */
        private List<RepayPlanInfo> repayList;

        //微信随借随还需要赋值参数REPAY_ANY
        private String repayTag;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlanInfo {

        private boolean exceed;

        private String stagePlanNo;

        private Integer stageNo;

        private Integer stageRepayAmount;

    }

}
