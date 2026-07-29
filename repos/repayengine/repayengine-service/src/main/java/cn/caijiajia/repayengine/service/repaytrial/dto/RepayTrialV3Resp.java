package cn.caijiajia.repayengine.service.repaytrial.dto;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepaySubComponentInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/12/8
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialV3Resp {

    /**
     * 总还款金额
     */
    private Integer repayAmount;

    /**
     * 总优惠返现金额
     */
    private Integer rebateAmount;

    /**
     * 总结清返现金额
     */
    private Integer refundAmount;

    private List<StageOrderRepayComponent> stageOrderRepayComponentList;

    /**
     * 还款相关计算规则
     */
    private JSONObject repayTrialOrderConfigs;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageOrderRepayComponent {

        private String stageOrderNo;

        /**
         * 总还款金额
         */
        private Integer repayAmount;

        /**
         * 总优惠返现金额
         */
        private Integer rebateAmount;

        /**
         * 订单是否是提前结清
         */
        private EarlySettleTypeEnum earlySettleType;

        /**
         * 实还总提前结清手续费
         */
        private Integer realTotEarlySettleFee;

        /**
         * 优惠券调减总金额
         */
        private Integer realTotCouponDownAmt;


        private List<StagePlanRepayComponent> stagePlanRepayComponentList;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanRepayComponent {

        private String stageOrderNo;

        private String stagePlanNo;

        private Integer stageNo;
        //试算后还款金额
        private Integer planRepayAmount;
        /**全额结清标记，蚁盾入参*/
        private Boolean planAllPayOff;

        private List<RepayComponentInfo> repayComponentInfoList;
        private List<RepaySubComponentInfo> subRepayComponentInfo;

        /**
         * 还款场景
         *
         * 提前结清（EARLY_SETTLE）
         * 逾期还款（OVERDYE_REPAY）
         * 到期还款（DUE_REPAY）
         * 提前还款（EARLY_REPAY）
         * 未来期还款（AFTER_EARLY_REPAY）
         */
        private String repayScene;

        /**
         * 回灌类型, NORMAL-常规,ALL_RECHARGE-全回灌,PF_RECHARGE-本息回灌
         */
        private String rechargeType;
    }
}
