package cn.caijiajia.channelcore.entity.webvo.defaults.coupon;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 息费优惠券使用条件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/28
 */
@Getter
@Setter
public class YhqInterestUseConditions implements Serializable {

    private static final long serialVersionUID = -7424731535709240959L;
    /**
     * 适用产品列表
     */
    private List<String> applyToBizTypes;
    /**
     * 优惠方式，cn.caijiajia.coupon.commonv2.rights.constants.OfferTypeEnum
     */
    private String offerType;
    /**
     * 优惠期限类型，cn.caijiajia.coupon.common.rights.constants.OfferPeriodsTypeEnum
     */
    private String offerPeriodsType;
    /**
     * 优惠期限-期数(0,36]
     */
    private Integer offerPeriods;
    /**
     * 单期优惠上限(0,100000]-单位元
     */
    private Integer redeemAmtMaxLimit;
    /**
     * 息费折扣(0,100),单位百分比，eg:75表示7.5折
     */
    private Integer interestDiscount;
    /**
     * 免息额度(0,100000]-单位元
     */
    private Integer redeemLimitAmt;
    /**
     * 免息天数(0,31]
     */
    private Integer freeDays;
    /**
     * 是否首借：true-仅首借可用,false-不限制首借和复借
     */
    private Boolean firstLoan;
    /**
     * 是否满减
     */
    private Boolean fullMinus;
    /**
     * 最小金额-单位元
     */
    private Integer minLoan;
    /**
     * 最大金额-单位元
     */
    private Integer maxLoan;
    /**
     * 最小期数
     */
    private Integer minStages;
    /**
     * 最大期数
     */
    private Integer maxStages;
}
