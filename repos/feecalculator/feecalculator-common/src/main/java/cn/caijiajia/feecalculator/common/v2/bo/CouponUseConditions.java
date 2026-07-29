package cn.caijiajia.feecalculator.common.v2.bo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CouponUseConditions {

    // 指定利率
    private String fixedRate;
    // 优惠方式
    private CouponUseConditions.OfferType offerType;
    // 优惠期数类型（FRONT, BACK）
    private CouponUseConditions.OfferPeriodsType offerPeriodsType;
    // 优惠期数
    private Integer offerPeriods;
    // 利率下限(带%)
    private String discountRatioLimit;
    // 利率下限
    private BigDecimal discountRatioLimitValue;
    // 折扣比例(带%)
    private String discountRatio;
    // 息费打折，eg:75，打75折
    private BigDecimal interestDiscount;
    // 折扣比例，eg:25，打75折
    private BigDecimal discountRatioValue;
    // 折扣券面额(单位：元)
    private String redeemAmtMaxLimit;
    // 免息额度，单位：元
    private Integer redeemLimitAmt;
    // 优惠券金额(元，交易满减券使用)
    private BigDecimal fenToYuanValue;
    // 免息天数
    private Integer freeDays;
    // 是否支持返现
    private Boolean rebate;
    // 优惠券减免成分类型
    private List<String> effectiveComponentList;
    // 息费券优惠上限类型；单期优惠上限：SINGLE 总优惠上限：TOTAL
    private String redeemType;

    /***********************************************************新息费利率券************************************************************/
    // 利率折扣，eg:75，折扣75折
    private BigDecimal feerateDiscount;
    // 兜底利率 eg:23.99，兜底利率为23.99%
    private BigDecimal feerateDiscountLimit;
    // 指定利率 eg:23.99，指定利率为23.99%
    private BigDecimal fixedFeerate;
    /*********************************************************************************************************************************/

    @AllArgsConstructor
    public enum OfferType{
        RATECUT("息费直减"),
        RATEOUT("息费折扣"),
        LIMITCUT("额度免息"),
        PERIODCUT("期数免息"),
        DAYSCUT("天数免息"),
        FEERATE_OUT("利率打折"),
        FEERATE_DESIGN("利率指定"),
        ;

        private final String desc;
    }

    @AllArgsConstructor
    public enum OfferPeriodsType{
        FRONT,BACK
    }
}
