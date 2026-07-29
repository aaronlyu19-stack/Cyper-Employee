package cn.caijiajia.hbloandeal.repay.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：还款使用优惠券信息返回
 * @date 2024-01-29 15:59
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayUsedCouponInfoResp {

    /**
     * 优惠券使用规则说明
     */
    private List<String> couponRules;

    /**
     * 已使用优惠券列表信息
     */
    private List<CouponInfo> couponInfos;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CouponInfo {

        /**
         * 优惠券优惠金额（或者利率折扣等）
         */
        private String couponValue;

        /**
         * 优惠券左侧金额下方优惠券名称
         */
        private String couponName;

        /**
         * 优惠券最上方优惠券名称
         */
        private String couponMainName;

        /**
         * 有效期区间
         */
        private String effectiveUntilStr;

        /**
         * 使用状态code
         */
        private String useStatus;

        /**
         * 使用状态描述
         */
        private String useStatusDesc;

        /**
         * 使用规则
         */
        private String useRule;

        private String useCondDetail;

    }
}
