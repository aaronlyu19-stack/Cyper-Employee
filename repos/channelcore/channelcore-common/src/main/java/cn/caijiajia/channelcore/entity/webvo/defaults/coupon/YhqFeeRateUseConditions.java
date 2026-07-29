package cn.caijiajia.channelcore.entity.webvo.defaults.coupon;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * <pre>
 * 利率优惠券使用条件
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/28
 */
@Getter
@Setter
public class YhqFeeRateUseConditions implements Serializable {

    private static final long serialVersionUID = -3155886125244845216L;
    /**
     * 适用产品列表
     */
    private List<String> applyToBizTypes;
    /**
     * 优惠方式，cn.caijiajia.coupon.commonv2.rights.constants.OfferTypeEnum，FEERATE_OUT-利率打折，FEERATE_DESIGN-利率指定
     */
    private String offerType;
    /**
     * 利率折扣(0,100),单位百分比，eg:75表示7.5折
     */
    private Integer feerateDiscount;
    /**
     * 兜底利率(0,36)，支持两位小数,单位百分比，eg:35.99表示利率35.99%
     */
    private BigDecimal feerateDiscountLimit;
    /**
     * 指定利率(0,36)，支持两位小数,单位百分比，eg35.99表示利率35.99%"
     */
    private BigDecimal fixedFeerate;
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
