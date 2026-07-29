package cn.caijiajia.repayengine.domain.bo.wrapper;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @desc：TODO
 * @date：2019-08-21 11:02
 * @author：lujie
 */
@Slf4j
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponWrapper {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 优惠券ID
     */
    private String couponId;

    /**
     * 优惠券类型
     */
    private CouponTypeEnum type;

    /**
     * 优惠券状态
     */
    private CouponStatus status;

    /**
     * 适用APP及对应Android iOS 版本号
     */
    private String applyToApp;

    /**
     * 优惠券value,与优惠券系统保持一致-单位元
     */
    private Integer value;

    /**
     * 优惠券使用条件
     */
    private String useConditions;

    /**
     * 金额（coupon和repayengine金额字段单位不一致，用于单位入账试算时的单位转换，不具有业务含义，慎用）-单位分
     */
    @Deprecated
    private Integer maxCentAmt;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UseCondition {

        /**
         * 还款折扣券折扣比例 如打3折，为30
         */
        private Integer discountRatioValue;

        /**
         * 还款折扣券最大抵扣金额，单位为元
         */
        private Integer redeemAmtMaxLimit;

        /**
         * 可使用的业务类型
         */
        private List<String> applyToBizTypes;
    }

}
